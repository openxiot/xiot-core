package cn.geekcity.xiot.spec.rule.parser.rdl.condition.parser1;

import cn.geekcity.xiot.spec.rule.FileUtil;
import cn.geekcity.xiot.spec.rule.parser.rdl.token.Token;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Stack;

public class Parser1Test {

    @Test
    public void test() throws IOException {
        System.out.println("--- Parser1Test ---");

        testParser1("(aaa.1.2 == \"a b c\")");
        testParser1("(aaa.1.2 <= 32 || (bbb.2.3 == true && ccc.3.4 > 19))");
        testParser1("(@between == \"00:00 - 23:59\")");
        testParser1("(ccc.3.1 == \"fox\" || @temperature <= 26)");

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
        if (file.isFile()) {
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

        testParser1(new String(Files.readAllBytes(file.toPath())).trim());
    }

    private void testParser1(String expression) {
        System.out.println("--- Parser1: " + expression);

        Stack<Token> stack = Parser1.parse(expression);

        while (stack.size() > 0) {
            Token token = stack.pop();
            System.out.println(token);
        }

        System.out.println("---------------");
    }
}