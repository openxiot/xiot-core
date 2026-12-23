package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.definition.PropertyDefinition;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class PropertyDefinitionCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/definition/properties/array");
        decode("/definition/properties/miot");
        decode("/definition/properties/xiot");
        decode("/definition/properties/homekit");
        decode("/definition/properties/argument");
    }

    @Test
    public void testBitmap() throws URISyntaxException, IOException {
        decode("/definition/properties/bitmap8");
        decode("/definition/properties/bitmap16");
        decode("/definition/properties/bitmap32");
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

        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        PropertyDefinition<?> definition = PropertyDefinitionCodec.decode(object);
        JsonObject newObject = PropertyDefinitionCodec.encode(definition);
        assertEquals(object, newObject);
    }
}