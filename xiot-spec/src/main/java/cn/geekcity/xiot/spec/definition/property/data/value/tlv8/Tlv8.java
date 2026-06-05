package cn.geekcity.xiot.spec.definition.property.data.value.tlv8;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

//import org.bouncycastle.util.encoders.Base64;

/**
 * TLV = Type Length Value
 */
public class Tlv8 extends DataValue<String> {

    private static final String TAG = "Tlv8";

    public void add(Tlv8Value newValue) {
        if (mergeValue) {
            Tlv8Value v = this.getValue(newValue.getType());
            if (v != null) {
                v.addData(newValue.getData());
                return;
            }
        }

        values.add(newValue);
    }

    public void add(byte type, byte value) {
        byte[] list = new byte[1];
        list[0] = value;
        this.add(type, list);
    }

    public void add(byte type, byte[] value) {
        if (mergeValue) {
            Tlv8Value v = this.getValue(type);
            if (v != null) {
                v.addData(value);
                return;
            }
        }

        values.add(new Tlv8Value(type, value));
    }

    public void loadFromBytes(byte[] body) throws IOException {
        loadFromBytes(body, true);
    }

    public void loadFromBytes(byte[] body, boolean mergeValue) throws IOException {
        this.mergeValue = mergeValue;
        Tlv8Decoder decoder = new Tlv8Decoder();
        decoder.decode(body, this);
    }

    public byte[] toBytes() throws IOException {
        Tlv8Encoder encoder = new Tlv8Encoder();
        for (Tlv8Value v : values) {
            encoder.add(v);
        }

        return encoder.encode();
    }

    public Tlv8Value getValue(byte type) {
        for (Tlv8Value v : values) {
            if (v.getType() == type) {
                return v;
            }
        }

        return null;
    }

    public List<Tlv8Value> getValues() {
        return values;
    }

    public List<Tlv8Value> getValues(byte type) {
        List<Tlv8Value> result = new ArrayList<>();

        for (Tlv8Value v : values) {
            if (v.getType() == type) {
                result.add(v);
            }
        }

        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");

        for (Tlv8Value v : values) {
            sb.append("[").append(v.toString()).append("], ");
        }

        sb.append("}");

        return sb.toString();
    }

    private boolean mergeValue = false;
    private final List<Tlv8Value> values = new ArrayList<>();

    public Tlv8() {
    }

    public Tlv8(byte[] bytes) throws IOException {
        loadFromBytes(bytes);
    }

    public Tlv8(byte[] bytes, boolean mergeValue) throws IOException {
        loadFromBytes(bytes, mergeValue);
    }

    @Override
    public String rawValue() {
        if (values.size() == 0) {
            return "";
        }

        String value = "";

//        try {
//            value = Base64.getEncoder().encodeToString(this.toBytes());
//            value = new String(Base64.encode(this.toBytes()));
//        } catch (IOException e) {
//            e.printStackTrace();
//        }

        return value;
    }

    public static Tlv8 valueOf(Object value) {
        Tlv8 tlv8 = new Tlv8();

        do {
            if (value.getClass() != String.class) {
                break;
            }

            String v = (String) value;
            if (v.length() == 0) {
                break;
            }

            // Base64-encoded
//            byte[] bytes = new byte[1];
//            byte[] bytes = Base64.getDecoder().decode((String) value);
//            byte[] bytes = Base64.decode((String) value);
//
//            try {
//                tlv8.loadFromBytes(bytes);
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
        } while (false);

        return tlv8;
    }
}