package org.meshlink.app;

import android.content.Context;
import com.google.android.gms.nearby.Nearby;
import com.google.android.gms.nearby.connection.*;
import java.util.HashSet;
import java.util.Set;

/** Real Nearby transport only. Never generates sample peers. Called on main thread. */
final class NearbyTransport implements Transport {
    private static final String SERVICE="org.meshlink.experimental.direct.v1";
    private final ConnectionsClient client;
    private final Events events;
    private final Set<String> pending=new HashSet<>();
    private final Set<String> active=new HashSet<>();
    private boolean running;
    private int generation;
    NearbyTransport(Context context, Events events) { client=Nearby.getConnectionsClient(context); this.events=events; }
    private final PayloadCallback payload=new PayloadCallback() {
        @Override public void onPayloadReceived(String endpoint, Payload p) {
            if(running && active.contains(endpoint) && p.getType()==Payload.Type.BYTES) events.bytes(endpoint,p.asBytes());
        }
        @Override public void onPayloadTransferUpdate(String endpoint, PayloadTransferUpdate update) {
            // SUCCESS proves a transport transfer, never destination persistence or human reading.
            if(update.getStatus()==PayloadTransferUpdate.Status.FAILURE) events.problem();
        }
    };
    private final ConnectionLifecycleCallback lifecycle=new ConnectionLifecycleCallback() {
        @Override public void onConnectionInitiated(String endpoint, ConnectionInfo info) {
            if(!running) { client.rejectConnection(endpoint); return; }
            pending.add(endpoint); events.approval(endpoint,info.getEndpointName(),info.getAuthenticationDigits());
        }
        @Override public void onConnectionResult(String endpoint, ConnectionResolution result) {
            pending.remove(endpoint);
            if(running && result.getStatus().isSuccess()) { active.add(endpoint); events.connected(endpoint); }
            else { client.disconnectFromEndpoint(endpoint); events.disconnected(endpoint); }
        }
        @Override public void onDisconnected(String endpoint) { pending.remove(endpoint); active.remove(endpoint); events.disconnected(endpoint); }
    };
    @Override public void start(String alias) {
        stop(); running=true; final int current=generation;
        client.startAdvertising(alias,SERVICE,lifecycle,new AdvertisingOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build())
            .addOnSuccessListener(v->{
                if(!running || current!=generation) return;
                client.startDiscovery(SERVICE,new EndpointDiscoveryCallback() {
                    @Override public void onEndpointFound(String id, DiscoveredEndpointInfo info) { if(running && current==generation) events.found(id,info.getEndpointName()); }
                    @Override public void onEndpointLost(String id) { if(running && current==generation) events.lost(id); }
                },new DiscoveryOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build())
                .addOnSuccessListener(x->{if(running && current==generation) events.started();})
                .addOnFailureListener(e->{if(current==generation) {stop(); events.problem();}});
            }).addOnFailureListener(e->{if(current==generation) {stop(); events.problem();}});
    }
    @Override public void stop() { running=false; generation++; try {client.stopAdvertising(); client.stopDiscovery(); client.stopAllEndpoints();}catch(SecurityException ignored){/* Permission revocation: OS restricts radio operations. */} pending.clear(); active.clear(); }
    @Override public void request(String endpoint,String alias) {
        if(!running || active.contains(endpoint) || !pending.add(endpoint)) return;
        client.requestConnection(alias,endpoint,lifecycle).addOnFailureListener(e->{pending.remove(endpoint); events.problem();});
    }
    @Override public void approve(String endpoint,boolean accept) {
        if(!running || !pending.contains(endpoint)) return;
        if(accept) client.acceptConnection(endpoint,payload).addOnFailureListener(e->{pending.remove(endpoint); events.problem();});
        else {pending.remove(endpoint); client.rejectConnection(endpoint);}
    }
    @Override public void send(String endpoint,byte[] bytes,Runnable failed) {
        if(!running || !active.contains(endpoint)) {failed.run();return;}
        client.sendPayload(endpoint,Payload.fromBytes(bytes)).addOnFailureListener(e->failed.run());
    }
    @Override public void disconnect(String endpoint) { pending.remove(endpoint);active.remove(endpoint);client.disconnectFromEndpoint(endpoint); }
}
