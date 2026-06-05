package cn.geekcity.xiot.spec.rule.parser.rdl.condition;

import cn.geekcity.xiot.spec.rule.parser.rdl.condition.parser0.Parser0;
import cn.geekcity.xiot.spec.rule.parser.rdl.condition.parser1.Parser1;
import cn.geekcity.xiot.spec.rule.parser.rdl.condition.parser2.Parser2;
import cn.geekcity.xiot.spec.rule.parser.rdl.condition.parser2.Token2;
import cn.geekcity.xiot.spec.rule.condition.AbstractCondition;
import cn.geekcity.xiot.spec.rule.condition.ComplexCondition;
import cn.geekcity.xiot.spec.rule.condition.operator.LogicalOperator;
import cn.geekcity.xiot.spec.rule.parser.rdl.token.Token;

import java.util.Queue;
import java.util.Stack;

public final class ConditionParser {

    private Stack<AbstractCondition> stack;

    public AbstractCondition parse(String expression) {
        return parse(new Parser2().parse(Parser1.parse(expression)));
    }

    public AbstractCondition parse(Queue<Token> tokens) {
        return parse(new Parser2().parse(Parser1.parse(new Parser0().parse(tokens))));
    }

    /**
     * 将二阶逆波兰表达式合并成一个条件
     *
     * @param tokens xx
     * @return condition 条件
     */
    public AbstractCondition parse(Stack<Token2> tokens) {
        stack = new Stack<>();

        while (!tokens.isEmpty()) {
            Token2 token = tokens.pop();

            switch (token.type()) {
                case PROPERTY_CONDITION:
                case EVENT_CONDITION:
                case EXTERNAL_CONDITION:
                    stack.push(token.condition());
                    break;

                case LOGICAL_OPERATOR:
                    handleLogicalOperator(LogicalOperator.fromString(token.operator()));
                    break;

                default:
                    throw new IllegalArgumentException("invalid token2: " + token.type());
            }
        }

        if (stack.size() == 0) {
            return null;
        }
        if (stack.size() != 1) {
            throw new IllegalArgumentException("解析失败，堆栈中剩余条件: " + stack.size());
        }

        return stack.pop();
    }

    private void handleLogicalOperator(LogicalOperator operator) {
        ComplexCondition condition = new ComplexCondition(operator);

        if (stack.size() < 2) {
            throw new IllegalArgumentException("逻辑运算符的操作数少于2个: " + operator.toString());
        }

        condition.conditions().add(stack.pop());
        condition.conditions().add(stack.pop());

        stack.push(condition);
    }
}
