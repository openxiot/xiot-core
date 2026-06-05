package cn.geekcity.xiot.spec.rule.parser.rdl.operation;

import cn.geekcity.xiot.spec.operation.*;
import cn.geekcity.xiot.spec.rule.parser.rdl.token.Token;
import cn.geekcity.xiot.spec.rule.parser.rdl.token.Tokenizer;
import cn.geekcity.xiot.spec.xid.XID3;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class OperationParser {

    private List<AbstractOperation> operations;
    private State state = State.INIT;
    private AbstractOperation operation = null;
    private XID3 xid = null;
    private int iid = 0;

    public List<AbstractOperation> parse(String expression) {
        return parse(new Tokenizer().parse(expression));
    }

    public List<AbstractOperation> parse(Queue<Token> tokens) {
        operations = new ArrayList<>();
        state = State.INIT;

        while (tokens.size() > 0) {
            parse(tokens.poll());
        }

        return operations;
    }

    private void parse(Token token) {
        switch (state) {
            case INIT:
                handleStateInit(token);
                break;

            case ID_XID3:
                handleStateID_XID3(token);
                break;

            case ID_SLEEP:
                handleStateID_SLEEP(token);
                break;

            case ID_REMIND:
                handleStateID_REMIND(token);
                break;

            case ID_SCENE:
                handleStateID_SCENE(token);
                break;

            case OP_SLEEP:
                handleStateOP_SLEEP(token);
                break;

            case OP_REMIND:
                handleStateOP_REMIND(token);
                break;

            case OP_XID:
                handleStateOP_XID(token);
                break;

            case PROPERTY_VALUE:
                handleStateProperty_Value(token);
                break;

            case ARGUMENT_VALUE:
                handleStateArgument_Value(token);
                break;

            case SLEEP_VALUE:
                handleStateSleep_Value(token);
                break;

            case REMIND_VALUE:
                handleStateRemind_Value(token);
                break;

            case SEMICOLON:
                handleStateSEMICOLON(token);
                break;

            case HASH:
                handleStateHASH(token);
                break;

            case INTEGER:
                handleStateInteger(token);
                break;

            case ASSIGN:
                handleStateASSIGN(token);
                break;

            case COMMA:
                handleStateCOMMA(token);
                break;

            default:
                throw new IllegalArgumentException("state undefined: " + state);
        }
    }

    private void handleStateInit(Token token) {
        if (token.type() == Token.Type.XID3) {
            parseXID(token);
            state = State.ID_XID3;
            return;
        }

        if (token.type() == Token.Type.KEY_SLEEP) {
            operation = new SleepOperation();
            state = State.ID_SLEEP;
            return;
        }

        if (token.type() == Token.Type.KEY_REMIND) {
            operation = new RemindOperation();
            state = State.ID_REMIND;
            return;
        }

        if (token.type() == Token.Type.EXID) {
            operation = new RuleOperation(token.getString());
            state = State.ID_SCENE;
            return;
        }

        throw new IllegalArgumentException("state is INIT, token expected is ID, but token is " + token.type() + ": " + token);
    }

    private void handleStateID_XID3(Token token) {
        if (token.type() == Token.Type.OPERATE) {
            state = State.OP_XID;
            return;
        }

        if (token.type() == Token.Type.SEMICOLON) {
            operation = new ActionOperation(xid.did(), xid.siid(), xid.iid());
            operations.add(operation);
            state = State.SEMICOLON;
            return;
        }

        throw new IllegalArgumentException("state is ID_XID, token expected is '=>' or ';', but token is " + token.type() + ": " + token);
    }

    private void handleStateID_SLEEP(Token token) {
        if (token.type() == Token.Type.OPERATE) {
            state = State.OP_SLEEP;
            return;
        }

        throw new IllegalArgumentException("state is ID_SLEEP, token expected is '=>', but token is " + token.type() + ": " + token);
    }

    private void handleStateID_REMIND(Token token) {
        if (token.type() == Token.Type.OPERATE) {
            state = State.OP_REMIND;
            return;
        }

        throw new IllegalArgumentException("state is ID_REMIND, token expected is '=>', but token is " + token.type() + ": " + token);
    }

    private void handleStateID_SCENE(Token token) {
        if (token.type() == Token.Type.SEMICOLON) {
            operations.add(operation);
            state = State.SEMICOLON;
            return;
        }

        throw new IllegalArgumentException("state is ID_SCENE, token expected is ';', but token is " + token.type() + ": " + token);
    }

    private void handleStateOP_SLEEP(Token token) {
        if (token.isValue()) {
            if (operation instanceof SleepOperation) {
                SleepOperation o = (SleepOperation) operation;
                o.seconds(token.getInteger());

                state = State.SLEEP_VALUE;
            }

            return;
        }

        throw new IllegalArgumentException("state is OP_DELAY, token expected is Number, but token is " + token.type() + ": " + token);
    }

    private void handleStateOP_REMIND(Token token) {
        if (token.isValue()) {
            if (operation instanceof RemindOperation) {
                RemindOperation o = (RemindOperation) operation;
                o.text(token.getString());

                state = State.REMIND_VALUE;
            }

            return;
        }

        throw new IllegalArgumentException("state is OP_DELAY, token expected is Number, but token is " + token.type() + ": " + token);
    }

    private void handleStateOP_XID(Token token) {
        if (token.isValue()) {
            operation = new PropertyOperation(xid.did(), xid.siid(), xid.iid()).value(token.getValue());
            state = State.PROPERTY_VALUE;
            return;
        }

        if (token.type() == Token.Type.HASH) {
            operation = new ActionOperation(xid.did(), xid.siid(), xid.iid());
            state = State.HASH;
            return;
        }

        throw new IllegalArgumentException("state is OP_XID, token expected is value or #, but token is " + token.type() + ": " + token);
    }

    private void handleStateProperty_Value(Token token) {
        if (token.type() == Token.Type.SEMICOLON) {
            operations.add(operation);
            state = State.SEMICOLON;
            return;
        }

        throw new IllegalArgumentException("state is DELAY_VALUE, token expected is ';', but token is " + token.type() + ": " + token);
    }

    private void handleStateArgument_Value(Token token) {
        if (token.type() == Token.Type.SEMICOLON) {
            operations.add(operation);
            state = State.SEMICOLON;
            return;
        }

        if (token.type() == Token.Type.COMMA) {
            state = State.COMMA;
            return;
        }

        throw new IllegalArgumentException("state is ARGUMENT_VALUE, token expected is ';' or ',', but token is " + token.type() + ": " + token);
    }

    private void handleStateSleep_Value(Token token) {
        if (token.type() == Token.Type.SEMICOLON) {
            operations.add(operation);
            state = State.INIT;
            return;
        }

        throw new IllegalArgumentException("state is SLEEP_VALUE, token expected is ';', but token is " + token.type() + ": " + token);
    }

    private void handleStateRemind_Value(Token token) {
        if (token.type() == Token.Type.SEMICOLON) {
            operations.add(operation);
            state = State.INIT;
            return;
        }

        throw new IllegalArgumentException("state is REMIND_VALUE, token expected is ';', but token is " + token.type() + ": " + token);
    }

    private void handleStateSEMICOLON(Token token) {
        handleStateInit(token);
    }

    private void handleStateHASH(Token token) {
        if (operation instanceof ActionOperation) {
            ActionOperation o = (ActionOperation) operation;
            iid = token.getInteger();
            o.in().put(iid, new ArgumentOperation(iid));
            state = State.INTEGER;
            return;
        }

        throw new IllegalArgumentException("state is #, token expected is Integer, but token is " + token.type() + ": " + token);
    }

    private void handleStateInteger(Token token) {
        if (token.type() == Token.Type.ASSIGNMENT) {
            state = State.ASSIGN;
            return;
        }

        throw new IllegalArgumentException("state is NUMBER, token expected is ';', but token is " + token.type() + ": " + token);
    }

    private void handleStateASSIGN(Token token) {
        if (token.isValue()) {
            if (operation instanceof ActionOperation) {
                ActionOperation o = (ActionOperation) operation;
                o.in().get(iid).values().add(token.getValue());
                state = State.ARGUMENT_VALUE;
            } else {
                throw new IllegalStateException("state is '=', but operation not ActionOperation");
            }

            return;
        }

        throw new IllegalArgumentException("state is NUMBER, token expected is ';', but token is " + token.type() + ": " + token);
    }

    private void handleStateCOMMA(Token token) {
        if (token.type() == Token.Type.HASH) {
            state = State.HASH;
            return;
        }

        if (token.isValue()) {
            if (operation instanceof ActionOperation) {
                ActionOperation o = (ActionOperation) operation;
                o.in().get(iid).values().add(token.getValue());
                state = State.ARGUMENT_VALUE;
            } else {
                throw new IllegalStateException("state is ',', but operation not ActionOperation");
            }

            return;
        }

        throw new IllegalArgumentException("state is ',', token expected is #, but token is " + token.type() + ": " + token);
    }

    private void parseXID(Token token) {
        String value = token.toString();

        if (token.type() != Token.Type.XID3) {
            throw new IllegalArgumentException("表达式错误，token不是合法的ID: " + value);
        }

        xid = new XID3(value);
        if (xid.invalid()) {
            throw new IllegalArgumentException("表达式错误，XID不合法: " + value);
        }
    }

    public static String toString(List<AbstractOperation> operations) {
        return toString(operations, true, true);
    }

    public static String toString(List<AbstractOperation> operations, boolean pretty, boolean tab) {
        StringBuilder b = new StringBuilder();

        int i = 1;
        int size = operations.size();

        for (AbstractOperation operation : operations) {
            b.append(operation.toString(pretty, tab));

            if (i < size) {
                if (pretty) {
                    b.append("\n");
                } else {
                    b.append(" ");
                }
            }

            i++;
        }

        return b.toString();
    }
}
