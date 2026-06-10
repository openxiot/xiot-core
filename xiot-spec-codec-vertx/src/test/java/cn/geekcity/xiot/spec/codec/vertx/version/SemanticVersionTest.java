package cn.geekcity.xiot.spec.codec.vertx.version;

import cn.geekcity.xiot.spec.codec.vertx.TestBase;
import cn.geekcity.xiot.spec.version.SemanticVersion;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@RunWith(Parameterized.class)
public class SemanticVersionTest extends TestBase {

    @Parameterized.Parameters(name = "{0}")
    public static Collection<File> data() {
        String dir="/version";
        return getFiles(dir);
    }


    @Test
    public void decode() throws IOException {
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        JsonArray in = object.getJsonArray("in", new JsonArray());
        JsonArray out = object.getJsonArray("out", new JsonArray());
        List<SemanticVersion> versions = new ArrayList<>();

        for (Object o : in) {
            if (o instanceof String) {
                SemanticVersion version = SemanticVersion.fromString((String) o);
                versions.add(version);
            }
        }

        JsonArray result = new JsonArray(versions.stream().sorted(SemanticVersion::compareTo)
                .map(SemanticVersion::toString)
                .collect(Collectors.toList()));

        assertJsonArray(result, out);
    }
}