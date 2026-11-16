package cn.geekcity.xiot.support.codegen.cli;

import cn.geekcity.xiot.spec.codec.vertx.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import io.vertx.core.json.JsonObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 加载产品功能描述文档：本地 JSON 文件或 http(s) 链接，并解码为 DeviceInstance。
 */
public final class SpecLoader {

    private SpecLoader() {
    }

    public static DeviceInstance load(String spec) throws IOException {
        return DeviceInstanceCodec.decode(new JsonObject(read(spec)));
    }

    public static String read(String spec) throws IOException {
        if (spec.startsWith("http://") || spec.startsWith("https://")) {
            return fetch(spec);
        }
        return new String(Files.readAllBytes(Paths.get(spec)), StandardCharsets.UTF_8);
    }

    private static String fetch(String url) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(15_000);
        conn.setReadTimeout(15_000);
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("Accept", "application/json, text/plain, */*");
        if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
            conn.disconnect();
            throw new IOException("HTTP " + conn.getResponseCode() + " while fetching " + url);
        }
        try (InputStream in = conn.getInputStream()) {
            return new String(readAll(in), StandardCharsets.UTF_8);
        } finally {
            conn.disconnect();
        }
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) != -1) {
            bos.write(buf, 0, n);
        }
        return bos.toByteArray();
    }
}