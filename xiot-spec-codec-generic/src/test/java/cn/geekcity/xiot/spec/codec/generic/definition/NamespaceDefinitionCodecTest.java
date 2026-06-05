package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.definition.NamespaceDefinition;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class NamespaceDefinitionCodecTest {


    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/definition/namespaces");
    }

    private void decode(String resource) throws URISyntaxException, IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File file = new File(homePath);
        if (file.isFile()) {
            throw new IllegalArgumentException("invalid folder: " + resource);
        }

        File[] list = file.listFiles();
        if (list != null) {
            for (File f : list) {
                decode(f);
            }
        }
    }

    private void decode(File file) throws IOException {
        System.out.println("check: " + file.getName());

        if (file.isDirectory()) {
            throw new IllegalArgumentException("invalid file: " + file.getName());
        }

        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));
        NamespaceDefinition definition = NamespaceDefinitionCodec.decode(object);
        JSONObject newObject = NamespaceDefinitionCodec.encode(definition);

        assertEquals(object.toString(), newObject.toString());
    }
}