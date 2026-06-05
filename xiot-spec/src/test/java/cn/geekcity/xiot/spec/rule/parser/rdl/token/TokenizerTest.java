package cn.geekcity.xiot.spec.rule.parser.rdl.token;

import cn.geekcity.xiot.spec.rule.FileUtil;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

public class TokenizerTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        testTokenizer("(ccc.3.1 == \"fox\" || @temperature <= 26)");

        test("/rule/condition/external");
        test("/rule/condition/external/between");
        test("/rule/condition/external/day");
        test("/rule/condition/property");
        test("/rule/condition/complex");
        test("/rule/operation");
        test("/rule/rule-automation");
    }

    private void test(String resource) throws URISyntaxException, IOException {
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

        testTokenizer(new String(Files.readAllBytes(file.toPath())).trim());
    }

    private void testTokenizer(String expression) {
        Tokenizer tokenizer = new Tokenizer();

        System.out.println("=== Tokenizer ===: " + expression);

        int index = 1;

        for (Token token : tokenizer.parse(expression)) {
            System.out.println(index++ + " " + token + "\t => "  + token.type().toString());
        }

        System.out.println("---------------");
    }
}