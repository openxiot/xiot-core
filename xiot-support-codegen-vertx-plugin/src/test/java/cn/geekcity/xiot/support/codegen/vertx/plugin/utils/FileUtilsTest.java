package cn.geekcity.xiot.support.codegen.vertx.plugin.utils;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FileUtilsTest {
    @Test
    void testResolvePath() {
        String path = "src/main";
        System.out.println(File.separator);
        System.out.println(path.replaceAll("/", "\\" + File.separator));
    }

    @Test void test() {
        writer("/home/ouyang",  "a/b/c/1.json");
    }

    private void writer(String folder, String path) {
        String[] names = path.split("/");
        for (int i = 0; i < names.length; i++) {
            if (i < names.length - 1) {
                String name = String.join(File.separator, Arrays.copyOfRange(names, 0, i + 1));
                System.out.println("name: [" + name + "]");
                String p = folder + "/" + name;
                System.out.println("mkdir: " + p);
            }
        }
    }
}
