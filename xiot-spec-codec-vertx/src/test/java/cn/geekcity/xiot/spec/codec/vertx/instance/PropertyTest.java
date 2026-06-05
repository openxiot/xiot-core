package cn.geekcity.xiot.spec.codec.vertx.instance;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.instance.Property;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

public class PropertyTest {

    @Test
    public void testCodec() throws IOException {
        // test decode and encode
        String def = getFileContent("property/3.json");
        JsonObject defJson = new JsonObject(def);
        Property<Boolean> property = PropertyCodec.decode(defJson);

        Assert.assertTrue(property.trySetValue(1));
        Assert.assertTrue(property.trySetValue(0));
        Assert.assertTrue(property.trySetValue(true));
        Assert.assertTrue(property.trySetValue(false));
        Assert.assertFalse(property.trySetValue(""));
        Assert.assertTrue(property.trySetValue(3));
        Assert.assertFalse(property.trySetValue(3.1));

        property.defaultValue(true);
        defJson = PropertyCodec.encode(property);
        Assert.assertNotNull(defJson.getBoolean(Spec.DEFAULT_VALUE));
        Assert.assertTrue(defJson.getBoolean(Spec.DEFAULT_VALUE));

        // test decodeArray and encodeArray
        def = "[" + getFileContent("/property/value-length_1.json") + "," + getFileContent("property/value-length_2.json") + "]";
        System.out.println(def);
        List<Property<String>> properties = PropertyCodec.decode(new JsonArray(def));
        Assert.assertNotNull(properties);
        Assert.assertEquals(2, properties.size());
        Assert.assertFalse(properties.get(0).trySetValue("hello world"));
        Assert.assertTrue(properties.get(0).trySetValue("hello"));
        Assert.assertFalse(properties.get(1).trySetValue("hello world"));
        Assert.assertTrue(properties.get(1).trySetValue("hello"));
    }

    @Test
    public void testLength() throws IOException {
        // test length: [0,5]
        String def = getFileContent("property/value-length_1.json");
        JsonObject defJson = new JsonObject(def);
        Property<String> property = PropertyCodec.decode(defJson);
        Assert.assertTrue(property.trySetValue(""));
        Assert.assertTrue(property.trySetValue("hello"));
        Assert.assertFalse(property.trySetValue("hello9"));

        defJson = PropertyCodec.encode(property);
        Assert.assertEquals(2L, defJson.getJsonArray(Spec.VALUE_LENGTH).size());
        Assert.assertEquals(0L, (long) defJson.getJsonArray(Spec.VALUE_LENGTH).getLong(0));
        Assert.assertEquals(5L, (long) defJson.getJsonArray(Spec.VALUE_LENGTH).getLong(1));

        // test length: [5,5]
        def = getFileContent("property/value-length_2.json");
        defJson = new JsonObject(def);
        property = PropertyCodec.decode(defJson);
        Assert.assertFalse(property.trySetValue(""));
        Assert.assertTrue(property.trySetValue("hello"));
        Assert.assertFalse(property.trySetValue("hello9"));

        defJson = PropertyCodec.encode(property);
        Assert.assertEquals(2L, defJson.getJsonArray(Spec.VALUE_LENGTH).size());
        Assert.assertEquals(5L, (long) defJson.getJsonArray(Spec.VALUE_LENGTH).getLong(0));
        Assert.assertEquals(5L, (long) defJson.getJsonArray(Spec.VALUE_LENGTH).getLong(1));
    }

    /**
     * test value-list
     * [
     *     {
     *       "description": "xcp over websocket",
     *       "value": 1
     *     },
     *     {
     *       "description": "xcp over tcp",
     *       "value": 2
     *     },
     *     {
     *       "description": "xcp over http",
     *       "value": 3
     *     },
     *     {
     *       "description": "xcp over http and websocket",
     *       "value": 4
     *     },
     *     {
     *       "description": "unknown",
     *       "value": 0
     *     }
     *   ]
     */
    @Test
    public void testValueList() throws IOException {
        String def = getFileContent("property/value-list.json");
        JsonObject defJson = new JsonObject(def);
        Property<Integer> property = PropertyCodec.decode(defJson);

        Assert.assertTrue(property.trySetValue(1));
        Assert.assertFalse(property.trySetValue(8));

        defJson = PropertyCodec.encode(property);
        Assert.assertEquals(5L, defJson.getJsonArray(Spec.VALUE_LIST).size());
    }


    /**
     * test value-range: [0,5,1]
     */
    @Test
    public void testValueRange() throws IOException {
        String def = getFileContent("property/value-range.json");
        JsonObject defJson = new JsonObject(def);
        Property<Integer> property = PropertyCodec.decode(defJson);

        Assert.assertTrue(property.trySetValue(1));
        Assert.assertFalse(property.trySetValue(8));

        defJson = PropertyCodec.encode(property);
        JsonArray valueRangeJson = defJson.getJsonArray(Spec.VALUE_RANGE);
        Assert.assertEquals(3L, valueRangeJson.size());
        Assert.assertEquals(5L, (long) valueRangeJson.getLong(1));
    }

    @Test
    public void testCombination() throws IOException {
        String def = getFileContent("property/4.json");
        JsonObject defJson = new JsonObject(def);
        Property<Integer> property = PropertyCodec.decode(defJson);

        Assert.assertEquals(13L, property.members().size());
        defJson = PropertyCodec.encode(property);

        Assert.assertNotNull(defJson.getJsonArray(Spec.MEMBERS));
        Assert.assertEquals(13L, defJson.getJsonArray(Spec.MEMBERS).size());
    }

    @Test
    public void testArray() throws IOException {
        String def = getFileContent("property/array.json");
        JsonObject object = new JsonObject(def);
        Property<List<Object>> property = PropertyCodec.decode(object);
        JsonObject newObject = PropertyCodec.encode(property);
        Assert.assertEquals(object, newObject);
    }


    @Test
    public void testException() throws IOException {
        // test value-range and value-list are both existed
        Exception exception = Assert.assertThrows(IllegalArgumentException.class, () -> PropertyCodec.decode(new JsonObject(getFileContent("property/1.json"))));
        Assert.assertEquals("value-list & value-range both exist!", exception.getMessage());
    }

    private String getFileContent(String resource) throws IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec/instance/" + resource;
        File file = new File(homePath);

        if (!file.isFile()) {
            throw new IOException("resource is not file: " + resource);
        }

        return new String(Files.readAllBytes(file.toPath()));
    }
}
