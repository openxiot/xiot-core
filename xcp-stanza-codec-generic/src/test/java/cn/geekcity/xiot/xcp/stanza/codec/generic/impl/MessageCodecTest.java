package cn.geekcity.xiot.xcp.stanza.codec.generic.impl;

import cn.geekcity.xiot.xcp.stanza.Stanza;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.fail;

public class MessageCodecTest {

    private StanzaCodec codec;

    private void testFile(File file) throws IOException {
        System.out.println("check: " + file.getPath());
        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));
        Stanza message = codec.decode(object);
        JSONObject newObject = codec.encode(message);

        if (! object.similar(newObject)) {
            String s1 = object.toString(4);
            String s2 = newObject.toString(4);

            if (! s1.equals(s2)) {
                System.out.println("    check failed: " + file.getName());
                System.out.println("    old => " + s1);
                System.out.println("    new => " + s2);
                fail();
            }
        }
    }

    private void testDirectory(File dir) throws IOException {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    testDirectory(file);
                } else {
                    testFile(file);
                }
            }
        }
    }

    private void test(String folder) throws IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources" + folder;
        File root = new File(homePath);

        if (root.isDirectory()) {
            testDirectory(root);
        } else {
            throw new RuntimeException(folder);
        }
    }

    @Test
    public void test() throws IOException {
        codec = new StanzaCodec();
        StanzaCodecInitializer.init(codec);

        test("/stanza");
    }
}