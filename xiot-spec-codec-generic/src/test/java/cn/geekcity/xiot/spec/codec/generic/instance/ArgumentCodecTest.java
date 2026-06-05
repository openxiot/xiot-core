package cn.geekcity.xiot.spec.codec.generic.instance;

import cn.geekcity.xiot.spec.instance.Argument;
import org.json.JSONObject;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.fail;

public class ArgumentCodecTest {

    @Test
    public void test() throws IOException, URISyntaxException {
        decode("/instance/argument");
    }

    private void decode(String resource) throws IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec/instance/argument";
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
        Argument argument = ArgumentCodec.decode(object);
        JSONObject newObject = ArgumentCodec.encode(argument);

        if (! object.similar(newObject)) {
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
}