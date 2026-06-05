package cn.geekcity.zcl.spec.definition.attribute.data;

import cn.geekcity.zcl.spec.definition.attribute.data.value.*;

import java.util.Locale;

public enum DataFormat {

    UNKNOWN("unknown"),
    DATA8("data8"),
    ENUM8("enum8"),
    ENUM16("enum16"),
    MAP8("map8"),
    MAP16("map16"),
    MAP32("map32"),
    UINT8("uint8"),
    UINT16("uint16"),
    UINT24("uint24"),
    UINT32("uint32"),
    INT8("int8"),
    INT16("int16"),
    INT24("int24"),
    INT32("int32"),
    STRING("string"),
    BOOL("bool"),
    OCTSTR("octstr"),
    UTC("UTC"),
    EUI64("EUI64")
    ;

    private final String string;

    DataFormat(String string) {
        this.string = string;
    }

    @Override
    public String toString() {
        return string;
    }

    public static DataFormat from(String s) throws IllegalArgumentException {
        for (DataFormat t : values()) {
            if (t.toString().equals(s)) {
                return t;
            }
        }

        throw new IllegalArgumentException("format invalid: " + s);
    }

    public boolean check(DataValue value) {
        switch (this) {
            case BOOL:
                return (value.getClass() == Vbool.class);

            case DATA8:
                return (value.getClass() == Vdata8.class);

            case ENUM8:
                return (value.getClass() == Venum8.class);

            case ENUM16:
                return (value.getClass() == Venum16.class);

            case EUI64:
                return (value.getClass() == Veui64.class);

            case UINT8:
                return (value.getClass() == Vuint8.class);

            case UINT16:
                return (value.getClass() == Vuint16.class);

            case UINT24:
                return (value.getClass() == Vuint24.class);

            case UINT32:
                return (value.getClass() == Vuint32.class);

            case MAP8:
                return (value.getClass() == Vmap8.class);

            case MAP16:
                return (value.getClass() == Vmap16.class);

            case MAP32:
                return (value.getClass() == Vmap32.class);

            case OCTSTR:
                return (value.getClass() == Voctstr.class);

            case STRING:
                return (value.getClass() == Vstring.class);

            case INT8:
                return (value.getClass() == Vint8.class);

            case INT16:
                return (value.getClass() == Vint16.class);

            case INT24:
                return (value.getClass() == Vint24.class);

            case INT32:
                return (value.getClass() == Vint32.class);

            default:
                break;
        }

        return false;
    }

    public boolean check(DataValue min, DataValue max, DataValue step) {
        return min.lessEquals(max);
    }

    public boolean validate(DataValue value, DataValue min, DataValue max, DataValue step) {
        return (step == null) ? value.validate(min, max) : value.validate(min, max, step);
    }

    public String getFormatJavaBase() {
        switch (this) {
            case BOOL:
                return "boolean";

            case DATA8:
            case ENUM8:
            case ENUM16:
                return "integer";

            case UINT8:
            case UINT16:
            case UINT24:
            case UINT32:
            case INT8:
            case INT16:
            case INT24:
            case INT32:
            case EUI64:
                return "long";

            case STRING:
            case OCTSTR:
                return "string";

            default:
                return "unknown";
        }
    }

    public Class<?> getJavaClass() throws RuntimeException {
        switch (this) {
            case BOOL:
                return Vbool.class;

            case DATA8:
                return Vdata8.class;

            case ENUM8:
                return Venum8.class;

            case ENUM16:
                return Venum16.class;

            case EUI64:
                return Veui64.class;

            case INT8:
                return Vint8.class;

            case INT16:
                return Vint16.class;

            case INT24:
                return Vint24.class;

            case MAP8:
                return Vmap8.class;

            case MAP16:
                return Vmap16.class;

            case MAP32:
                return Vmap32.class;

            case OCTSTR:
                return Voctstr.class;

            case STRING:
                return Vstring.class;

            case INT32:
                return Vint32.class;

            case UINT8:
                return Vuint8.class;

            case UINT16:
                return Vuint16.class;

            case UINT24:
                return Vuint24.class;

            case UINT32:
                return Vuint32.class;

            default:
                throw new RuntimeException("DataFormat invalid");
        }
    }

    public Object createObjectValue(String string) throws IllegalArgumentException  {
        Object v;

        switch (this) {
            case BOOL:
                v = DataFormat.BooleanValueOf(string);
                break;

            case DATA8:
            case ENUM8:
            case ENUM16:
                v = Integer.valueOf(string);
                break;

            case EUI64:
            case UINT8:
            case UINT16:
            case UINT24:
            case UINT32:
            case INT8:
            case INT16:
            case INT24:
            case INT32:
                v = Long.valueOf(string);
                break;

            case OCTSTR:
            case STRING:
                v = string;
                break;

            default:
                throw new IllegalArgumentException("createObjectValue failed, invalid type");
        }

        return v;
    }

    public DataValue createDefaultValue() {
        DataValue v;

        switch (this) {
            case BOOL:
                v = new Vbool();
                break;

            case DATA8:
                v = new Vdata8();
                break;

            case ENUM8:
                v = new Venum8();
                break;

            case ENUM16:
                v = new Venum16();
                break;

            case EUI64:
                v = new Veui64();
                break;

            case INT8:
                v = new Vint8();
                break;

            case INT16:
                v = new Vint16();
                break;

            case INT24:
                v = new Vint24();
                break;

            case INT32:
                v = new Vint32();
                break;

            case MAP8:
                v = new Vmap8();
                break;

            case MAP16:
                v = new Vmap16();
                break;

            case MAP32:
                v = new Vmap32();
                break;

            case OCTSTR:
                v = new Voctstr();
                break;

            case STRING:
                v = new Vstring();
                break;

            case UINT8:
                v = new Vuint8();
                break;

            case UINT16:
                v = new Vuint16();
                break;

            case UINT24:
                v = new Vuint24();
                break;

            case UINT32:
                v = new Vuint32();
                break;

            case UTC:
                v = new Vutc();
                break;

            default:
                throw new IllegalArgumentException("createObjectValue failed, invalid type");
        }

        return v;
    }

    public DataValue createValue(Object value) {
        DataValue v;

        switch (this) {
            case BOOL:
                v = Vbool.valueOf(value);
                break;

            case DATA8:
                v = Vdata8.valueOf(value);
                break;

            case ENUM8:
                v = Venum8.valueOf(value);
                break;

            case ENUM16:
                v = Venum16.valueOf(value);
                break;

            case EUI64:
                v = Veui64.valueOf(value);
                break;

            case INT8:
                v = Vint8.valueOf(value);
                break;

            case INT16:
                v = Vint16.valueOf(value);
                break;

            case INT24:
                v = Vint24.valueOf(value);
                break;

            case INT32:
                v = Vint32.valueOf(value);
                break;

            case MAP8:
                v = Vmap8.valueOf(value);
                break;

            case MAP16:
                v = Vmap16.valueOf(value);
                break;

            case MAP32:
                v = Vmap32.valueOf(value);
                break;

            case OCTSTR:
                v = Voctstr.valueOf(value);
                break;

            case STRING:
                v = Vstring.valueOf(value);
                break;

            case UINT8:
                v = Vuint8.valueOf(value);
                break;

            case UINT16:
                v = Vuint16.valueOf(value);
                break;

            case UINT24:
                v = Vuint24.valueOf(value);
                break;

            case UINT32:
                v = Vuint32.valueOf(value);
                break;

            case UTC:
                v = Vutc.valueOf(value);
                break;

            default:
                throw new IllegalArgumentException("createValue failed, invalid type");
        }

        return v;
    }

    private static Boolean BooleanValueOf(String string) {
        if (string == null) {
            return false;
        }

        String v = string.toUpperCase(Locale.ENGLISH);

        if (v.equals("1") || v.equals("YES") || v.equals("TRUE")) {
            return true;
        }

        if (v.equals("0") || v.equals("NO") || v.equals("FALSE")) {
            return false;
        }

        throw new IllegalArgumentException("BooleanValueOf failed: " + string);
    }
}
