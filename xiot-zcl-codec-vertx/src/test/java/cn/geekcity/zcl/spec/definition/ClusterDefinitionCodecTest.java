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

public class ClusterDefinitionCodecTest {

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
                    decodeCluster(f);
                }
            }
        }
    }

    private void decodeCluster(File file) throws IOException {
        if (file.isDirectory()) {
            return;
        }

        System.out.println("check: " + file.getName());

        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        ClusterDefinition definition = ClusterDefinitionCodec.decode(object);
        JsonObject newObject = ClusterDefinitionCodec.encode(definition);
        assertEquals(object, newObject);
    }
}
