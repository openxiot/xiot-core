package cn.geekcity.xiot.utils.http;

import io.vertx.core.Promise;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.HttpResponse;

public final class HttpResponseHandler {

    public void handleResponse(Promise<Void> promise, HttpResponse<Buffer> response) {
        if (response.statusCode() == 200) {
            JsonObject result = response.bodyAsJsonObject();
            String msg = result.getString("msg", "ok");
            if (msg.equals("ok")) {
                promise.complete();
            } else {
                promise.fail(result.getString("description", "null"));
            }
        } else {
            promise.fail(response.statusMessage());
        }
    }

    public void handleJsonArrayResponse(Promise<JsonArray> promise, HttpResponse<Buffer> response) {
        if (response.statusCode() == 200) {
            JsonObject result = response.bodyAsJsonObject();
            String msg = result.getString("msg", "ok");
            if (msg.equals("ok")) {
                promise.complete(result.getJsonArray("data", new JsonArray()));
            } else {
                promise.fail(result.getString("description", "null"));
            }
        } else {
            promise.fail(response.statusMessage());
        }
    }

    public void handleJsonObjectResponse(Promise<JsonObject> promise, HttpResponse<Buffer> response) {
        if (response.statusCode() == 200) {
            JsonObject result = response.bodyAsJsonObject();
            String msg = result.getString("msg", "ok");
            if (msg.equals("ok")) {
                promise.complete(result.getJsonObject("data", new JsonObject()));
            } else {
                promise.fail(result.getString("description", "null"));
            }
        } else {
            promise.fail(response.statusMessage());
        }
    }

    public void handleStringResponse(Promise<String> promise, HttpResponse<Buffer> response, String key, String defaultValue) {
        if (response.statusCode() == 200) {
            JsonObject result = response.bodyAsJsonObject();
            String msg = result.getString("msg", "ok");
            JsonObject data = result.getJsonObject("data", new JsonObject());
            if (msg.equals("ok")) {
                promise.complete(data.getString(key, defaultValue));
            } else {
                promise.fail(result.getString("description", "null"));
            }
        } else {
            promise.fail(response.statusMessage());
        }
    }
}