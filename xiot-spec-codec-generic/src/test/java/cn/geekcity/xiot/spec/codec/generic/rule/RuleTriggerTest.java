package cn.geekcity.xiot.spec.codec.generic.rule;

import cn.geekcity.xiot.spec.codec.generic.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.rule.RuleContent;
import cn.geekcity.xiot.spec.rule.parser.rdl.RuleContentRdlParser;
import cn.geekcity.xiot.spec.xid.PropertyID;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class RuleTriggerTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        System.out.println("--- AutomationTriggerTest ---");
        test("/rule/trigger");
    }

    private void test(String resource) throws URISyntaxException, IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File file = new File(homePath);
        if (file.isFile()) {
            throw new IllegalArgumentException("invalid folder: " + resource);
        }

        File[] list = file.listFiles();
        if (list != null) {
            for (File f : list) {
                test(f);
            }
        }
    }

    private void test(File file) throws IOException {
        System.out.println("test: " + file.getName());

        if (file.isDirectory()) {
            testTrigger(file);
        }
    }

    private void testTrigger(File file) throws IOException {
        File[] list = file.listFiles();
        if (list == null) {
            return;
        }

        Map<String, File> files = new HashMap<>();

        for (File f : list) {
            if (f.getName().equals("rule.txt")) {
                files.put("rules", f);
            } else if (f.getName().equals("conditions.json")) {
                files.put("conditions", f);
            }
        }

        if (!files.containsKey("rules")) {
            throw new IllegalArgumentException("rule.txt not found!");
        }

        if (!files.containsKey("conditions")) {
            throw new IllegalArgumentException("conditions.json not found!");
        }

        File automationFile = files.get("rules");
        File conditionsFile = files.get("conditions");

        RuleContentRdlParser parser = new RuleContentRdlParser();
        RuleContent content = parser.parse(new String(Files.readAllBytes(automationFile.toPath())).trim());
        JSONObject object = new JSONObject(new String(Files.readAllBytes(conditionsFile.toPath())));
        JSONArray conditions = object.getJSONArray("conditions");

        for (Object condition : conditions) {
            if (condition instanceof JSONObject) {
                testTrigger(content, (JSONObject) condition);
            } else {
                throw new IllegalArgumentException("invalid condition: " + condition);
            }
        }
    }

    private void testTrigger(RuleContent content, JSONObject condition) {
        System.out.println("testTrigger: " + condition.toString());

        boolean result = condition.getBoolean("result");
        List<PropertyOperation> properties = PropertyOperationCodec.Get.RESULT.decode(condition.getJSONArray("properties"));
        Map<PropertyID, Object> values = new HashMap<>();

        for (PropertyOperation o : properties) {
            if (o.isCompleted()) {
                values.put(o.pid(), o.value());
            }
        }

        assertEquals(result, content.trigger().check(null, values, null, null));
    }
}