package cn.geekcity.xiot.spec.definition.property;

import java.util.ArrayList;
import java.util.List;

public class Access {

    public static final int WRITABLE = 0x01;
    public static final int READABLE = 0x02;
    public static final int NOTIFIABLE = 0x04;
    private int value;

    public Access() {
    }

    public Access(boolean writable, boolean readable, boolean notifiable) {
        setWritable(writable);
        setReadable(readable);
        setNotifiable(notifiable);
    }

    public boolean isWritable() {
        return ((value & WRITABLE) == WRITABLE);
    }

    public boolean isReadable() {
        return ((value & READABLE) == READABLE);
    }

    public boolean isNotifiable() {
        return ((value & NOTIFIABLE) == NOTIFIABLE);
    }

    public int setWritable(boolean settable) {
        if (settable) {
            value = (value | WRITABLE);
        }
        else {
            value = (value & ~WRITABLE);
        }

        return value;
    }

    public int setReadable(boolean gettable) {
        if (gettable) {
            value = (value | READABLE);
        }
        else {
            value = (value & ~READABLE);
        }

        return value;
    }

    public int setNotifiable(boolean notifiable) {
        if (notifiable) {
            value = (value | NOTIFIABLE);
        }
        else {
            value = (value & ~NOTIFIABLE);
        }

        return value;
    }

    public static Access valueOf(List<String> list) {
        Access access = new Access();

        for (String v : list) {
            switch (v) {
                case "read":
                    access.setReadable(true);
                    break;

                case "write":
                    access.setWritable(true);
                    break;

                case "notify":
                    access.setNotifiable(true);
                    break;

                default:
                    break;
            }
        }

        return access;
    }

    public List<String> toList() {
        List<String> array = new ArrayList<>();

        if (isReadable()) {
            array.add("read");
        }

        if (isWritable()) {
            array.add("write");
        }

        if (isNotifiable()) {
            array.add("notify");
        }

        return array;
    }

    public static Access valueOf(int value) {
        Access type = new Access();
        type.value = value;
        return type;
    }

    public int value() {
        return value;
    }
}