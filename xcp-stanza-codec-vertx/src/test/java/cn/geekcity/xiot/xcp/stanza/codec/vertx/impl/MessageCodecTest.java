package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl;

import cn.geekcity.xiot.xcp.stanza.Stanza;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class MessageCodecTest {

    private StanzaCodec codec;

    private void testFile(File file) throws IOException {
        System.out.println("test: " + file.getPath());
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        Stanza message = codec.decode(object);
        JsonObject newObject = codec.encode(message);

        assertEquals(object, newObject);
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
        codec = StanzaCodec.getInstance();
        test("/stanza");
    }
}