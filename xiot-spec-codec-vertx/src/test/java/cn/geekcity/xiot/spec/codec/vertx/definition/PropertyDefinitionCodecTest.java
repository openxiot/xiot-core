package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.definition.PropertyDefinition;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmask8;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmask16;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbool;
import cn.geekcity.xiot.spec.definition.property.data.value.Vscale16;
import cn.geekcity.xiot.spec.definition.property.data.value.Vscale32;
import cn.geekcity.xiot.spec.definition.property.data.value.Vuint16;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class PropertyDefinitionCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/definition/properties/array");
        decode("/definition/properties/miot");
        decode("/definition/properties/xiot");
        decode("/definition/properties/homekit");
        decode("/definition/properties/argument");
        decode("/definition/properties/bool");
        decode("/definition/properties/scale");
    }

    @Test
    public void testBitmap() throws URISyntaxException, IOException {
        decode("/definition/properties/bitmap8");
        decode("/definition/properties/bitmap16");
        decode("/definition/properties/bitmap32");
    }

    @Test
    public void testBitmask() throws URISyntaxException, IOException {
        decode("/definition/properties/bitmask8");
        decode("/definition/properties/bitmask16");

        File file = new File(resourcePath("/definition/properties/bitmask8/urn_xiot-spec_property_fault-list_00000001.json"));
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        PropertyDefinition<Integer> definition = PropertyDefinitionCodec.decode(object);
        assertEquals(DataFormat.BITMASK8, definition.format());
        assertTrue(definition.validate(new Vbitmask8(0b101)));
        assertTrue(definition.validate(new Vbitmask8(0b111)));
        assertFalse(definition.validate(new Vbitmask8(0b1000)));
        assertEquals(object, PropertyDefinitionCodec.encode(definition));

        File file16 = new File(resourcePath("/definition/properties/bitmask16/urn_xiot-spec_property_status-flags_00000002.json"));
        JsonObject object16 = new JsonObject(new String(Files.readAllBytes(file16.toPath())));
        PropertyDefinition<Integer> definition16 = PropertyDefinitionCodec.decode(object16);
        assertEquals(DataFormat.BITMASK16, definition16.format());
        assertTrue(definition16.validate(new Vbitmask16(0b10000001)));
        assertTrue(definition16.validate(new Vbitmask16(0b110000001)));
        assertFalse(definition16.validate(new Vbitmask16(0b1000000000)));
        assertEquals(object16, PropertyDefinitionCodec.encode(definition16));
    }

    @Test
    public void testScale() throws URISyntaxException, IOException {
        File uint16File = new File(resourcePath("/definition/properties/scale/urn_xiot-spec_property_temprature_00000001.json"));
        JsonObject uint16Object = new JsonObject(new String(Files.readAllBytes(uint16File.toPath())));
        PropertyDefinition<Integer> uint16Definition = PropertyDefinitionCodec.decode(uint16Object);
        assertEquals(DataFormat.UINT16, uint16Definition.format());
        assertEquals(0.1, uint16Definition.scale().doubleValue(), 0.000001);
        assertEquals(20.0, new Vuint16(200).rawValue() * uint16Definition.scale().doubleValue(), 0.000001);
        assertEquals(uint16Object, PropertyDefinitionCodec.encode(uint16Definition));

        File scale16File = new File(resourcePath("/definition/properties/scale/urn_xiot-spec_property_temprature_00000002.json"));
        JsonObject scale16Object = new JsonObject(new String(Files.readAllBytes(scale16File.toPath())));
        PropertyDefinition<Integer> scale16Definition = PropertyDefinitionCodec.decode(scale16Object);
        assertEquals(DataFormat.SCALE16, scale16Definition.format());
        assertEquals(0.01, scale16Definition.scale().doubleValue(), 0.000001);
        assertEquals(20.0, new Vscale16(2000).rawValue() * scale16Definition.scale().doubleValue(), 0.000001);
        assertEquals(scale16Object, PropertyDefinitionCodec.encode(scale16Definition));

        File scale32File = new File(resourcePath("/definition/properties/scale/urn_xiot-spec_property_temprature_00000003.json"));
        JsonObject scale32Object = new JsonObject(new String(Files.readAllBytes(scale32File.toPath())));
        PropertyDefinition<Long> scale32Definition = PropertyDefinitionCodec.decode(scale32Object);
        assertEquals(DataFormat.SCALE32, scale32Definition.format());
        assertEquals(1000, scale32Definition.scale().doubleValue(), 0.000001);
        assertEquals(5000.0, ((Number) new Vscale32(5).rawValue()).doubleValue() * scale32Definition.scale().doubleValue(), 0.000001);
        assertEquals(scale32Object, PropertyDefinitionCodec.encode(scale32Definition));
    }

    @Test
    public void testScaleRequired() {
        for (String format : new String[]{"scale16", "scale32"}) {
            JsonObject object = new JsonObject()
                    .put("type", "urn:xiot-spec:property:temperature:00000004")
                    .put("description", "temperature")
                    .put("format", format)
                    .put("access", new JsonArray());

            try {
                PropertyDefinitionCodec.decode(object);
                fail("scale is required for format: " + format);
            } catch (IllegalArgumentException e) {
                assertTrue(e.getMessage().contains("scale"));
            }
        }
    }

    private String resourcePath(String resource) {
        String homePath = System.getProperty("user.dir");
        return homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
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