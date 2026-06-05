package cn.geekcity.xiot.spec.time.cron.day;

import cn.geekcity.xiot.spec.rule.FileUtil;
import cn.geekcity.xiot.spec.time.day.custom.CustomDay;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;


public class CustomDayTest {

    @Test
    public void test() throws IOException {
        System.out.println("--- DayTest ---");
        test("/time/cron/day");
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

        testParser(new String(Files.readAllBytes(file.toPath())).trim());
    }

    private void testParser(String text) {
        CustomDay cron = CustomDay.of(text);
        String newText = cron.toString();

        System.out.println("oldText: \n" + text);
        System.out.println("newText: \n" + newText);

        assertEquals(text, newText);
    }
}