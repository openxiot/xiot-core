package cn.geekcity.xiot.spec.rule.parser.rdl.operation;

import cn.geekcity.xiot.spec.operation.AbstractOperation;
import cn.geekcity.xiot.spec.rule.FileUtil;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class OperationParserTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        System.out.println("--- OperationParserTest ---");

        testParser("12345.1.2 => true;", true);
        testParser("SLEEP => 60;", true);
        testParser("12345.2.1 => #1 = 100, 200, 300,    #2 = \"aaa\", \"bbb\", \"ccc\";", false);

        test("/rule/operation");
    }

    private void test(String resource) throws URISyntaxException, IOException {
        System.out.println("folder: " + resource);

        File file = FileUtil.getFile(resource);
        if (file.isFile()) {
            throw new IllegalArgumentException("invalid folder: " + resource);
        }

        File[] list = file.listFiles();
        if (list != null) {
            for (File f : list) {
                test(f);
            }
        }
    }

    private void test(File file) throws IOException {
        System.out.println("check: " + file.getName());

        if (file.isDirectory()) {
            return;
        }

        testParser(new String(Files.readAllBytes(file.toPath())).trim(), true);
    }

    private void testParser(String expression, boolean verify) {
        OperationParser parser = new OperationParser();
        List<AbstractOperation> operations = parser.parse(expression);
        String newExpression = OperationParser.toString(operations, verify, false);

        System.out.println("old: \n" + expression);
        System.out.println("new: \n" + newExpression);

        if (verify) {
            assertEquals(expression, newExpression);
        }
    }
}