package cn.geekcity.xiot.spec.rule.parser.rdl.condition.parser2;

import cn.geekcity.xiot.spec.rule.condition.*;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.rule.condition.time.BetweenCondition;
import cn.geekcity.xiot.spec.rule.condition.time.ClockCondition;
import cn.geekcity.xiot.spec.rule.condition.time.CustomDayCondition;
import cn.geekcity.xiot.spec.rule.condition.time.LegalDayCondition;
import cn.geekcity.xiot.spec.rule.parser.rdl.token.Token;
import cn.geekcity.xiot.spec.xid.EventID;
import cn.geekcity.xiot.spec.xid.PropertyID;

import java.util.Collections;
import java.util.Stack;

public final class Parser2 {

    private Stack<Token2> stack;
    private State2 state = State2.INIT;
    private Token id1;
    private Token id2;
    private Token value;

    /**
     * 将一阶逆波兰表达式加工成二阶逆波兰表达式
     *
     * @param tokens 一阶逆波兰表达式
     * @return token2 二阶逆波兰表达式
     */
    public Stack<Token2> parse(Stack<Token> tokens) {
        stack = new Stack<>();
        state = State2.INIT;

        while (!tokens.isEmpty()) {
            parse(tokens.pop());
        }

        Collections.reverse(stack);

        return stack;
    }

    private void parse(Token token) {
        switch (state) {
            case INIT:
                handleStateInit(token);
                break;

            case ID1:
                handleStateID1(token);
                break;

            case ID2:
                handleStateID2(token);
                break;

            case EX_ID:
                handleStateEX_ID(token);
                break;

            case P_V:
                handleStateP_V(token);
                break;

            case EX_V:
                handleStateEX_V(token);
                break;

            case EVENT_V:
                handleStateEVENT_V(token);
                break;

            case P_C:
                handleStateP_C(token);
                break;

            case EX_C:
                handleStateEX_C(token);
                break;

            case EVENT_C:
                handleStateEVENT_C(token);
                break;

            case L:
                handleStateL(token);
                break;

            default:
                throw new IllegalArgumentException("state undefined: " + state);
        }
    }

    private void handleStateInit(Token token) {
        if (token.type() == Token.Type.XID3) {
            id1 = token;
            state = State2.ID1;
            return;
        }

        if (token.type() == Token.Type.EXID) {
            id1 = token;
            state = State2.EX_ID;
            return;
        }

        throw new IllegalArgumentException("state is INIT, token expected is ID, but token is " + token.type() + ": " + token);
    }

    private void handleStateID1(Token token) {
        if (token.type() == Token.Type.XID3) {
            id2 = token;
            state = State2.ID2;
            return;
        }

        if (token.isValue()) {
            value = token;
            state = State2.P_V;
            return;
        }

        if (token.type() == Token.Type.EVENT_VALUE) {
            value = token;
            state = State2.EVENT_V;
            return;
        }

        throw new IllegalArgumentException("state is P1, token expected is ID or Value, but token is " + token.type() + ": " + token);
    }

    private void handleStateID2(Token token) {
        if (token.isComparisonOperator()) {
            ComparisonOperator operator = ComparisonOperator.fromString(token.toString());
            stack.push(new Token2(new PropertyCondition(getPropertyId(id1), operator, getPropertyId(id2))));
            state = State2.P_C;
            id1 = null;
            id2 = null;
            return;
        }

        throw new IllegalArgumentException("state is P2, token expected is ComparisonOperator, but token is " + token.type() + ": " + token);
    }

    private void handleStateP_V(Token token) {
        if (token.isComparisonOperator()) {
            ComparisonOperator operator = ComparisonOperator.fromString(token.toString());
            stack.push(new Token2(new PropertyCondition(getPropertyId(id1), operator, value.getValue())));
            state = State2.P_C;
            id1 = null;
            value = null;
            return;
        }

        throw new IllegalArgumentException("state is P_V, token expected is ComparisonOperator, but token is " + token.type() + ": " + token);
    }

    private void handleStateEX_V(Token token) {
        if (token.isComparisonOperator()) {
            ComparisonOperator operator = ComparisonOperator.fromString(token.toString());
            AbstractCondition condition;
            switch (id1.toString()) {
                case ExternalType.CLOCK:
                    condition = new ClockCondition(value.getValue().toString());
                    break;

                case ExternalType.CUSTOM_DAY:
                    condition = new CustomDayCondition(value.getValue().toString());
                    break;

                case ExternalType.BETWEEN:
                    condition = new BetweenCondition(value.getValue().toString());
                    break;

                case ExternalType.LEGAL_DAY:
                    condition = new LegalDayCondition(value.getValue().toString());
                    break;

                default:
                    condition = new ExternalCondition(id1.toString(), operator, value.getValue());
                    break;
            }

            stack.push(new Token2(condition));
            state = State2.EX_C;
            id1 = null;
            value = null;
            return;
        }

        throw new IllegalArgumentException("state is EX_V, token expected is ComparisonOperator, but token is " + token.type() + ": " + token);
    }

    private void handleStateP_C(Token token) {
        if (token.type() == Token.Type.XID3) {
            id1 = token;
            state = State2.ID1;
            return;
        }

        if (token.type() == Token.Type.EXID) {
            id1 = token;
            state = State2.EX_ID;
            return;
        }

        if (token.isLogicalOperator()) {
            stack.push(new Token2(Token2.Type.LOGICAL_OPERATOR, token.toString()));
            state = State2.L;
            return;
        }

        throw new IllegalArgumentException("state is P_C, token expected is ID or LogicalOperator, but token is " + token.type() + ": " + token);
    }

    private void handleStateEX_ID(Token token) {
        if (token.isValue()) {
            value = token;
            state = State2.EX_V;
            return;
        }

        throw new IllegalArgumentException("state is EX_ID, token expected is EX_V, but token is " + token.type() + ": " + token);
    }

    private void handleStateEX_C(Token token) {
        if (token.type() == Token.Type.XID3) {
            id1 = token;
            state = State2.ID1;
            return;
        }

        if (token.type() == Token.Type.EXID) {
            id1 = token;
            state = State2.EX_ID;
            return;
        }

        if (token.isLogicalOperator()) {
            stack.push(new Token2(Token2.Type.LOGICAL_OPERATOR, token.toString()));
            state = State2.L;
            return;
        }

        throw new IllegalArgumentException("state is EX_C, token expected is ID or LogicalOperator, but token is " + token.type() + ": " + token);
    }

    private void handleStateEVENT_C(Token token) {
        if (token.type() == Token.Type.XID3) {
            id1 = token;
            state = State2.ID1;
            return;
        }

        if (token.type() == Token.Type.EXID) {
            id1 = token;
            state = State2.EX_ID;
            return;
        }

        if (token.isLogicalOperator()) {
            stack.push(new Token2(Token2.Type.LOGICAL_OPERATOR, token.toString()));
            state = State2.L;
            return;
        }

        throw new IllegalArgumentException("state is EX_C, token expected is ID or LogicalOperator, but token is " + token.type() + ": " + token);
    }

    private void handleStateEVENT_V(Token token) {
        if (token.type() == Token.Type.OP_EQUAL) {
            stack.push(new Token2(new EventCondition(getEventId(id1), value.arguments())));
            state = State2.EVENT_C;
            id1 = null;
            value = null;
            return;
        }

        throw new IllegalArgumentException("state is EVENT_V, token expected is '==', but token is " + token.type() + ": " + token);
    }

    private void handleStateL(Token token) {
        if (token.isLogicalOperator()) {
            stack.push(new Token2(Token2.Type.LOGICAL_OPERATOR, token.toString()));
            state = State2.L;
            return;
        }

        if (token.type() == Token.Type.XID3) {
            id1 = token;
            state = State2.ID1;
            return;
        }

        if (token.type() == Token.Type.EXID) {
            id1 = token;
            state = State2.EX_ID;
            return;
        }

        throw new IllegalArgumentException("state is L, token expected is LogicalOperator or ID, but token is " + token.type() + ": " + token);
    }

    private static EventID getEventId(Token token) {
        String value = token.toString();

        if (token.type() != Token.Type.XID3) {
            throw new IllegalArgumentException("表达式错误，token不是合法的ID: " + value);
        }

        EventID eid = new EventID(value);
        if (eid.invalid()) {
            throw new IllegalArgumentException("表达式错误，EID不合法: " + value);
        }

        return eid;
    }

    private static PropertyID getPropertyId(Token token) {
        String value = token.toString();

        if (token.type() != Token.Type.XID3) {
            throw new IllegalArgumentException("表达式错误，token不是合法的ID: " + value);
        }

        PropertyID pid = new PropertyID(value);
        if (pid.invalid()) {
            throw new IllegalArgumentException("表达式错误，PID不合法: " + value);
        }

        return pid;
    }
}
