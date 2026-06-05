package cn.geekcity.xiot.spec.codec.fastjson.instance;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.fail;

public class ArgumentCodecTest {

    @Test
    public void test() throws IOException {
        test0("/instance/argument");
    }

    public void test0(String resource) throws IOException {
        File root = FileUtil.getFile(resource);

        if (root.isDirectory()) {
            testDirectory(root);
        } else {
            throw new RuntimeException("directory /instance/argument not found");
        }
    }

    private void testFile(File file) throws IOException {
        System.out.println("test: " + file.getPath());
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));
        Argument argument = ArgumentCodec.decode(object);
        JSONObject newObject = ArgumentCodec.encode(argument);

        if (! object.equals(newObject)) {
            String s1 = object.toString();
            String s2 = newObject.toString();
            if (! s1.equals(s2)) {
                System.out.println("    check failed: " + file.getName());
                System.out.println("    old => " + s1);
                System.out.println("    new => " + s2);
                fail();
            }
        }
    }

    private void testDirectory(File dir) throws IOException {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    testDirectory(file);
                } else {
                    testFile(file);
                }
            }
        }
    }

    private void decode(String resource) throws URISyntaxException, IOException {
        System.out.println("folder: " + resource);

        Path path = Paths.get(getClass().getResource(resource).toURI());
        File file = new File(path.toUri());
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
        DeviceInstance device = DeviceInstanceCodec.decode(object);
        JSONObject newObject = DeviceInstanceCodec.encode(device);

//        if (! object.similar(newObject)) {
//            String s1 = object.toString();
//            String s2 = newObject.toString();
//
//            if (! s1.equals(s2)) {
//                System.out.println("    check failed: " + file.getName());
//                System.out.println("    old => " + s1);
//                System.out.println("    new => " + s2);
//                fail();
//            }
//        }
    }
}