package cn.geekcity.xiot.spec.definition.property.data.value.tlv8;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class Tlv8Encoder {

    private final ByteArrayOutputStream os = new ByteArrayOutputStream();

    public void add(byte type, byte b) {
        os.write(type);
        os.write(1);
        os.write(b);
    }

    public void add(byte type, byte[] data) throws IOException {
        InputStream is = new ByteArrayInputStream(data);
        while (is.available() > 0) {
            int toWrite = is.available();
            toWrite = toWrite > 255 ? 255 : toWrite;
            os.write(type);
            os.write((byte)toWrite);
            copyStream(is, os, toWrite);
        }
    }

    public void add(Tlv8Value v) throws IOException {
        InputStream is = new ByteArrayInputStream(v.getData());
        while (is.available() > 0) {
            int toWrite = is.available();
            toWrite = toWrite > 255 ? 255 : toWrite;
            os.write(v.getType());
            os.write((byte)toWrite);
            copyStream(is, os, toWrite);
        }
    }

    public byte[] encode() {
        return os.toByteArray();
    }

    private void copyStream(InputStream input, OutputStream output, int length) throws IOException {

        byte[] buffer = new byte[length];
        int remaining = length;
        int bytesRead;
        while ((bytesRead = input.read(buffer, 0, remaining)) != -1 && remaining > 0)
        {
            output.write(buffer, 0, bytesRead);
            remaining -= bytesRead;
        }
    }
}