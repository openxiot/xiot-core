package cn.geekcity.xiot.utils.resources;

import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLDecoder;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Collectors;

public class FileInResources {

    private static FileInResources INSTANCE;
    private static final Object OBJECT = new Object();

    public static FileInResources getInstance() {
        synchronized (OBJECT) {
            if (INSTANCE == null) {
                INSTANCE = new FileInResources();
            }

            return INSTANCE;
        }
    }

    private FileInResources() {
    }

    public Future<byte[]> getBytes(Vertx vertx, String resource) {
        Promise<byte[]> promise = Promise.promise();

        vertx.executeBlocking(
                p -> {
                    try {
                        p.complete(getBytesBlocking(resource));
                    } catch (Exception e) {
                        p.fail(e);
                    }
                },
                promise);

        return promise.future();
    }

    public Buffer getBufferBlocking(String resource) {
        return Buffer.buffer(getBytesBlocking(resource));
    }

    public byte[] getBytesBlocking(String resource) {
        try (InputStream is = getClass().getResourceAsStream(resource)) {
            assert is != null;
            byte[] bytes = new byte[is.available()];
            is.read(bytes);
            return bytes;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Future<String> getString(Vertx vertx, String resource) {
        Promise<String> promise = Promise.promise();

        vertx.executeBlocking(
                p -> {
                    try {
                        p.complete(getStringBlocking(resource));
                    } catch (Exception e) {
                        p.fail(e);
                    }
                },
                promise);

        return promise.future();
    }

    public String getStringBlocking(String resource) {
        return new String(getBytesBlocking(resource));
    }

    public Future<JsonObject> getJsonObject(Vertx vertx, String resource) {
        Promise<JsonObject> promise = Promise.promise();

        vertx.executeBlocking(
                p -> {
                    try {
                        p.complete(getJsonObjectBlocking(resource));
                    } catch (Exception e) {
                        p.fail(e);
                    }
                },
                promise);

        return promise.future();
    }

    public JsonObject getJsonObjectBlocking(String resource) {
        return new JsonObject(getStringBlocking(resource));
    }

    public Future<JsonArray> getJsonArray(Vertx vertx, String resource) {
        Promise<JsonArray> promise = Promise.promise();

        vertx.executeBlocking(
                p -> {
                    try {
                        p.complete(getJsonArrayBlocking(resource));
                    } catch (Exception e) {
                        p.fail(e);
                    }
                },
                promise);

        return promise.future();
    }

    public JsonArray getJsonArrayBlocking(String resource) {
        return new JsonArray(getStringBlocking(resource));
    }

    public Future<List<String>> getFiles(Vertx vertx, String resource) {
        Promise<List<String>> promise = Promise.promise();

        vertx.executeBlocking(
                p -> {
                    try {
                        p.complete(getFilesBlocking(resource));
                    } catch (Exception e) {
                        p.fail(e);
                    }
                },
                promise);

        return promise.future();
    }

    public List<String> getFilesBlocking(String resource) {
        URL url = getClass().getResource(resource);
        if (url != null) {
            if (url.getProtocol().equals("file")) {
                return getFilesInFolderBlocking(url, resource);
            } else if (url.getProtocol().equals("jar")) {
                return getFilesInResourcesBlocking(url, resource);
            }
        }

        return new ArrayList<>();
    }

    public Future<List<String>> getFolders(Vertx vertx, String resource) {
        Promise<List<String>> promise = Promise.promise();

        vertx.executeBlocking(
                p -> {
                    try {
                        p.complete(getFoldersBlocking(resource));
                    } catch (Exception e) {
                        p.fail(e);
                    }
                },
                promise);

        return promise.future();
    }

    public List<String> getFoldersBlocking(String resource) {
        URL url = getClass().getResource(resource);
        if (url != null) {
            if (url.getProtocol().equals("file")) {
                return getFilesInFolderBlocking(url, resource);
            } else if (url.getProtocol().equals("jar")) {
                return getFoldersInResourcesBlocking(url, resource);
            }
        }

        return new ArrayList<>();
    }

    public Future<List<String>> getFilesInFolder(Vertx vertx, URL url, String resource) {
        Promise<List<String>> promise = Promise.promise();

        vertx.executeBlocking(
                p -> {
                    try {
                        p.complete(getFilesInFolderBlocking(url, resource));
                    } catch (Exception e) {
                        p.fail(e);
                    }
                },
                promise);

        return promise.future();
    }

    private List<String> getFilesInFolderBlocking(URL url, String resource) {
        List<String> list = new ArrayList<>();

        File file = new File(url.getFile());
        if (file.exists()) {
            if (file.isDirectory()) {
                String[] files = file.list();
                if (files != null) {
                    return Arrays.stream(files).map(x -> resource + "/" + x).collect(Collectors.toList());
                }
            }
        }

        return list;
    }

    public Future<List<String>> getFilesInResources(Vertx vertx, URL url, String resource) {
        Promise<List<String>> promise = Promise.promise();

        vertx.executeBlocking(
                p -> {
                    try {
                        p.complete(getFilesInResourcesBlocking(url, resource));
                    } catch (Exception e) {
                        p.fail(e);
                    }
                },
                promise);

        return promise.future();
    }

    private List<String> getFilesInResourcesBlocking(URL url, String resource) {
        List<String> list = new ArrayList<>();

        String path = url.getPath();
        String jarPath = path.substring(path.indexOf("/"), url.getPath().indexOf("!"));

        int folderDepth = resource.split("/").length;

        try (JarFile jarFile = new JarFile(URLDecoder.decode(jarPath, "UTF-8"))){
            Enumeration<JarEntry> jarEntries = jarFile.entries();

            while (jarEntries.hasMoreElements()) {
                JarEntry jarEntry = jarEntries.nextElement();

                if (! jarEntry.isDirectory()) {
                    String name = "/" + jarEntry.getName();
                    int fileDepth = name.split("/").length;
                    if (name.startsWith(resource) && fileDepth == folderDepth + 1) {
                        list.add(name);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return list;
    }

    public Future<List<String>> getFoldersInResources(Vertx vertx, URL url, String resource) {
        Promise<List<String>> promise = Promise.promise();

        vertx.executeBlocking(
                p -> {
                    try {
                        p.complete(getFoldersInResourcesBlocking(url, resource));
                    } catch (Exception e) {
                        p.fail(e);
                    }
                },
                promise);

        return promise.future();
    }

    private List<String> getFoldersInResourcesBlocking(URL url, String resource) {
        List<String> list = new ArrayList<>();

        String path = url.getPath();
        String jarPath = path.substring(path.indexOf("/"), url.getPath().indexOf("!"));

        int folderDepth = resource.split("/").length;

        try (JarFile jarFile = new JarFile(URLDecoder.decode(jarPath, "UTF-8"))){
            Enumeration<JarEntry> jarEntries = jarFile.entries();

            while (jarEntries.hasMoreElements()) {
                JarEntry jarEntry = jarEntries.nextElement();

                if (jarEntry.isDirectory()) {
                    String name = "/" + jarEntry.getName();
                    int fileDepth = name.split("/").length;
                    if (name.startsWith(resource) && fileDepth == folderDepth + 1) {
                        list.add(name);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return list;
    }
}
