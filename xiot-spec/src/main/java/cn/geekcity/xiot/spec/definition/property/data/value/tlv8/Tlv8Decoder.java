package cn.geekcity.xiot.spec.definition.property.data.value.tlv8;

import java.io.ByteArrayInputStream;
import java.io.IOException;

public class Tlv8Decoder {

    public void decode(byte[] body, Tlv8 tlv8) throws IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(body);

        while (bais.available() > 0) {
            byte type = (byte) (bais.read() & 0xFF);
            int length = bais.read();
            byte[] part = new byte[length];
            int len = bais.read(part);
            if (len < length) {
                throw new IOException("length > leftLength");
            }

            tlv8.add(new Tlv8Value(type, length, part));
        }
    }
}