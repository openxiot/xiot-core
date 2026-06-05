package cn.geekcity.xiot.support.vertx.database.proxy;


import cn.geekcity.xiot.support.vertx.database.h2.H2embedded;
import io.vertx.core.Future;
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

@RunWith(VertxUnitRunner.class)
public class DatabaseProxyInsertTest {

    @Rule
    public RunTestOnContext rule = new RunTestOnContext();
    private DatabaseProxy proxy;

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
                .put("url", String.format("%s:%s.%s;MODE=MySQL", H2embedded.PROTOCOL, "./build/test/iot", "test_for_insert"))
                .put("datasourceName", "pool-name")
                .put("max_pool_size", 5)
                .put("acquire_retry_attempts", 3); // 尝试3次

        proxy = DatabaseProxy.create(rule.vertx(), config);
        proxy.exists("41", Store.Device.TABLE)
                .compose(exists -> {
                    if (exists) {
                        System.out.println("table exists: " + Store.Device.TABLE);
                        return Future.succeededFuture();
                    } else {
                        System.out.println("table not exists: " + Store.Device.TABLE);
                        return proxy.execSQL("42", sql);
                    }
                })
                .onComplete(context.asyncAssertSuccess());
    }

    @After
    public void after(TestContext context) {
        System.out.println("after");
        proxy.delete("43", Store.Device.TABLE)
                .onComplete(context.asyncAssertSuccess());
    }

    @Test
    public void insert(TestContext context) {
        insert("aaa")
                .compose(x -> insert("bbb"))
                .compose(x -> insert("ccc"))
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
        return proxy.insert("44", Store.Device.TABLE, values);
    }
}
