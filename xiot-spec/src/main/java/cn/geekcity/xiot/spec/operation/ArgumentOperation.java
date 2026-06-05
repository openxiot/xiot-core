package cn.geekcity.xiot.spec.operation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ArgumentOperation {

    private final int piid;
    private final List<Object> values = new ArrayList<>();

    public ArgumentOperation(ArgumentOperation other) {
        this(other.piid, other.values);
    }

    public ArgumentOperation(int piid) {
        this(piid, null);
    }

    public ArgumentOperation(int piid, Object value) {
        this.piid = piid;
        this.values.add(value);
    }

    public ArgumentOperation(int piid, List<?> values) {
        this.piid = piid;
        if (values != null) {
            this.values.addAll(values);
        }
    }

    public int piid() {
        return piid;
    }

    public List<Object> values() {
        return values;
    }

    @Override
    public String toString() {
        StringBuilder b = new StringBuilder();

        b.append("#");
        b.append(piid);
        b.append(" = ");

        for (int i = 0; i < values.size(); i++) {
            Object value = values.get(i);

            if (value instanceof String) {
                b.append("\"");
                b.append(value);
                b.append("\"");
            } else {
                b.append(value);
            }

            if ((i + 1) < values.size()) {
                b.append(", ");
            }
        }

        return b.toString();
    }

    public static String toString(Map<Integer, ArgumentOperation> arguments) {
        return toString(arguments, false, false);
    }

    public static String toString(Map<Integer, ArgumentOperation> arguments, boolean pretty, boolean tab) {
        StringBuilder b = new StringBuilder();

        if (pretty) {
            b.append("\n");
            b.append("    ");

            if (tab) {
                b.append("    ");
            }
        }

        int i = 1;
        for (Map.Entry<Integer, ArgumentOperation> entry : arguments.entrySet()) {
            ArgumentOperation o = entry.getValue();

            b.append(o.toString());

            if (i < arguments.size()) {
                b.append(",");

                if (pretty) {
                    b.append("\n");
                    b.append("    ");

                    if (tab) {
                        b.append("    ");
                    }
                } else {
                    b.append(" ");
                }
            }

            i++;
        }

        return b.toString();
    }
}
