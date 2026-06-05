package cn.geekcity.xiot.spec.rule.parser.rdl;

import cn.geekcity.xiot.spec.rule.RuleContent;
import cn.geekcity.xiot.spec.rule.parser.rdl.condition.ConditionParser;
import cn.geekcity.xiot.spec.rule.parser.rdl.operation.OperationParser;
import cn.geekcity.xiot.spec.rule.parser.rdl.token.Tokenizer;
import cn.geekcity.xiot.spec.rule.parser.rdl.token.Token;

import java.util.LinkedList;
import java.util.Queue;


public final class RuleContentRdlParser {

//    private RuleContentParserRDLImpl() {
//    }

    public RuleContent parse(String txt) {
        return txt.startsWith("IF") ? parseAutomationRule(txt) : parseManualRule(txt);
    }

    private RuleContent parseManualRule(String txt) {
        return new RuleContent(null, new OperationParser().parse(txt));
    }

    /**
     * 将tokens拆分为: triggers & conditions & operations
     * @param txt 自动化文本
     * @return Automation 自动化
     */
    private RuleContent parseAutomationRule(String txt) {
        Tokenizer tokenizer = new Tokenizer();
        Queue<Token> tokens = tokenizer.parse(txt);

        Queue<Token> triggerTokens = new LinkedList<>();
        Queue<Token> conditionTokens = new LinkedList<>();
        Queue<Token> operationTokens = new LinkedList<>();

        while (tokens.size() > 0) {
            Token token = tokens.poll();
            boolean trigger = true;
            if (token.type() == Token.Type.KEY_IF) {
                while (tokens.size() > 0) {
                    Token t = tokens.poll();
                    if (t.type() == Token.Type.KEY_THEN) {
                        break;
                    }

                    if( t.type() == Token.Type.KEY_AND) {
                        trigger = false;
                    }

                    if (trigger) {
                        triggerTokens.offer(t);
                    } else {
                        conditionTokens.offer(t);
                    }
                }

                while (tokens.size() > 0) {
                    Token t = tokens.poll();
                    if (t.type() == Token.Type.KEY_ENDIF) {
                        break;
                    }

                    operationTokens.offer(t);
                }
            }
        }

        return parse(triggerTokens, conditionTokens, operationTokens);
    }

    private RuleContent parse(Queue<Token> triggerTokens, Queue<Token> conditionTokens, Queue<Token> operationTokens) {
        ConditionParser triggerParser = new ConditionParser();
        ConditionParser conditionParser = new ConditionParser();
        OperationParser operationParser = new OperationParser();
        return new RuleContent(triggerParser.parse(triggerTokens), conditionParser.parse(conditionTokens), operationParser.parse(operationTokens));
    }
}