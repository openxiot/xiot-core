package cn.geekcity.xiot.spec.rule.parser.rdl.condition.parser0;

import cn.geekcity.xiot.spec.rule.parser.rdl.token.Token;
import cn.geekcity.xiot.spec.rule.parser.rdl.token.Tokenizer;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;

import java.util.LinkedList;
import java.util.Queue;

public class Parser0 {

    private State0 state;
    private int iid = 0;

    public Queue<Token> parse(String expression) {
        return parse(new Tokenizer().parse(expression));
    }

    /**
     * 将表达式中的事件值合并成: ArgumentValues
     * @param tokens 未事件值合并的表达式
     * @return tokens 事件值合并的表达式
     */
    public Queue<Token> parse(Queue<Token> tokens) {
        Queue<Token> queue = new LinkedList<>();

        Queue<Token> arguments = new LinkedList<>();

        while (!tokens.isEmpty()) {
            Token token = tokens.poll();

            // {
            if (token.type() != Token.Type.LEFT_BRACE) {
                queue.offer(token);
                continue;
            }

            arguments.clear();

            while (!tokens.isEmpty()) {
                Token t = tokens.poll();

                if (t.type() == Token.Type.RIGHT_BRACE) {
                    break;
                }

                arguments.offer(t);
            }

            queue.offer(createTokenArguments(arguments));
        }

        return queue;
    }

    private Token createTokenArguments(Queue<Token> tokens) {
        Token argumentValue = new Token(Token.Type.EVENT_VALUE, 0, 0);

        state = State0.INIT;

//        System.out.println("createTokenArguments: " + tokens.size());

        while (!tokens.isEmpty()) {
            parse(argumentValue, tokens.poll());
        }

        return argumentValue;
    }

    private void parse(Token argumentValue, Token token) {
//        System.out.println("parse: " + token);

        switch (state) {
            case INIT:
                handleStateInit(argumentValue, token);
                break;

            case HASH:
                handleStateHASH(argumentValue, token);
                break;

            case INTEGER:
                handleStateInteger(argumentValue, token);
                break;

            case ASSIGN:
                handleStateASSIGN(argumentValue, token);
                break;

            case COMMA:
                handleStateCOMMA(argumentValue, token);
                break;

            case VALUE:
                handleStateValue(argumentValue, token);
                break;

            default:
                throw new IllegalArgumentException("state undefined: " + state);
        }
    }

    private void handleStateInit(Token argumentValue, Token token) {
        if (token.type() == Token.Type.HASH) {
            state = State0.HASH;
            return;
        }

        throw new IllegalArgumentException("state is INIT, token expected is #, but token is " + token.type() + ": " + token);
    }

    private void handleStateHASH(Token argumentValue, Token token) {
        iid = token.getInteger();
        argumentValue.arguments().put(iid, new ArgumentOperation(iid));
        state = State0.INTEGER;
    }

    private void handleStateInteger(Token argumentValue, Token token) {
        if (token.type() == Token.Type.ASSIGNMENT) {
            state = State0.ASSIGN;
            return;
        }

        throw new IllegalArgumentException("state is Integer, token expected is '=', but token is " + token.type() + ": " + token);
    }

    private void handleStateASSIGN(Token argumentValue, Token token) {
        if (token.isValue()) {
            argumentValue.arguments().get(iid).values().add(token.getValue());
            state = State0.VALUE;
            return;
        }

        throw new IllegalArgumentException("state is NUMBER, token expected is ';', but token is " + token.type() + ": " + token);
    }

    private void handleStateCOMMA(Token argumentValue, Token token) {
        if (token.type() == Token.Type.HASH) {
            state = State0.HASH;
            return;
        }

        if (token.isValue()) {
            argumentValue.arguments().get(iid).values().add(token.getValue());
            state = State0.VALUE;
            return;
        }

        throw new IllegalArgumentException("state is ',', token expected is # or value, but token is " + token.type() + ": " + token);
    }

    private void handleStateValue(Token argumentValue, Token token) {
        if (token.type() == Token.Type.COMMA) {
            state = State0.COMMA;
            return;
        }

        throw new IllegalArgumentException("state is ARGUMENT_VALUE, token expected is ',', but token is " + token.type() + ": " + token);
    }
}
