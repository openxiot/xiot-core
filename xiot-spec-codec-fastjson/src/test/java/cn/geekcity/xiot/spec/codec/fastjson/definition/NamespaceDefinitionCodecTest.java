package cn.geekcity.xiot.spec.codec.fastjson.definition;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import cn.geekcity.xiot.spec.definition.NamespaceDefinition;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.fail;

public class NamespaceDefinitionCodecTest {


    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/definition/namespaces");
    }

    private void decode(String resource) throws URISyntaxException, IOException {
        System.out.println("folder: " + resource);

        File file = FileUtil.getFile(resource);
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

        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));
        NamespaceDefinition definition = NamespaceDefinitionCodec.decode(object);
        JSONObject newObject = NamespaceDefinitionCodec.encode(definition);

        if (! object.equals(newObject)) {
            String s1 = object.toString();
            String s2 = newObject.toString();
            System.out.println("    old => " + s1);
            System.out.println("    new => " + s2);
            fail();
        }
    }
}