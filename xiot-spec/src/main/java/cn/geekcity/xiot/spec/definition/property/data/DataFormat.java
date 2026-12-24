package cn.geekcity.xiot.spec.definition.property.data;

import cn.geekcity.xiot.spec.definition.property.data.value.*;
import cn.geekcity.xiot.spec.definition.property.data.value.tlv8.Tlv8;

import java.util.Locale;

public enum DataFormat {

    /**
     * DataFormat for Property Value
     */
    UNKNOWN("unknown"),
    BOOL("bool"),
    UINT8("uint8"),
    UINT16("uint16"),
    UINT32("uint32"),
    INT8("int8"),
    INT16("int16"),
    INT32("int32"),
    INT64("int64"),
    FLOAT("float"),
    STRING("string"),
    HEX("hex"),
    TLV8("tlv8"),
    COMBINATION("combination"),
    ARRAY("array"),
    TIMESTAMP("timestamp"),
    BITMAP8("8-bitmap"),
    BITMAP16("16-bitmap"),
    BITMAP32("32-bitmap"),

    BITMASK8("bitmask8"),
    BITMASK16("bitmask16"),
    SCALED16("scaled16"),
    SCALED32("scaled32"),
    ;

    private static final String TAG = "DataFormat";
    private final String string;

    DataFormat(String string) {
        this.string = string;
    }

    @Override
    public String toString() {
        return string;
    }

    public boolean requiresScale() {
        return this == SCALED16 || this == SCALED32;
    }

    public static DataFormat from(String s) throws IllegalArgumentException {
        for (DataFormat T : values()) {
            if (T.toString().equals(s)) {
                return T;
            }
        }

        throw new IllegalArgumentException("DataFormat invalid: " + s);
    }

    public <T> boolean check(DataValue<T> value) {
        switch (this) {
            case BOOL:
                return (value.getClass() == Vbool.class);

            case UINT8:
                return (value.getClass() == Vuint8.class);

            case UINT16:
                return (value.getClass() == Vuint16.class);

            case UINT32:
                return (value.getClass() == Vuint32.class);

            case INT8:
                return (value.getClass() == Vint8.class);

            case INT16:
                return (value.getClass() == Vint16.class);

            case INT32:
                return (value.getClass() == Vint32.class);

            case INT64:
                return (value.getClass() == Vint64.class);

            case FLOAT:
                return (value.getClass() == Vfloat.class);

            case STRING:
                return (value.getClass() == Vstring.class);

            case HEX:
                return (value.getClass() == Vhex.class);

            case TLV8:
                return (value.getClass() == Tlv8.class);

            case COMBINATION:
                return (value.getClass() == Vcombination.class);

            case ARRAY:
                return (value.getClass() == Varray.class);

            case TIMESTAMP:
                return (value.getClass() == Vtimestamp.class);

            case BITMAP8:
                return (value.getClass() == Vbitmap8.class);

            case BITMAP16:
                return (value.getClass() == Vbitmap16.class);

            case BITMAP32:
                return (value.getClass() == Vbitmap32.class);

            case BITMASK8:
                return (value.getClass() == Vbitmask8.class);

            case BITMASK16:
                return (value.getClass() == Vbitmask16.class);

            case SCALED16:
                return (value.getClass() == Vscaled16.class);

            case SCALED32:
                return (value.getClass() == Vscaled32.class);

            default:
                break;
        }

        return false;
    }

    public boolean check(DataValue<?> min, DataValue<?> max, DataValue<?> step) {
        return min.lessEquals(max);
    }

    public boolean validate(DataValue<?> value, DataValue<?> min, DataValue<?> max, DataValue<?> step) {
        return (step == null) ? value.validate(min, max) : value.validate(min, max, step);
    }

    public String getJavaRowName() {
        switch (this) {
            case BOOL:
                return "boolean";

            case UINT8:
            case UINT16:
            case UINT32:
            case INT8:
            case INT16:
            case INT32:
            case SCALED16:
                return "int";

            case INT64:
            case SCALED32:
                return "long";

            case FLOAT:
                return "float";

            case STRING:
            case HEX:
            case TLV8:
                return "string";

            case COMBINATION:
                return "object";

            case ARRAY:
                return "array";

            case TIMESTAMP:
            case BITMAP32:
                return "long";

            case BITMAP8:
            case BITMAP16:
            case BITMASK8:
            case BITMASK16:
                return "int";

            default:
                return "unknown";
        }
    }

    public String geJavaClassName() {
        switch (this) {
            case BOOL:
                return "Boolean";

            case UINT8:
            case UINT16:
            case INT8:
            case INT16:
            case INT32:
            case SCALED16:
                return "Integer";

            case UINT32:
            case INT64:
            case TIMESTAMP:
            case BITMAP32:
            case SCALED32:
                return "Long";

            case BITMAP8:
            case BITMAP16:
            case BITMASK8:
            case BITMASK16:
                return "Integer";

            case FLOAT:
                return "Double";

            case STRING:
            case HEX:
            case TLV8:
                return "String";

            case COMBINATION:
                return "Object";

            case ARRAY:
                return "List";

            default:
                return "unknown";
        }
    }

    public Class<?> getJavaClass() throws RuntimeException {
        switch (this) {
            case BOOL:
                return Vbool.class;

            case UINT8:
                return Vuint8.class;

            case UINT16:
                return Vuint16.class;

            case UINT32:
                return Vuint32.class;

            case INT8:
                return Vint8.class;

            case INT16:
                return Vint16.class;

            case INT32:
                return Vint32.class;

            case INT64:
                return Vint64.class;

            case FLOAT:
                return Vfloat.class;

            case STRING:
                return Vstring.class;

            case HEX:
                return Vhex.class;

            case TLV8:
                return Tlv8.class;

            case COMBINATION:
                return Vcombination.class;

            case ARRAY:
                return Varray.class;

            case TIMESTAMP:
                return Vtimestamp.class;

            case BITMAP8:
                return Vbitmap8.class;

            case BITMAP16:
                return Vbitmap16.class;

            case BITMAP32:
                return Vbitmap32.class;

            case BITMASK8:
                return Vbitmask8.class;

            case BITMASK16:
                return Vbitmask16.class;

            case SCALED16:
                return Vscaled16.class;

            case SCALED32:
                return Vscaled32.class;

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

            case UINT8:
            case UINT16:
            case UINT32:
            case INT8:
            case INT16:
            case INT32:
            case INT64:
            case TIMESTAMP:
            case BITMAP8:
            case BITMAP16:
            case BITMAP32:
            case BITMASK8:
            case BITMASK16:
            case SCALED16:
            case SCALED32:
                v = Long.valueOf(string);
                break;

            case FLOAT:
                if (string.equals("0")) {
                    string = "0.0f";
                }
                v = Float.valueOf(string);
                break;

            case STRING:
                v = string;
                break;

            case HEX:
                v = Integer.valueOf(string);
                break;

            case COMBINATION:
            case ARRAY:
            default:
                throw new IllegalArgumentException("createObjectValue failed, invalid type");
        }

        return v;
    }

    @SuppressWarnings("unchecked")
    public <T> DataValue<T> createDefaultValue() {
        DataValue<?> v;

        switch (this) {
            case BOOL:
                v = new Vbool();
                break;

            case UINT8:
                v = new Vuint8();
                break;

            case UINT16:
                v = new Vuint16();
                break;

            case UINT32:
                v = new Vuint32();
                break;

            case INT8:
                v = new Vint8();
                break;

            case INT16:
                v = new Vint16();
                break;

            case INT32:
                v = new Vint32();
                break;

            case INT64:
                v = new Vint64();
                break;

            case FLOAT:
                v = new Vfloat();
                break;

            case STRING:
                v = new Vstring();
                break;

            case HEX:
                v = new Vhex();
                break;

            case TLV8:
                v = new Tlv8();
                break;

            case COMBINATION:
                v = new Vcombination();
                break;

            case ARRAY:
                v = new Varray();
                break;

            case TIMESTAMP:
                v = new Vtimestamp();
                break;

            case BITMAP8:
                v = new Vbitmap8();
                break;

            case BITMAP16:
                v = new Vbitmap16();
                break;

            case BITMAP32:
                v = new Vbitmap32();
                break;

            case BITMASK8:
                v = new Vbitmask8();
                break;

            case BITMASK16:
                v = new Vbitmask16();
                break;

            case SCALED16:
                v = new Vscaled16();
                break;

            case SCALED32:
                v = new Vscaled32();
                break;

            default:
                throw new IllegalArgumentException("createObjectValue failed, invalid type");
        }

        return (DataValue<T>) v;
    }

    public <T extends DataValue<?>> T createValue(Object value) {
        DataValue<?> v;

        switch (this) {
            case BOOL:
                v = Vbool.valueOf(value);
                break;

            case UINT8:
                v = Vuint8.valueOf(value);
                break;

            case UINT16:
                v = Vuint16.valueOf(value);
                break;

            case UINT32:
                v = Vuint32.valueOf(value);
                break;

            case INT8:
                v = Vint8.valueOf(value);
                break;

            case INT16:
                v = Vint16.valueOf(value);
                break;

            case INT32:
                v = Vint32.valueOf(value);
                break;

            case INT64:
                v = Vint64.valueOf(value);
                break;

            case FLOAT:
                v = Vfloat.valueOf(value);
                break;

            case STRING:
                v = Vstring.valueOf(value);
                break;

            case HEX:
                v = Vhex.valueOf(value);
                break;

            case TLV8:
                v = Tlv8.valueOf(value);
                break;

            case COMBINATION:
                v = Vcombination.valueOf(value);
                break;

            case ARRAY:
                v = Varray.valueOf(value);
                break;

            case TIMESTAMP:
                v = Vtimestamp.valueOf(value);
                break;

            case BITMAP8:
                v = Vbitmap8.valueOf(value);
                break;

            case BITMAP16:
                v = Vbitmap16.valueOf(value);
                break;

            case BITMAP32:
                v = Vbitmap32.valueOf(value);
                break;

            case BITMASK8:
                v = Vbitmask8.valueOf(value);
                break;

            case BITMASK16:
                v = Vbitmask16.valueOf(value);
                break;

            case SCALED16:
                v = Vscaled16.valueOf(value);
                break;

            case SCALED32:
                v = Vscaled32.valueOf(value);
                break;

            default:
                throw new IllegalArgumentException("createValue failed, invalid type");
        }

        return (T) v;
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