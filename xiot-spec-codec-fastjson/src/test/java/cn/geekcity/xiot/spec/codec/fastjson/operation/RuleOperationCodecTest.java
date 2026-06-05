package cn.geekcity.xiot.spec.codec.fastjson.operation;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.operation.RuleOperation;
import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.List;

/**
 * Author zhanghaitao039
 * create 2022/3/8 3:16 下午
 */
public class RuleOperationCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/operation/rule/request");
        decodeResult("/operation/rule/response");
    }

    private void decodeRequest(String resource) throws URISyntaxException, IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File folder = new File(homePath);

        if (folder.isFile()) {
            throw new IOException("resource is not folder: " + resource);
        }

        File[] files = folder.listFiles();
        if (files == null) {
            throw new IOException("folder not contains files: " + resource);
        }

        for (File file : files) {
            this.decodeRequests(file);
        }
    }

    private void decodeResult(String resource) throws URISyntaxException, IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File folder = new File(homePath);

        if (folder.isFile()) {
            throw new IOException("resource is not folder: " + resource);
        }

        File[] files = folder.listFiles();
        if (files == null) {
            throw new IOException("folder not contains files: " + resource);
        }

        for (File file : files) {
            this.decodeResults(file);
        }
    }

    private void decodeRequests(File file) throws IOException {
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));

        JSONArray array = object.getJSONArray("rules");
        List<RuleOperation> rules = RuleOperationCodec.QUERY.decode(array);

        JSONArray a = RuleOperationCodec.QUERY.encode(rules);
        JSONObject newObject = new JSONObject().fluentPut("rules", a);

        Assert.assertTrue(object.equals(newObject));
//        Assert.assertEquals(object, newObject);
    }

    private void decodeResults(File file) throws IOException {
        JSONObject object = JSONObject.parseObject(new String(Files.readAllBytes(file.toPath())));

        JSONArray array = object.getJSONArray("rules");
        List<RuleOperation> rules = RuleOperationCodec.RESULT.decode(array);

        JSONArray a = RuleOperationCodec.RESULT.encode(rules);
        JSONObject newObject = new JSONObject().fluentPut("rules", a);

        Assert.assertTrue(object.equals(newObject));
//        Assert.assertEquals(object, newObject);
    }
}
