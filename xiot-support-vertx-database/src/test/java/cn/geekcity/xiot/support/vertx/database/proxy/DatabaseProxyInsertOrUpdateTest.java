package cn.geekcity.xiot.support.vertx.database.proxy;

import cn.geekcity.xiot.support.vertx.database.h2.H2embedded;
import io.vertx.core.Future;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.unit.TestContext;
import io.vertx.ext.unit.junit.RunTestOnContext;
import io.vertx.ext.unit.junit.VertxUnitRunner;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RunWith(VertxUnitRunner.class)
public class DatabaseProxyInsertOrUpdateTest {

    @Rule
    public RunTestOnContext rule = new RunTestOnContext();
    private DatabaseProxy proxy;
    private final String DID = UUID.randomUUID().toString();

    @Before
    public void before(TestContext context) {
        System.out.println("before");
        H2embedded.initialize();

        String sql = "CREATE TABLE " + Store.Device.TABLE + " (  "
                + Store.Device.DID + " TEXT NOT NULL PRIMARY KEY, "
                + Store.Device.TYPE + " TEXT, "
                + Store.Device.ONLINE + " INTEGER, "
                + Store.Device.PROTOCOL + " TEXT, "
                + Store.Device.PARENT_ID + " TEXT, "
                + Store.Device.ROOT_ID + " TEXT, "
                + Store.Device.MEMBERS + " TEXT);";

        JsonObject config = new JsonObject()
                .put("url", String.format("%s:%s.%s;MODE=MySQL", H2embedded.PROTOCOL, "./build/test/iot", "test_for_insert_or_update"))
                .put("datasourceName", "pool-name")
                .put("max_pool_size", 5)
                .put("acquire_retry_attempts", 3); // 尝试3次

        proxy = DatabaseProxy.create(rule.vertx(), config);
        proxy.exists("31", Store.Device.TABLE)
                .compose(exists -> exists ? Future.succeededFuture(): proxy.execSQL("32", sql))
                .compose(x -> insert(DID))
                .onComplete(context.asyncAssertSuccess());
    }

    @After
    public void after(TestContext context) {
        System.out.println("after");
        proxy.delete("33", Store.Device.TABLE)
                .onComplete(context.asyncAssertSuccess());
    }

    @Test
    public void insertOrUpdate(TestContext context) {
        insertOrUpdate(DID)
                .compose(x -> insertOrUpdate("hello"))
                .onComplete(context.asyncAssertSuccess());
    }

    private Future<Void> insert(String did) {
        Map<String, Object> values = new HashMap<>();
        values.put(Store.Device.DID, did);
        values.put(Store.Device.TYPE, "xxxx");
        values.put(Store.Device.ONLINE, 1);
        values.put(Store.Device.PROTOCOL, "wifi");
        values.put(Store.Device.PARENT_ID, "xyz");
        values.put(Store.Device.ROOT_ID, "xyz");
        values.put(Store.Device.MEMBERS, "bbb,cccc");
        return proxy.insert("34", Store.Device.TABLE, values);
    }

    private Future<Void> insertOrUpdate(String did) {
        JsonArray array = new JsonArray();
        array.add(new JsonObject().put("zigbee", "3.0"));

        Map<String, Object> values = new HashMap<>();
        values.put(Store.Device.DID, did);
        values.put(Store.Device.TYPE, "xxxx");
        values.put(Store.Device.ONLINE, 0);
        values.put(Store.Device.PROTOCOL, array.encode());
        values.put(Store.Device.PARENT_ID, "aaa");
        values.put(Store.Device.ROOT_ID, "bbb");
        values.put(Store.Device.MEMBERS, "zzz,yyy");
        return proxy.upsert("35", Store.Device.TABLE, Store.Device.DID, values);
    }
}
