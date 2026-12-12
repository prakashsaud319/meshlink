/** SIMULATION ONLY. No radios, private content, crypto or measured battery model. */
export function random(seed) {
  let state=seed>>>0;
  return () => { state=(Math.imul(state,1664525)+1013904223)>>>0; return state/4294967296; };
}
const percentile=(values,p)=>values.length?values[Math.min(values.length-1,Math.ceil(values.length*p)-1)]:null;

export function simulate(config) {
  const {seed=42, ticks=100, policy='spray', nodeCount=4, copyBudget=4, hopBudget=8,
    relayParticipation=1, storageBytes=50000, connectionProbability=0.1, contactDuration=1,
    bytesPerTick=10000, range=20, movement=2, worldSize=100}=config;
  if(!['direct','bounded','spray'].includes(policy))throw Error('Unknown routing policy');
  for(const [name,value] of Object.entries({ticks,nodeCount,copyBudget,hopBudget,storageBytes,contactDuration,bytesPerTick}))
    if(!Number.isInteger(value)||value<1)throw Error(`Invalid ${name}`);
  if(nodeCount>1000||ticks>100000)throw Error('Simulation size limit');
  for(const [name,value] of Object.entries({relayParticipation,connectionProbability}))if(value<0||value>1)throw Error(`Invalid ${name}`);
  const rng=random(seed), events=[], records=new Map(), deliveries=new Map(), receipts=new Map();
  const nodes=Array.from({length:nodeCount},(_,id)=>({id,relay:rng()<relayParticipation,
    x:rng()*worldSize,y:rng()*worldSize,used:0,peak:0,queue:new Map(),acks:new Map()}));
  const meetings=new Map(); let transfers=0,ackTransfers=0,duplicateBytes=0,droppedForStorage=0,generatedBytes=0;
  const available=(id,t)=>!(config.offline??[]).some(w=>w.node===id&&t>=w.start&&t<w.end);
  const emit=(type,t,from,to,id)=>events.push({type,t,from,to,id});
  function add(node,record,tokens,hops,t) {
    if(node.used+record.bytes>storageBytes){droppedForStorage++;return false;}
    node.queue.set(record.id,{tokens,hops});node.used+=record.bytes;node.peak=Math.max(node.peak,node.used);return true;
  }
  function direction(from,to,t,capacity) {
    const a=nodes[from],b=nodes[to]; let left=capacity;
    for(const [id,ack] of a.acks) {
      if(ack.expires<=t || left<64)continue;
      if(b.acks.has(id))continue;
      if(to!==ack.destination && !b.relay)continue;
      b.acks.set(id,ack);ackTransfers++;left-=64;emit('receipt-transfer',t,from,to,id);
      if(to===ack.destination && !receipts.has(id)){receipts.set(id,t);emit('sender-confirmed',t,from,to,id);}
    }
    for(const [id,copy] of a.queue) {
      const record=records.get(id);
      if(record.expires<=t || record.bytes>left || copy.hops>=hopBudget)continue;
      if(b.queue.has(id)) {
        // The inventory exchange suppresses data; no duplicate payload bytes sent.
        if(to===record.to && deliveries.has(id)) b.acks.set(id,{destination:record.from,expires:record.expires});
        continue;
      }
      const destination=to===record.to;
      if(!destination && (policy==='direct'||!b.relay||copy.tokens<=1))continue;
      const tokens=destination?0:(policy==='spray'?Math.floor(copy.tokens/2):1);
      if(!add(b,record,tokens,copy.hops+1,t))continue;
      if(!destination)copy.tokens-=tokens;
      transfers++;left-=record.bytes;emit(destination?'destination-saved':'relay-saved',t,from,to,id);
      if(destination&&!deliveries.has(id)) {
        deliveries.set(id,t);b.acks.set(id,{destination:record.from,expires:record.expires});
      }
    }
  }
  for(let t=0;t<=ticks;t++) {
    for(const node of nodes) {
      node.x=Math.max(0,Math.min(worldSize,node.x+(rng()-.5)*movement));
      node.y=Math.max(0,Math.min(worldSize,node.y+(rng()-.5)*movement));
      for(const [id] of node.queue)if(records.get(id).expires<=t){node.used-=records.get(id).bytes;node.queue.delete(id);}
      for(const [id,ack] of node.acks)if(ack.expires<=t)node.acks.delete(id);
    }
    for(const restart of config.restarts??[])if(restart.t===t)emit('durable-restart',t,restart.node,restart.node,null);
    for(const input of config.messages??[])if(input.at===t) {
      if(records.has(input.id)||!nodes[input.from]||!nodes[input.to]||input.from===input.to||!Number.isInteger(input.bytes)||input.bytes<1||!Number.isInteger(input.ttl)||input.ttl<1)throw Error('Invalid message');
      const record={...input,expires:t+input.ttl};records.set(record.id,record);generatedBytes+=record.bytes;
      add(nodes[record.from],record,copyBudget,0,t);emit('created',t,record.from,record.to,record.id);
    }
    const pairs=new Map();
    if(config.contacts) {
      for(const c of config.contacts)if(t>=c.at&&t<c.at+(c.duration??contactDuration)) {
        if(!nodes[c.a]||!nodes[c.b]||c.a===c.b)throw Error('Invalid contact');
        const a=Math.min(c.a,c.b),b=Math.max(c.a,c.b);pairs.set(`${a}:${b}`,[a,b]);
      }
    } else {
      for(let a=0;a<nodeCount;a++)for(let b=a+1;b<nodeCount;b++) {
        const key=`${a}:${b}`;
        if(Math.hypot(nodes[a].x-nodes[b].x,nodes[a].y-nodes[b].y)<=range&&rng()<connectionProbability)meetings.set(key,t+contactDuration);
        if((meetings.get(key)??-1)>t)pairs.set(key,[a,b]);
      }
    }
    // Abstract consenting internet contact; not a real server or deployed gateway.
    for(const link of config.gatewayLinks??[])if(link.enabled&&t>=link.start&&t<link.end) {
      if(!nodes[link.a]||!nodes[link.b])throw Error('Invalid gateway link');
      pairs.set(`gateway:${link.a}:${link.b}`,[link.a,link.b]);
    }
    for(const [a,b] of pairs.values())if(available(a,t)&&available(b,t)) {
      direction(a,b,t,bytesPerTick);direction(b,a,t,bytesPerTick);
      // Return a direct destination receipt within the same contact when possible.
      direction(a,b,t,64);
    }
  }
  const latencies=[...deliveries].map(([id,t])=>t-records.get(id).at).sort((a,b)=>a-b);
  const total=records.size;
  const expired=[...records.values()].filter(m=>m.expires<=ticks&&!deliveries.has(m.id)).length;
  return {label:'SIMULATION — NOT LIVE NETWORK DATA',config,metrics:{
    generated:total,delivered:deliveries.size,confirmed:receipts.size,
    deliveryRatio:total?deliveries.size/total:0,expirationRatio:total?expired/total:0,
    medianDeliveryTicks:percentile(latencies,.5),p95DeliveryTicks:percentile(latencies,.95),
    transfers,averageTransfersPerMessage:total?transfers/total:0,receiptTransfers:ackTransfers,
    duplicateBytes,peakStorageBytes:nodes.reduce((sum,n)=>sum+n.peak,0),
    droppedForStorage,acknowledgementReturnRate:deliveries.size?receipts.size/deliveries.size:0,
    communicationWorkloadBytes:events.filter(e=>['relay-saved','destination-saved'].includes(e.type)).reduce((sum,e)=>sum+records.get(e.id).bytes,0)+ackTransfers*64,
    generatedBytes
  },events,nodeStorage:nodes.map(n=>({id:n.id,used:n.used,peak:n.peak})),
  assumptions:['Discrete ticks, not measured seconds','Durable storage modeled, not a crash-consistency implementation','No encryption/security or radio model','Inventory exchange overhead omitted','No hardware battery estimate','One modeled byte capacity per direction per tick; receipt pass adds up to 64 bytes','Movement is a bounded random walk; radio interference is not modeled']};
}
