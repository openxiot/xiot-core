package cn.geekcity.xiot.spec.definition.property.data.value.tlv8;

public class Tlv8Value {

    private final byte type;
    private int length;
    private byte[] data;

    public Tlv8Value(byte type, int len, byte[] data) {
        this.type = type;
        this.length = len;
        this.data = data;
    }

    public Tlv8Value(byte type, byte[] data) {
        this.type = type;
        this.length = data.length;
        this.data = data;
    }

    public Tlv8Value(byte type, byte b) {
        this.type = type;
        this.length = 1;
        this.data = new byte[1];
        this.data[0] = b;
    }

    public byte getType() {
        return type;
    }

    public int getLength() {
        return length;
    }

    public byte[] getData() {
        return data;
    }

    public void addData(byte b) {
        byte[] other = new byte[1];
        other[0] = b;
        addData(other);
    }

    public void addData(byte[] other) {
        byte[] newData = new byte[this.length + other.length];
        System.arraycopy(this.data, 0, newData, 0, this.length);
        System.arraycopy(other, 0, newData, this.length, other.length);
        this.length = newData.length;
        this.data = newData;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append(type);
        sb.append(" ");
        sb.append(length);
        sb.append(" (");
        for (byte b : data) {
            sb.append(String.format(" %02X", b));
        }
        sb.append(")}");

        return sb.toString();
    }
}