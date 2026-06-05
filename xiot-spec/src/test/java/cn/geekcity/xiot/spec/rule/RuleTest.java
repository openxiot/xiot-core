package cn.geekcity.xiot.spec.rule;

import cn.geekcity.xiot.spec.rule.parser.rdl.RuleContentRdlParser;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;


public class RuleTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        System.out.println("--- RuleTest ---");
        test("/rule/rule-automation");
        test("/rule/rule-interaction");
        test("/rule/rule-timer");
    }

    private void test(String resource) throws IOException {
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

        testParser(new String(Files.readAllBytes(file.toPath())).trim());
    }

    private void testParser(String text) {
        RuleContentRdlParser parser = new RuleContentRdlParser();
        RuleContent content = parser.parse(text);
        String newText = content.toString();

        System.out.println("oldText: \n" + text);
        System.out.println("newText: \n" + newText);

        assertEquals(text, newText);
    }
}