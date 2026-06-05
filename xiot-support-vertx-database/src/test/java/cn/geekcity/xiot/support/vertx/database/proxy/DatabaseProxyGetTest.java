package cn.geekcity.xiot.support.vertx.database.proxy;


import cn.geekcity.xiot.support.vertx.database.h2.H2embedded;
import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.unit.Async;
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
public class DatabaseProxyGetTest {

    @Rule
    public RunTestOnContext rule = new RunTestOnContext();
    private DatabaseProxy proxy;
    private final String DID = UUID.randomUUID().toString();

    @Before
    public void before(TestContext context) {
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
                .put("url", String.format("%s:%s.%s", H2embedded.PROTOCOL, "./build/test/iot", "test_for_get"))
                .put("datasourceName", "pool-name")
                .put("max_pool_size", 5)
                .put("acquire_retry_attempts", 3); // 尝试3次

        System.out.println("config: " + config.encodePrettily());

        proxy = DatabaseProxy.create(rule.vertx(), config);
        proxy.exists("11", Store.Device.TABLE)
                .compose(exists -> exists ? Future.succeededFuture(): proxy.execSQL("12", sql))
                .compose(x -> insert(UUID.randomUUID().toString()))
                .compose(x -> insert(UUID.randomUUID().toString()))
                .compose(x -> insert(DID))
                .onComplete(context.asyncAssertSuccess());
    }

    @After
    public void after(TestContext context) {
        System.out.println("after");
        proxy.delete("13", Store.Device.TABLE)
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
        return proxy.insert("14", Store.Device.TABLE, values);
    }

    @Test
    public void getMany(TestContext context) {
        Async async = context.async();
        String selection = String.format("%s = ? AND %s = ?", Store.Device.PROTOCOL, Store.Device.ROOT_ID);
        String[] selectionArgs = new String[]{"wifi", "xyz"};
        proxy.query("15", Store.Device.TABLE,  Store.Device.FIELDS, selection, selectionArgs)
                .onFailure(context::fail)
                .onSuccess(x -> {
                    context.assertNotEquals(x.size(), 0);
                    async.complete();
                });
    }

    @Test
    public void getOne(TestContext context) {
        String selection = String.format("%s = ?", Store.Device.DID);
        String[] selectionArgs = new String[]{DID};
        proxy.queryOne("16", Store.Device.TABLE,  Store.Device.FIELDS, selection, selectionArgs)
                .onComplete(context.asyncAssertSuccess());
    }
}
