package cn.geekcity.xiot.xcp.vertx.impl.device.server.ws.example.utils;

import io.vertx.core.json.JsonObject;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.*;

public final class ResourceUtils {

    private ResourceUtils() {
    }

    public static JsonObject getObject(Object context, String resource) throws IOException {
        InputStream is = context.getClass().getResourceAsStream(resource);

        byte[] bytes = new byte[is.available()];
        is.read(bytes);

        return new JsonObject(new String(bytes));
    }

    private static Path getResource(Object context, String resource) throws URISyntaxException, IOException {
        URI uri = context.getClass().getResource(resource).toURI();
//        System.out.println("uri.toString: " + uri.toString());
//        System.out.println("uri.getPath: " + uri.getPath());
//        System.out.println("uri.getRawPath: " + uri.getRawPath());
//
//        InputStream is = context.getClass().getResourceAsStream(resource);
//        System.out.println("is.available: " + is.available());
//
//        String r = context.getClass().getResource(resource).toString();
//        System.out.println("resource: " + r);

//        Map<String, String> env = new HashMap<>();
        String[] array = uri.toString().split("!");
        String jar = array[0];
        String path = array[1];

        System.out.println("jar: " + jar);
        System.out.println("path: " + path);

        return Paths.get("." + path);

//        return FileSystems.getDefault().getPath(path);
//        return FileSystems.newFileSystem(URI.create(jar), new HashMap<>()).getPath(path);

//        FileSystem fs = FileSystems.newFileSystem(URI.create(array[0]), env);
//        return fs.getPath(array[1]);
    }
}
