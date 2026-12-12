package org.meshlink.protocol;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.io.*;
import org.meshlink.protocol.Delivery.State;

public class ProtocolTest {
    private Frame frame(String text) {return new Frame(Frame.Kind.TEXT,UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),10000,text);}
    @Test public void multilingualRoundTrip() throws Exception {Frame f=frame("नमस्ते नेपाल 🏔️");Frame decoded=Frame.decode(f.encode());assertEquals(f.body,decoded.body);assertEquals(f.id,decoded.id);assertEquals(f.sender,decoded.sender);assertEquals(f.recipient,decoded.recipient);assertEquals(f.expiresAt,decoded.expiresAt);}
    @Test public void rejectsEveryTruncation() throws Exception {byte[] b=frame("hello").encode();for(int i=0;i<b.length;i++){try{Frame.decode(Arrays.copyOf(b,i));fail("Accepted truncation "+i);}catch(IOException expected){}}}
    @Test public void rejectsUnknownVersion() throws Exception {byte[] b=frame("a").encode();b[4]=2;try{Frame.decode(b);fail();}catch(IOException expected){}}
    @Test public void rejectsUnknownKind() throws Exception {byte[] b=frame("a").encode();b[5]=99;try{Frame.decode(b);fail();}catch(IOException expected){}}
    @Test public void rejectsTrailingBytes() throws Exception {byte[] b=frame("a").encode();try{Frame.decode(Arrays.copyOf(b,b.length+1));fail();}catch(IOException expected){}}
    @Test public void rejectsMalformedUtf8() throws Exception {byte[] b=frame("a").encode();b[b.length-1]=(byte)0xff;try{Frame.decode(b);fail();}catch(IOException expected){}}
    @Test public void rejectsOversizedFrame() throws Exception {try{Frame.decode(new byte[8193]);fail();}catch(IOException expected){}}
    @Test public void acceptsCodepointBoundary() {assertNotNull(frame("😀".repeat(2000)));}
    @Test(expected=IllegalArgumentException.class) public void rejectsCodepointOverflow() {frame("😀".repeat(2001));}
    @Test(expected=IllegalArgumentException.class) public void rejectsUnpairedSurrogate() {frame("\ud800");}
    @Test(expected=IllegalArgumentException.class) public void rejectsControlBody() {new Frame(Frame.Kind.RECEIPT,UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),10000,"wrong");}
    @Test public void restartRequeuesUnconfirmedTransfer() {assertEquals(State.RETRY_SCHEDULED,Delivery.recover(State.TRANSFERRING,100,50));}
    @Test public void expiryStopsPendingWork() {for(State s:List.of(State.QUEUED,State.TRANSFERRING,State.RETRY_SCHEDULED))assertEquals(State.EXPIRED,Delivery.recover(s,100,100));}
    @Test public void receiptDoesNotProveHumanRead() {assertEquals(State.DESTINATION_DELIVERED,Delivery.receipt(State.TRANSFERRING,true,100,50));}
    @Test public void wrongPeerCannotDeliver() {assertEquals(State.QUEUED,Delivery.receipt(State.QUEUED,false,100,50));}
    @Test public void lateReceiptDoesNotReviveExpiredOrCancelled() {assertEquals(State.EXPIRED,Delivery.receipt(State.EXPIRED,true,100,50));assertEquals(State.CANCELLED,Delivery.receipt(State.CANCELLED,true,100,50));assertEquals(State.EXPIRED,Delivery.receipt(State.QUEUED,true,100,100));}
    @Test public void terminalStatesSurviveRestart() {for(State s:List.of(State.DESTINATION_DELIVERED,State.CANCELLED,State.EXPIRED))assertEquals(s,Delivery.recover(s,100,200));}
    @Test public void duplicateReceiptIsIdempotent() {assertEquals(State.DESTINATION_DELIVERED,Delivery.receipt(State.DESTINATION_DELIVERED,true,100,50));}
    @Test public void retryIsBounded() {assertEquals(2000,Delivery.retryDelay(0,0));assertEquals(301000,Delivery.retryDelay(100,1));assertTrue(Delivery.retryDelay(2,.5)>Delivery.retryDelay(1,.5));}
    @Test public void randomMalformedInputNeverEscapesParserContract() {Random random=new Random(42);for(int i=0;i<5000;i++){byte[] data=new byte[random.nextInt(9000)];random.nextBytes(data);try{Frame.decode(data);fail();}catch(IOException expected){}}}
}
