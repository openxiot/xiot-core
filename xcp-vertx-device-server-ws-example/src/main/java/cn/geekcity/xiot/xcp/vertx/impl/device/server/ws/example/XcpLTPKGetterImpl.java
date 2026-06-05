package cn.geekcity.xiot.xcp.vertx.impl.device.server.ws.example;

import cn.geekcity.xiot.xcp.vertx.keypair.common.XcpLTPKGetter;
import cn.geekcity.xiot.xcp.vertx.impl.device.server.ws.example.utils.ResourceUtils;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.status.Status;
import io.vertx.core.Future;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.bouncycastle.util.encoders.Base64;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class XcpLTPKGetterImpl implements XcpLTPKGetter {

    private final byte[] serverSeed;
    private final Map<String, byte[]> deviceLTPKs = new HashMap<>();
    private final Map<String, byte[]> typeLTPKs = new HashMap<>();
    private final Map<String, byte[]> productLTPKs = new HashMap<>();

    public XcpLTPKGetterImpl() throws IOException {
        JsonObject object = ResourceUtils.getObject(this, "/Precomputed.json");

        serverSeed = Base64.decode(object.getJsonObject("server").getString("seed"));
        JsonArray devices = object.getJsonArray("devices");

        for (int i = 0; i < devices.size(); ++i) {
            JsonObject device = devices.getJsonObject(i);
            String deviceId = device.getString("deviceId");
            byte[] publicKey = Base64.decode(device.getString("publicKey"));
            this.deviceLTPKs.put(deviceId, publicKey);
        }

        JsonArray types = object.getJsonArray("types");
        for (int i = 0; i < types.size(); ++i) {
            JsonObject o = types.getJsonObject(i);
            String type = o.getString("type");
            int productId = o.getInteger("product-id");
            int productVersion = o.getInteger("product-version");
            byte[] publicKey = Base64.decode(o.getString("publicKey"));

            this.typeLTPKs.put(type, publicKey);
            this.productLTPKs.put(productId + "#" + productVersion, publicKey);
        }
    }

    public byte[] getServerSeed() {
        return serverSeed;
    }

    @Override
    public Future<byte[]> getTypeLTPK(String deviceType) {
        byte[] value = typeLTPKs.get(deviceType);
        if (value == null) {
            return Future.failedFuture(new IotError(Status.INTERNAL_ERROR, "type not found!"));
        }

        return Future.succeededFuture(value);
    }

    @Override
    public Future<byte[]> getDeviceLTPK(String did) {
        byte[] value = deviceLTPKs.get(did);
        if (value == null) {
            return Future.failedFuture(new IotError(Status.INTERNAL_ERROR, "device not found!"));
        }

        return Future.succeededFuture(value);
    }
}