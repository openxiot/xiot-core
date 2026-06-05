package cn.geekcity.xiot.spec.definition.urn;

import java.util.*;

public class Urn {

    private static final String URN = "urn";

    private String ns;
    private UrnType type = UrnType.UNDEFINED;
    private String name;
    private int value;

    private String v1modified;
    private String v2modified;
    private String v2template;

    private String organization;
    private String model;
    private int version;

    private UrnStyle style = UrnStyle.SPEC;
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

            if (a.length < 5) {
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

            switch (a.length) {
                // specification type: urn:homekit-spec:device:fan:00000000
                case 5:
                    this.style = UrnStyle.SPEC;
                    break;

                // v1 instance type => urn:xxx-spec:device:fan:00000000:geek-fff-abc
                case 6:
                    this.style = UrnStyle.V1;
                    this.v1modified = a[5].toLowerCase();
                    break;

                // v2 instance type style => urn:xxx-spec:device:fan:00000000:geek-fff-abc:1
                case 7:
                    this.style = UrnStyle.V2;
                    this.v2modified = a[5].toLowerCase();
                    this.version = Integer.parseInt(a[6], 10);
                    break;

                case 8:
                    if (a[7].startsWith("0000")) {
                        // v2 instance type with template => urn:xxx-spec:device:fan:00000000:geek-fff:1:00008C07
                        this.style = UrnStyle.V2_TEMPLATE;
                        this.v2modified = a[5].toLowerCase();
                        this.version = Integer.parseInt(a[6], 10);
                        this.v2template = a[7].toLowerCase();
                    } else {
                        // xiot instance type style => urn:homekit-spec:device:fan:00000000:geek:fff:1
                        this.style = UrnStyle.XIOT;
                        this.organization = a[5].toLowerCase();
                        this.model = a[6].toLowerCase();
                        this.version = Integer.parseInt(a[7], 10);

                        if (this.organization.isEmpty()) {
                            fail("invalid urn, field: organization is empty", exception);
                            break;
                        }

                        if (this.model.isEmpty()) {
                            fail("invalid urn, field: model is empty", exception);
                            break;
                        }
                    }
                    break;

                default:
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

    private boolean init(String magic, String ns, String type, String name, String value) {
        if (! magic.equals(URN)) {
            // throw new IllegalArgumentException("type not start with urn: " + magic);
            return false;
        }

        if (ns.isEmpty()) {
//            throw new IllegalArgumentException("invalid urn, field: namespace is empty");
            return false;
        }

        if (type.isEmpty()) {
//            throw new IllegalArgumentException("invalid urn, field: type is empty");
            return false;
        }

        if (name.isEmpty()) {
//            throw new IllegalArgumentException("invalid urn, field: name is empty");
            return false;
        }

        if (value.isEmpty()) {
//            throw new IllegalArgumentException("invalid urn, field: value is empty");
            return false;
        }

        this.ns = ns;
        this.type = UrnType.fromString(type);
        this.name = name.toLowerCase();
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

    public String modified() {
        switch (this.style) {
            case V1:
                return this.v1modified;

            case V2:
            case V2_TEMPLATE:
                return this.v2modified;

            default:
                return null;
        }
    }

    public void modified(String modified) {
        switch (this.style) {
            case V1:
                this.v1modified = modified;
                break;

            case V2:
            case V2_TEMPLATE:
                this.v2modified = modified;
                break;

            default:
                break;
        }
    }

    public String organization() {
        return this.organization;
    }

    public void organization(String organization) {
        this.organization = organization;
    }

    public String model() {
        return this.model;
    }

    public void model(String model) {
        this.model = model;
    }

    public int version() {
        return version;
    }

    public void version(int version) {
        this.version = version;
    }

    public void versionIncrease() {
        this.version ++;
    }

    public void versionDecrease() {
        this.version --;
    }

    public String template() {
        return v2template;
    }

    public void template(String template) {
        this.v2template = template;
    }

    public UrnStyle style() {
        return style;
    }

    public void style(UrnStyle style) {
        this.style = style;
    }

    public String getUUID(boolean capital) {
        if (capital) {
            return String.format("%X", value);
        } else {
            return String.format("%x", value);
        }
    }

    public String getShortUUID() {
        return ns.startsWith("miot-spec") ? String.format("%08X", value) : String.format("%08x", value);
    }

    public String getFullUUID() {
        return String.format("%08x%s", value, UrnNamespace.getInstance().getSuffixUUID(ns));
    }

    @Override
    public Urn clone() {
        Urn urn = new Urn();
        urn.ns = ns;
        urn.type = type;
        urn.name = name;
        urn.value = value;
        urn.v1modified = v1modified;
        urn.v2modified = v2modified;
        urn.v2template = v2template;
        urn.organization = organization;
        urn.model = model;
        urn.version = version;
        urn.style = style;
        urn.valid = valid;
        return urn;
    }
    
    public String toStringWithoutVersion() {
        switch (this.style) {
            case V2:
                return String.format("%s:%s:%s:%s:%s:%s", URN, ns, type.toString(), name, getShortUUID(), v2modified);

            case XIOT:
                return String.format("%s:%s:%s:%s:%s:%s:%s", URN, ns, type.toString(), name, getShortUUID(), organization, model);

            default:
                return toString();
        }
    }

    @Override
    public String toString() {
        String string;

        switch (this.style) {
            case SPEC:
                string = String.format("%s:%s:%s:%s:%s", URN, ns, type.toString(), name, getShortUUID());
                break;

            case V1:
                string = String.format("%s:%s:%s:%s:%s:%s", URN, ns, type.toString(), name, getShortUUID(), v1modified);
                break;

            case V2:
                string = String.format("%s:%s:%s:%s:%s:%s:%d", URN, ns, type.toString(), name, getShortUUID(), v2modified, version);
                break;

            case V2_TEMPLATE:
                string = String.format("%s:%s:%s:%s:%s:%s:%d:%s", URN, ns, type.toString(), name, getShortUUID(), v2modified, version, v2template);
                break;

            case XIOT:
                string = String.format("%s:%s:%s:%s:%s:%s:%s:%d", URN, ns, type.toString(), name, getShortUUID(), organization, model, version);
                break;

            default:
                string = "";
                break;
        }

        return string;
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
                version == urn.version &&
                Objects.equals(ns, urn.ns) &&
                type == urn.type &&
                Objects.equals(name, urn.name) &&
                Objects.equals(v1modified, urn.v1modified) &&
                Objects.equals(v2modified, urn.v2modified) &&
                Objects.equals(v2template, urn.v2template) &&
                organization.equals(urn.organization) &&
                model.equals(urn.model) &&
                style == urn.style;
    }

    @Override
    public int hashCode() {
        return Objects.hash(ns, type, name, value, v1modified, v2modified, v2template, organization, model, version, style);
    }
}