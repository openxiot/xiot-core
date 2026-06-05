package cn.geekcity.zcl.spec.definition.attribute;

import java.util.ArrayList;
import java.util.List;

public class Access {

    public static final int WRITABLE = 0x01;
    public static final int READABLE = 0x02;
    public static final int REPORTABLE = 0x04;
    private int value;

    public Access() {
    }

    public boolean writable() {
        return ((value & WRITABLE) == WRITABLE);
    }

    public boolean readable() {
        return ((value & READABLE) == READABLE);
    }

    public boolean reportable() {
        return ((value & REPORTABLE) == REPORTABLE);
    }

    public int writable(boolean settable) {
        if (settable) {
            value = (value | WRITABLE);
        }
        else {
            value = (value & ~WRITABLE);
        }

        return value;
    }

    public int readable(boolean gettable) {
        if (gettable) {
            value = (value | READABLE);
        }
        else {
            value = (value & ~READABLE);
        }

        return value;
    }

    public int reportable(boolean notifiable) {
        if (notifiable) {
            value = (value | REPORTABLE);
        }
        else {
            value = (value & ~REPORTABLE);
        }

        return value;
    }

    public static Access valueOf(List<String> list) {
        Access type = new Access();

        for (String v : list) {
            switch (v) {
                case "read":
                    type.readable(true);
                    break;

                case "write":
                    type.writable(true);
                    break;

                case "reportable":
                    type.reportable(true);
                    break;

                default:
                    break;
            }
        }

        return type;
    }

    public List<String> toList() {
        List<String> array = new ArrayList<>();

        if (readable()) {
            array.add("read");
        }

        if (writable()) {
            array.add("write");
        }

        if (reportable()) {
            array.add("reportable");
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
