package cn.geekcity.xiot.spec.codec.vertx.operation;

import cn.geekcity.xiot.spec.operation.EventOperation;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class EventOperationCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequests("/operation/event/request");
        decodeResponses("/operation/event/response");
    }

    private void decodeRequests(String resource) throws URISyntaxException, IOException {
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
            this.decodeRequest(file);
        }
    }

    private void decodeRequest(File file) throws IOException {
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        EventOperation operation = EventOperationCodec.QUERY.decode(object);
        JsonObject newObject = EventOperationCodec.QUERY.encode(operation);

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeResponses(String resource) throws URISyntaxException, IOException {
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
            this.decodeResponse(file);
        }
    }

    private void decodeResponse(File file) throws IOException {
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        EventOperation operation = EventOperationCodec.RESULT.decode(object);
        JsonObject newObject = EventOperationCodec.RESULT.encode(operation);

        assertEquals(object.toString(), newObject.toString());
    }
}