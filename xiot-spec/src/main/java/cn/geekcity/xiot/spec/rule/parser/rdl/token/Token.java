package cn.geekcity.xiot.spec.rule.parser.rdl.token;

import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import cn.geekcity.xiot.spec.operation.value.AnyValue;
import cn.geekcity.xiot.spec.operation.value.AutoscalingValue;
import cn.geekcity.xiot.spec.operation.value.ReverseValue;

import java.util.HashMap;
import java.util.Map;

public class Token {

    public enum Type {
        KEY_IF,                 // IF
        KEY_THEN,               // THEN
        KEY_ENDIF,              // ENDIF
        KEY_AND,                // AND
        KEY_SLEEP,              // SLEEP
        KEY_REMIND,             // REMIND
        KEY_ANY,                // ANY
        KEY_REVERSE,            // REVERSE
        KEY_AUTOSCALING,        // AUTOSCALING

        XID3,                   // PropertyID, EventID
        EXID,                   // ExternalID

        OPERATE,                // =>

        NUMBER,                 // number, integer or float
        STRING,                 // string
        TRUE,                   // true
        FALSE,                  // false

        LEFT_PARENTHESES,       // (
        RIGHT_PARENTHESES,      // )

        // logical operator
        OP_AND,                 // &&
        OP_OR,                  // ||

        // comparison operator
        OP_EQUAL,               // ==
        OP_NOT_EQUAL,           // !=
        OP_GREATER,             // >
        OP_GREATER_OR_EQUAL,    // >=
        OP_LESS,                // <
        OP_LESS_OR_EQUAL,       // <=

        // for event
        LEFT_BRACE,             // {
        RIGHT_BRACE,            // }
        HASH,                   // #
        ASSIGNMENT,             // =
        SEMICOLON,              // ;
        COMMA,                  // ,

        // for Parser0
        EVENT_VALUE,            // {...}
    }

    private Type type;
    private byte[] bytes;
    private int offset;
    private int length;

    // for Parser0
    private final Map<Integer, ArgumentOperation> arguments = new HashMap<>();

    public Token(Type type, byte[] bytes, int offset, int length) {
        this.type = type;
        this.bytes = new byte[length];
        this.offset = offset;
        this.length = length;

        System.arraycopy(bytes, offset, this.bytes, 0, length);
    }

    public Token(Type type, int offset, int length) {
        this.type = type;
        this.offset = offset;
        this.length = length;
    }

    public Type type() {
        return type;
    }

    public Token type(Type type) {
        this.type = type;
        return this;
    }

    public int offset() {
        return offset;
    }

    public Token offset(int offset) {
        this.offset = offset;
        return this;
    }

    public int length() {
        return length;
    }

    public Token length(int length) {
        this.length = length;
        return this;
    }

    public Map<Integer, ArgumentOperation> arguments() {
        return arguments;
    }

    @Override
    public String toString() {
        if (type == Type.EVENT_VALUE) {

            StringBuilder b = new StringBuilder();

            b.append("{");

            int i = 1;
            int size = arguments.size();

            for (ArgumentOperation argument : arguments.values()) {
                b.append(argument);

                if (i < size) {
                    b.append(", ");
                }

                i++;
            }

            b.append("}");

            return b.toString();
        }

        if (bytes != null) {
            return new String(bytes);
        }

        return "null";
    }

    /**
     * 操作数: 数值
     * @return boolean
     */
    public boolean isValue() {
        switch (type) {
            case NUMBER:
            case STRING:
            case TRUE:
            case FALSE:
            case KEY_ANY:
            case KEY_REVERSE:
            case KEY_AUTOSCALING:
                return true;

            default:
                return false;
        }
    }

    /**
     * 运算符优先级
     * @return int
     */
    public int priority() {
        switch (type) {
            case LEFT_PARENTHESES:
            case RIGHT_PARENTHESES:
                return 4;

            case OP_EQUAL:
            case OP_NOT_EQUAL:
            case OP_GREATER:
            case OP_GREATER_OR_EQUAL:
            case OP_LESS:
            case OP_LESS_OR_EQUAL:
                return 2;

            case OP_AND:
            case OP_OR:
                return 1;

            default:
                return 0;
        }
    }

    /**
     * 运算符
     * @return boolean
     */
    public boolean isOperator() {
        switch (type) {
            case OP_AND:
            case OP_OR:
            case OP_EQUAL:
            case OP_NOT_EQUAL:
            case OP_GREATER:
            case OP_GREATER_OR_EQUAL:
            case OP_LESS:
            case OP_LESS_OR_EQUAL:
                return true;

            default:
                return false;
        }
    }

    /**
     * 操作数
     * @return boolean
     */
    public boolean isOperand() {
        switch (type) {
            case NUMBER:
            case STRING:
            case TRUE:
            case FALSE:
            case XID3:
            case EXID:
            case EVENT_VALUE:
            case KEY_ANY:
            case KEY_REVERSE:
            case KEY_AUTOSCALING:
                return true;

            default:
                return false;
        }
    }

    /**
     * 运算符：逻辑运算符
     * @return boolean
     */
    public boolean isLogicalOperator() {
        switch (type) {
            case OP_AND:
            case OP_OR:
                return true;

            default:
                return false;
        }
    }

    /**
     * 运算符：比较运算符
     * @return boolean
     */
    public boolean isComparisonOperator() {
        switch (type) {
            case OP_EQUAL:
            case OP_GREATER:
            case OP_GREATER_OR_EQUAL:
            case OP_LESS:
            case OP_LESS_OR_EQUAL:
            case OP_NOT_EQUAL:
                return true;

            default:
                return false;
        }
    }

    /**
     * 括号
     * @return boolean
     */
    public boolean isParentheses() {
        switch (type) {
            case LEFT_PARENTHESES:
            case RIGHT_PARENTHESES:
                return true;

            default:
                return false;
        }
    }

    public int getInteger() {
        String value = new String(bytes);

        if (type != Type.NUMBER) {
            throw new IllegalArgumentException("表达式错误，token不是数值: " + value);
        }

        if (value.contains(".")) {
            throw new IllegalArgumentException("表达式错误，token不是整数: " + value);
        }

        return Integer.parseInt(value);
    }

    public String getString() {
        return new String(bytes);
    }

    public Object getValue() {
        String value = new String(bytes);

        switch (type) {
            case NUMBER:
                if (value.contains(".")) {
                    return Float.parseFloat(value);
                } else {
                    return Integer.parseInt(value);
                }

                // BUG，居然和上面的判断是相反的
                // return value.contains(".") ? Float.parseFloat(value) : Integer.parseInt(value);

            case STRING:
                return new String(bytes);

            case TRUE:
                return true;

            case FALSE:
                return false;

            case KEY_ANY:
                return new AnyValue();

            case KEY_REVERSE:
                return new ReverseValue();

            case KEY_AUTOSCALING:
                return new AutoscalingValue();

            default:
                throw new IllegalArgumentException("表达式错误，token不是合法的属性值: " + value);
        }
    }
}
