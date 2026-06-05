package cn.geekcity.zcl.spec.definition;

import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class AttributeDefinitionCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/zigbee/zcl");
    }

    private void decode(String resource) throws URISyntaxException, IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources" + resource;
        File file = new File(homePath);
        if (file.isFile()) {
            throw new IllegalArgumentException("invalid folder: " + resource);
        }

        File[] list = file.listFiles();
        if (list != null) {
            List<File> files = new ArrayList<>(Arrays.asList(list));
            Collections.sort(files);
            for (File f : files) {
                decodeFolder(f);
            }
        }
    }

    private void decodeFolder(File file) throws IOException {
        if (file.isDirectory()) {
            File[] list = file.listFiles();
            if (list != null) {
                List<File> files = new ArrayList<>(Arrays.asList(list));
                Collections.sort(files);
                for (File f : files) {
                    decodeCluster(file, f);
                }
            }
        }
    }

    private void decodeCluster(File cluster, File file) throws IOException {
        if (file.isDirectory()) {
            decodeAttributes(cluster, file);
        }
    }

    private void decodeAttributes(File cluster, File file) throws IOException {
        if (! file.getName().equals("attribute")) {
            return;
        }

        File[] list = file.listFiles();
        if (list != null) {
            List<File> files = new ArrayList<>(Arrays.asList(list));
            Collections.sort(files);
            for (File f : files) {
                decodeAttribute(cluster, f);
            }
        }
    }

    private void decodeAttribute(File cluster, File attribute) throws IOException {
        if (attribute.isDirectory()) {
            return;
        }

        System.out.println("check: " + cluster.getName() + "/attribute/" + attribute.getName());
        JsonObject object = new JsonObject(new String(Files.readAllBytes(attribute.toPath())));
        AttributeDefinition definition = AttributeDefinitionCodec.decode(object);
        JsonObject newObject = AttributeDefinitionCodec.encode(definition);
        assertEquals(object, newObject);
    }
}
