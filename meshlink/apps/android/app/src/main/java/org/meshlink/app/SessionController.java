package org.meshlink.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import java.util.*;
import java.util.concurrent.*;
import org.meshlink.protocol.*;

/** Owns transport and persistence. UI only observes snapshots and submits actions. */
final class SessionController implements Transport.Events {
    interface Observer { void changed(); void approval(String endpoint,String alias,String code); void queued(String body); }
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService disk=Executors.newSingleThreadExecutor();
    private final SharedPreferences prefs;
    private final Store store;
    private final Transport transport;
    final UUID identity;
    final Map<String,String> discovered=new LinkedHashMap<>();
    final Map<String,UUID> sessions=new LinkedHashMap<>();
    private final Set<String> connected=new HashSet<>();
    private final Map<String,String> contactNames=new LinkedHashMap<>();
    private final Map<String,String> handshakes=new HashMap<>();
    List<Store.Message> messages=Collections.emptyList();
    Observer observer;
    boolean running, starting, storageError;
    int status=R.string.stopped;
    String alias="";
    private int sessionEpoch;
    private boolean closed;
    SessionController(Context context) {
        prefs=context.getSharedPreferences("local",Context.MODE_PRIVATE);
        String saved=prefs.getString("identity",null);
        if(saved==null) { saved=UUID.randomUUID().toString(); if(!prefs.edit().putString("identity",saved).commit()) throw new IllegalStateException("Cannot save profile"); }
        identity=UUID.fromString(saved);
        for(String key:prefs.getAll().keySet()) if(key.startsWith("contact.")) contactNames.put(key.substring(8),prefs.getString(key,""));
        store=Store.open(context); transport=new NearbyTransport(context,this);
        disk.execute(()->{try { for(Store.Message m:store.messages().pending()) {m.state=Delivery.recover(Delivery.State.valueOf(m.state),m.expires,System.currentTimeMillis()).name();store.messages().update(m);} refresh();} catch(Exception e){storageFailure();} });
    }
    String profile() {return prefs.getString("name","");}
    boolean saveProfile(String name) {int count=name.codePointCount(0,name.length()); return count>=2 && count<=40 && prefs.edit().putString("name",name).commit();}
    String draft() {return prefs.getString("draft","");}
    void draft(String text) {prefs.edit().putString("draft",text).apply();}
    Map<String,String> contacts() {return new LinkedHashMap<>(contactNames);}
    private void changed() {if(observer!=null) observer.changed();}
    private void refresh() { List<Store.Message> result=store.messages().recent(); main.post(()->{messages=result;changed();}); }
    private void storageFailure() {main.post(()->{storageError=true;stop();status=R.string.storage_error;changed();});}
    void start() {
        if(storageError || running || starting) return;
        starting=true;status=R.string.starting;alias="ML-"+UUID.randomUUID().toString().substring(0,8); changed();
        final int epoch=++sessionEpoch;
        transport.start(alias);
        main.postDelayed(()->{if(starting && epoch==sessionEpoch){stop();status=R.string.network_error;changed();}},30_000);
    }
    void stop() {sessionEpoch++;running=false;starting=false;transport.stop();sessions.clear();connected.clear();handshakes.clear();discovered.clear();status=R.string.stopped;main.removeCallbacks(tick);changed();}
    void request(String endpoint) {transport.request(endpoint,alias); main.postDelayed(()->{if(!connected.contains(endpoint))transport.disconnect(endpoint);},30_000);}
    void approve(String endpoint,boolean accept) {transport.approve(endpoint,accept);}
    @Override public void started() {final int epoch=sessionEpoch;starting=false;running=true;status=R.string.active;changed();main.post(tick);main.postDelayed(()->{if(running && epoch==sessionEpoch)stop();},15*60_000);}
    @Override public void found(String endpoint,String alias) {discovered.put(endpoint,alias);changed();}
    @Override public void lost(String endpoint) {discovered.remove(endpoint);changed();}
    @Override public void approval(String endpoint,String alias,String code) {
        if(observer==null || code==null || code.isEmpty()) {transport.approve(endpoint,false);return;}
        discovered.put(endpoint,alias); observer.approval(endpoint,alias,code);
        main.postDelayed(()->{if(!connected.contains(endpoint))transport.disconnect(endpoint);},30_000);
    }
    @Override public void connected(String endpoint) {
        connected.add(endpoint);
        Frame hello=new Frame(Frame.Kind.HELLO,UUID.randomUUID(),identity,new UUID(0,0),System.currentTimeMillis()+60_000,"");
        handshakes.put(endpoint,hello.id.toString());
        transport.send(endpoint,hello.encode(),()->transport.disconnect(endpoint));
        main.postDelayed(()->{if(connected.contains(endpoint) && !sessions.containsKey(endpoint))transport.send(endpoint,hello.encode(),()->transport.disconnect(endpoint));},2_000);
        main.postDelayed(()->{if(!sessions.containsKey(endpoint))transport.disconnect(endpoint);},15_000);
        changed();
    }
    @Override public void disconnected(String endpoint) {connected.remove(endpoint);sessions.remove(endpoint);handshakes.remove(endpoint);changed();}
    @Override public void problem() { if(starting) {starting=false;running=false;} status=R.string.network_error;changed(); }
    @Override public void bytes(String endpoint,byte[] bytes) {
        final Frame frame;
        try {frame=Frame.decode(bytes);} catch(Exception e){status=R.string.invalid_frame;changed();return;}
        long now=System.currentTimeMillis();
        if(!connected.contains(endpoint) || frame.expiresAt<=now || frame.expiresAt>now+25*60*60_000L) return;
        if(frame.kind==Frame.Kind.HELLO) {
            if(frame.sender.equals(identity) || !frame.recipient.equals(new UUID(0,0))) {transport.disconnect(endpoint);return;}
            UUID existing=sessions.get(endpoint);
            if(existing!=null && !existing.equals(frame.sender)) {transport.disconnect(endpoint);return;}
            if(sessions.containsValue(frame.sender) && existing==null) {transport.disconnect(endpoint);return;}
            sessions.put(endpoint,frame.sender);
            // A session-bound routing reference, not a cryptographically verified contact identity.
            String name=discovered.getOrDefault(endpoint,"ML");
            contactNames.put(frame.sender.toString(),name);
            prefs.edit().putString("contact."+frame.sender,name).apply(); changed(); flush();return;
        }
        UUID peer=sessions.get(endpoint);
        if(peer==null || !peer.equals(frame.sender) || !identity.equals(frame.recipient)) return;
        disk.execute(()->{try {
            Store.Message existing=store.messages().find(frame.id.toString());
            if(frame.kind==Frame.Kind.TEXT) {
                if(existing!=null && (!existing.incoming || !existing.peer.equals(frame.sender.toString()) || !existing.body.equals(frame.body))) return;
                if(existing==null) {
                    if(store.messages().count()>=10_000) return;
                    Store.Message m=new Store.Message();m.id=frame.id.toString();m.peer=frame.sender.toString();m.body=frame.body;m.incoming=true;
                    m.state="DESTINATION_DELIVERED";m.created=System.currentTimeMillis();m.expires=frame.expiresAt;
                    store.messages().insert(m);
                }
                // Acknowledge only after Room has durably committed. Reissue for identical retransmissions.
                Frame receipt=new Frame(Frame.Kind.RECEIPT,frame.id,identity,frame.sender,frame.expiresAt,"");
                main.post(()->{if(frame.sender.equals(sessions.get(endpoint)))transport.send(endpoint,receipt.encode(),()->problem());});
            } else if(existing!=null && !existing.incoming) {
                existing.state=Delivery.receipt(Delivery.State.valueOf(existing.state),existing.peer.equals(frame.sender.toString()),existing.expires,System.currentTimeMillis()).name();
                store.messages().update(existing);
            }
            refresh();
        }catch(Exception e){storageFailure();}});
    }
    void queue(String recipient,String body) {
        final Frame frame;
        try {frame=new Frame(Frame.Kind.TEXT,UUID.randomUUID(),identity,UUID.fromString(recipient),System.currentTimeMillis()+24*60*60_000L,body);}
        catch(Exception e){status=R.string.invalid_text;changed();return;}
        if(body.trim().isEmpty())return;
        disk.execute(()->{try {
            if(store.messages().count()>=10_000) {main.post(()->{status=R.string.storage_limit;changed();});return;}
            Store.Message m=new Store.Message();m.id=frame.id.toString();m.peer=recipient;m.body=body;m.created=System.currentTimeMillis();m.expires=frame.expiresAt;
            store.messages().insert(m);
            main.post(()->{if(observer!=null)observer.queued(body);});
            refresh();main.post(this::flush);
        }catch(Exception e){storageFailure();}});
    }
    private final Runnable tick=new Runnable() {public void run(){if(running){flush();main.postDelayed(this,5_000);}}};
    private void flush() {
        if(closed)return;
        Map<String,UUID> peers=new LinkedHashMap<>(sessions);
        disk.execute(()->{try {
            long now=System.currentTimeMillis();
            for(Store.Message m:store.messages().pending()) {
                Delivery.State state=Delivery.recover(Delivery.State.valueOf(m.state),m.expires,now);
                if(state==Delivery.State.EXPIRED) {m.state=state.name();store.messages().update(m);continue;}
                if(m.retryAt>now)continue;
                String endpoint=null;for(Map.Entry<String,UUID> e:peers.entrySet())if(e.getValue().toString().equals(m.peer))endpoint=e.getKey();
                if(endpoint==null)continue;
                m.state="TRANSFERRING";m.retryAt=now+Delivery.retryDelay(m.attempts++,Math.random());store.messages().update(m);
                Frame f=new Frame(Frame.Kind.TEXT,UUID.fromString(m.id),identity,UUID.fromString(m.peer),m.expires,m.body);
                final String target=endpoint;
                main.post(()->{if(UUID.fromString(m.peer).equals(sessions.get(target)))transport.send(target,f.encode(),()->failed(m.id));else failed(m.id);});
            }
            refresh();
        }catch(Exception e){storageFailure();}});
    }
    private void failed(String id) {if(closed)return;disk.execute(()->{try {Store.Message m=store.messages().find(id);if(m!=null && !Delivery.terminal(Delivery.State.valueOf(m.state))){m.state="RETRY_SCHEDULED";store.messages().update(m);refresh();}}catch(Exception e){storageFailure();}});}
    void close() {closed=true;stop();observer=null;disk.execute(store::close);disk.shutdown();}
}
