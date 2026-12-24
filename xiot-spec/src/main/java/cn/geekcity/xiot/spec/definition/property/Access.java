package cn.geekcity.xiot.spec.definition.property;

import java.util.ArrayList;
import java.util.List;

public class Access {

    public static final int WRITABLE = 0x01;
    public static final int READABLE = 0x02;
    public static final int NOTIFIABLE = 0x04;
    public static final int ARGUMENT = 0x08;
    public static final int SCENE = 0x10;
    public static final int TIMED_WRITE = 0x20;

    private int value;

    public Access() {
    }

    public Access(boolean writable, boolean readable, boolean notifiable) {
        this(writable, readable, notifiable, false, false, false);
    }

    public Access(boolean writable, boolean readable, boolean notifiable, boolean argument, boolean scene) {
        this(writable, readable, notifiable, argument, scene, false);
    }

    public Access(boolean writable, boolean readable, boolean notifiable, boolean argument, boolean scene, boolean timedWrite) {
        setWritable(writable);
        setReadable(readable);
        setNotifiable(notifiable);
        setArgument(argument);
        setScene(scene);
        setTimedWrite(timedWrite);
    }

    public boolean isWritable() {
        return ((value & (WRITABLE | TIMED_WRITE)) != 0);
    }

    public boolean isTimedWrite() {
        return ((value & TIMED_WRITE) == TIMED_WRITE);
    }

    public boolean isReadable() {
        return ((value & READABLE) == READABLE);
    }

    public boolean isNotifiable() {
        return ((value & NOTIFIABLE) == NOTIFIABLE);
    }

    public boolean isArgument() {
        return ((value & ARGUMENT) == ARGUMENT);
    }

    public boolean isScene() {
        return ((value & SCENE) == SCENE);
    }

    public int setWritable(boolean settable) {
        if (settable) {
            value = (value | WRITABLE) & ~TIMED_WRITE;
        }
        else {
            value = (value & ~(WRITABLE | TIMED_WRITE));
        }

        return value;
    }

    public int setTimedWrite(boolean timedWrite) {
        if (timedWrite) {
            value = (value | TIMED_WRITE) & ~WRITABLE;
        }
        else {
            value = (value & ~TIMED_WRITE);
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

    public int setArgument(boolean argument) {
        if (argument) {
            value = (value | ARGUMENT);
        }
        else {
            value = (value & ~ARGUMENT);
        }

        return value;
    }

    public int setScene(boolean scene) {
        if (scene) {
            value = (value | SCENE);
        }
        else {
            value = (value & ~SCENE);
        }

        return value;
    }

    public static Access valueOf(List<String> list) {
        Access access = new Access();
        boolean write = false;
        boolean timedWrite = false;

        for (String v : list) {
            switch (v) {
                case "read":
                    access.setReadable(true);
                    break;

                case "write":
                    write = true;
                    break;

                case "timed-write":
                    timedWrite = true;
                    break;

                case "notify":
                    access.setNotifiable(true);
                    break;

                case "argument":
                    access.setArgument(true);
                    break;

                case "scene":
                    access.setScene(true);
                    break;

                default:
                    break;
            }
        }

        if (write && timedWrite) {
            throw new IllegalArgumentException("write and timed-write are mutually exclusive");
        }

        if (write) {
            access.setWritable(true);
        }

        if (timedWrite) {
            access.setTimedWrite(true);
        }

        return access;
    }

    public List<String> toList() {
        List<String> array = new ArrayList<>();

        if (isReadable()) {
            array.add("read");
        }

        if (isTimedWrite()) {
            array.add("timed-write");
        }
        else if (isWritable()) {
            array.add("write");
        }

        if (isNotifiable()) {
            array.add("notify");
        }

        if (isArgument()) {
            array.add("argument");
        }

        if (isScene()) {
            array.add("scene");
        }

        return array;
    }

    public static Access valueOf(int value) {
        Access type = new Access();
        if ((value & TIMED_WRITE) == TIMED_WRITE) {
            value = value & ~WRITABLE;
        }
        type.value = value;
        return type;
    }

    public int value() {
        return value;
    }
}