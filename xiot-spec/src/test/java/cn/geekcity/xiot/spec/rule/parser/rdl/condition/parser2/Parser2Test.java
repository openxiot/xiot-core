package cn.geekcity.xiot.spec.rule.parser.rdl.condition.parser2;

import cn.geekcity.xiot.spec.rule.FileUtil;
import cn.geekcity.xiot.spec.rule.parser.rdl.condition.parser1.Parser1;
import cn.geekcity.xiot.spec.rule.parser.rdl.token.Token;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Stack;

public class Parser2Test {

    @Test
    public void test() throws IOException {
        System.out.println("--- Parser2Test ---");

        testExpression("ccc.3.1 == \"fox\"");
        testExpression("(ccc.3.1 == \"fox\" || @temperature <= 26)");
        testExpression("(aaa.1.1 <= 32 || (bbb.1.1 == true && ccc.2.1 > 19))");
        testExpression("((aaa.1.1 <= 32 && @humidity < 80) || (bbb.1.1 == true && ccc.2.1 > 19))");
        testExpression("@between == \"00:00 - 23:59\"");

        test("/rule/condition/complex");
        test("/rule/condition/property");
        test("/rule/condition/event");
        test("/rule/condition/external");
        test("/rule/condition/external/between");
        test("/rule/condition/external/day");
    }

    private void test(String resource) throws IOException {
        System.out.println("folder: " + resource);

        File file = FileUtil.getFile(resource);
        if (file.isDirectory()) {
            File[] list = file.listFiles();
            if (list != null) {
                for (File f : list) {
                    test(f);
                }
            }
        }
    }

    private void test(File file) throws IOException {
        System.out.println("check: " + file.getName());

        if (file.isDirectory()) {
            return;
        }

        testExpression(new String(Files.readAllBytes(file.toPath())).trim());
    }

    private void testExpression(String expression) {
        testParser1(expression);
        testParser2(expression);
    }

    private void testParser1(String expression) {
        System.out.println("--- Parser1: " + expression);
        Stack<Token> tokens = Parser1.parse(expression);
        while (tokens.size() > 0) {
            Token token = tokens.pop();
            System.out.println(token);
        }
        System.out.println("---------------");
    }

    private void testParser2(String expression) {
        System.out.println("--- Parser2 ---");
        Parser2 parser2 = new Parser2();
        Stack<Token2> stack = parser2.parse(Parser1.parse(expression));

        while (stack.size() > 0) {
            Token2 token = stack.pop();

            switch (token.type()) {
                case PROPERTY_CONDITION:
                    System.out.println(token.condition().toString());
                    break;

                case COMPARISON_OPERATOR:
                case LOGICAL_OPERATOR:
                    System.out.println(token.operator());
                    break;
            }
        }

        System.out.println("---------------");
    }
}
