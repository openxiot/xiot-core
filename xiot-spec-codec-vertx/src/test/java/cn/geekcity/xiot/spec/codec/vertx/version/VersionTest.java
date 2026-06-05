package cn.geekcity.xiot.spec.codec.vertx.version;

import cn.geekcity.xiot.spec.version.Version;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;

public class VersionTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/version");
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
            this.decode(file);
        }
    }

    private void decode(File file) throws IOException {
        System.out.println("check: " + file.getAbsolutePath());

        if (file.isDirectory()) {
            return;
        }

        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        JsonArray in = object.getJsonArray("in", new JsonArray());
        JsonArray out = object.getJsonArray("out", new JsonArray());
        List<Version> versions = new ArrayList<>();

        for (Object o : in) {
            if (o instanceof String) {
                Version version = Version.fromString((String) o);
                versions.add(version);
            }
        }

        JsonArray result = new JsonArray(versions.stream().sorted(Version::compareTo)
                .map(Version::toString)
                .collect(Collectors.toList()));

        assertEquals(result, out);
    }
}