package org.meshlink.protocol;

import java.io.*;
import java.nio.*;
import java.nio.charset.*;
import java.util.UUID;

/** Experimental direct-session wire format. Not an encrypted relay envelope. */
public final class Frame {
    public static final int VERSION = 1, MAX_BODY_BYTES = 8000, MAX_FRAME_BYTES = 8192;
    public enum Kind { HELLO, TEXT, RECEIPT }
    public final Kind kind;
    public final UUID id, sender, recipient;
    public final long expiresAt;
    public final String body;
    public Frame(Kind kind, UUID id, UUID sender, UUID recipient, long expiresAt, String body) {
        if (kind == null || id == null || sender == null || recipient == null || body == null) throw new IllegalArgumentException("Missing field");
        if (body.codePointCount(0, body.length()) > 2000 || body.getBytes(StandardCharsets.UTF_8).length > MAX_BODY_BYTES) throw new IllegalArgumentException("Message too long");
        try { StandardCharsets.UTF_8.newEncoder().onMalformedInput(CodingErrorAction.REPORT).encode(CharBuffer.wrap(body)); }
        catch (CharacterCodingException e) { throw new IllegalArgumentException("Invalid Unicode", e); }
        if (kind != Kind.TEXT && !body.isEmpty()) throw new IllegalArgumentException("Control frame has body");
        if (expiresAt <= 0) throw new IllegalArgumentException("Invalid expiration");
        this.kind=kind; this.id=id; this.sender=sender; this.recipient=recipient; this.expiresAt=expiresAt; this.body=body;
    }
    private static void uuid(DataOutputStream out, UUID value) throws IOException { out.writeLong(value.getMostSignificantBits()); out.writeLong(value.getLeastSignificantBits()); }
    private static UUID uuid(DataInputStream in) throws IOException { return new UUID(in.readLong(), in.readLong()); }
    public byte[] encode() {
        try {
            ByteArrayOutputStream bytes=new ByteArrayOutputStream(); DataOutputStream out=new DataOutputStream(bytes);
            out.writeInt(0x4d4c4e4b); out.writeByte(VERSION); out.writeByte(kind.ordinal());
            uuid(out,id); uuid(out,sender); uuid(out,recipient); out.writeLong(expiresAt);
            byte[] text=body.getBytes(StandardCharsets.UTF_8); out.writeInt(text.length); out.write(text); return bytes.toByteArray();
        } catch(IOException e) { throw new IllegalStateException(e); }
    }
    public static Frame decode(byte[] bytes) throws IOException {
        if(bytes==null || bytes.length>MAX_FRAME_BYTES) throw new IOException("Frame size");
        DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));
        if(in.readInt()!=0x4d4c4e4b || in.readUnsignedByte()!=VERSION) throw new IOException("Unsupported protocol");
        int kind=in.readUnsignedByte(); if(kind>=Kind.values().length) throw new IOException("Unknown type");
        UUID id=uuid(in),sender=uuid(in),recipient=uuid(in); long expiry=in.readLong(); int length=in.readInt();
        if(length<0 || length>MAX_BODY_BYTES || length!=in.available()) throw new IOException("Invalid body size");
        byte[] body=new byte[length]; in.readFully(body);
        try {
            String text=StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(body)).toString();
            return new Frame(Kind.values()[kind],id,sender,recipient,expiry,text);
        } catch(IllegalArgumentException e) { throw new IOException("Invalid frame",e); }
    }
}
