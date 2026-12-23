package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.definition.PropertyDefinition;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbool;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PropertyDefinitionCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/definition/properties/array");
        decode("/definition/properties/miot");
        decode("/definition/properties/xiot");
        decode("/definition/properties/homekit");
        decode("/definition/properties/argument");
        decode("/definition/properties/bool");
    }

    @Test
    public void testBitmap() throws URISyntaxException, IOException {
        decode("/definition/properties/bitmap8");
        decode("/definition/properties/bitmap16");
        decode("/definition/properties/bitmap32");
    }

    @Test
    public void testBoolValueList() throws URISyntaxException, IOException {
        File file = new File(resourcePath("/definition/properties/bool/urn_xiot-spec_property_fault-list_00000001.json"));
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        PropertyDefinition<Boolean> definition = PropertyDefinitionCodec.decode(object);
        assertEquals(DataFormat.BOOL, definition.format());
        assertTrue(definition.validate(new Vbool(true)));
        assertTrue(definition.validate(new Vbool(false)));
        assertEquals(object, PropertyDefinitionCodec.encode(definition));
    }

    private String resourcePath(String resource) {
        String homePath = System.getProperty("user.dir");
        return homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
    }

    private void decode(String resource) throws URISyntaxException, IOException {
        File file = new File(resourcePath(resource));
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