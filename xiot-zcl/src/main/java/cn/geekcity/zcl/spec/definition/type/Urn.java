package cn.geekcity.zcl.spec.definition.type;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Urn {

    private static final String URN = "urn";
    private String ns;
    private UrnType type = UrnType.UNDEFINED;
    private int value;
    private String name;

    private boolean valid = true;

    public Urn() {
    }

    public Urn(String ns, UrnType type, String name, String value) {
        this.ns = ns;
        this.type = type;
        this.name = name;
        this.value = Integer.parseInt(value, 16);
    }

    public Urn(String ns, UrnType type, String name, int value) {
        this.ns = ns;
        this.type = type;
        this.name = name;
        this.value = value;
    }

    public Urn(List<UrnType> types, String string, boolean exception) {

        do {
            String[] a = string.split(":");

            if (a.length != 5) {
                fail("invalid type: " + string, exception);
                break;
            }

            if (! this.init(a[0], a[1], a[2], a[3], a[4])) {
                this.fail("invalid type: " + string, exception);
                break;
            }

            if (!types.contains(this.type)) {
                fail("type not matched: " + string, exception);
                break;
            }
        } while (false);
    }

    public Urn(List<UrnType> types, String string) {
        this(types, string, false);
    }

    public Urn(UrnType t, String string, boolean exception) {
        this(Collections.singletonList(t), string, exception);
    }

    public Urn(UrnType t, String string) {
        this(Collections.singletonList(t), string, false);
    }

    private boolean init(String magic, String ns, String type, String value, String name) {
        if (! magic.equals(URN)) {
            return false;
        }

        if (ns.length() == 0) {
            return false;
        }

        if (type.length() == 0) {
            return false;
        }

        if (name.length() == 0) {
            return false;
        }

        if (value.length() == 0) {
            return false;
        }

        this.ns = ns;
        this.type = UrnType.fromString(type);
        this.name = name;
        this.value = Integer.parseInt(value, 16);

        return this.type != UrnType.UNDEFINED;
    }

    private void fail(String msg, boolean exception) {
        if (exception) {
            throw new IllegalArgumentException(msg);
        }

        this.valid = false;
    }

    public boolean valid() {
        return valid;
    }

    public boolean invalid() {
        return ! valid;
    }

    public String ns() {
        return ns;
    }

    public void ns(String ns) {
        this.ns = ns;
    }

    public UrnType type() {
        return type;
    }

    public void type(UrnType type) {
        this.type = type;
    }

    public String name() {
        return name;
    }

    public void name(String name) {
        this.name = name;
    }

    public int value() {
        return value;
    }

    public void value(int value) {
        this.value = value;
    }

    public String shortUUID() {
        return String.format("%04x", value);
    }

    @Override
    public String toString() {
        return String.format("%s:%s:%s:%s:%s", URN, ns, type.toString(), shortUUID(), name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Urn)) {
            return false;
        }

        Urn urn = (Urn) o;
        return value == urn.value &&
                Objects.equals(ns, urn.ns) &&
                type == urn.type &&
                Objects.equals(name, urn.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ns, type, name, value);
    }
}