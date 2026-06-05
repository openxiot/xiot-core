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

import java.util.*;

@RunWith(VertxUnitRunner.class)
public class DatabaseProxyInsertOrUpdate2Test {

    @Rule
    public RunTestOnContext rule = new RunTestOnContext();
    private DatabaseProxy proxy;
    private final String DID = UUID.randomUUID().toString();

    @Before
    public void before(TestContext context) {
        System.out.println("before");
        H2embedded.initialize();

        String sql = "CREATE TABLE " + Store.Shadow.TABLE + " (  "
                + Store.Shadow.DID + " TEXT NOT NULL PRIMARY KEY, "
                + Store.Shadow.SHADOWS + " TEXT, "
                + Store.Shadow.TIMESTAMP + " INTEGER);";

        JsonObject config = new JsonObject()
                .put("url", String.format("%s:%s.%s;MODE=MySQL", H2embedded.PROTOCOL, "./build/test/iot", "test2_for_insert_or_update"))
                .put("datasourceName", "pool-name")
                .put("max_pool_size", 5)
                .put("acquire_retry_attempts", 3); // 尝试3次

        proxy = DatabaseProxy.create(rule.vertx(), config);
        proxy.exists("21", Store.Shadow.TABLE)
                .compose(exists -> {
                    if (exists) {
                        System.out.println("table exists: " + Store.Shadow.TABLE);
                        return Future.succeededFuture();
                    } else {
                        System.out.println("table not exists: " + Store.Shadow.TABLE);
                        return proxy.execSQL("22", sql);
                    }
                })
                .compose(x -> insert(DID))
                .onComplete(context.asyncAssertSuccess());
    }

    @After
    public void after(TestContext context) {
        System.out.println("after");
        proxy.delete("23", Store.Shadow.TABLE)
                .onComplete(context.asyncAssertSuccess());
    }

    @Test
    public void insertOrUpdate(TestContext context) {
        insertOrUpdate(DID)
                .compose(x -> insertOrUpdate("did1", "did2"))
                .onComplete(context.asyncAssertSuccess());
    }

    private Future<Void> insert(String did) {
        JsonArray array = new JsonArray();
        array.add(new JsonObject().put("siid", 1).put("piid", 1).put("value", true));

        Map<String, Object> values = new HashMap<>();
        values.put(Store.Shadow.DID, did);
        values.put(Store.Shadow.SHADOWS, array.encode());
        values.put(Store.Shadow.TIMESTAMP, 1);
        return proxy.insert("24", Store.Shadow.TABLE, values);
    }

    private Future<Void> insertOrUpdate(String did) {
        JsonArray shadows = new JsonArray();
        shadows.add(new JsonObject().put("siid", 1).put("piid", 1).put("value", false));
        shadows.add(new JsonObject().put("siid", 2).put("piid", 1).put("value", "hi"));
        shadows.add(new JsonObject().put("siid", 3).put("piid", 2).put("value", 100));
        Map<String, Object> values = new HashMap<>();
        values.put(Store.Shadow.DID, did);
        values.put(Store.Shadow.SHADOWS, shadows.encode());
        values.put(Store.Shadow.TIMESTAMP, 1014);
        return proxy.upsert("25", Store.Shadow.TABLE, Store.Shadow.DID, values);
    }

    private Future<Void> insertOrUpdate(String did, String did2) {
        JsonArray shadows1 = new JsonArray();
        shadows1.add(new JsonObject().put("siid", 1).put("piid", 1).put("value", false));
        shadows1.add(new JsonObject().put("siid", 2).put("piid", 1).put("value", "hi"));
        shadows1.add(new JsonObject().put("siid", 3).put("piid", 2).put("value", 100));
        Map<String, Object> values1 = new HashMap<>();
        values1.put(Store.Shadow.DID, did);
        values1.put(Store.Shadow.SHADOWS, shadows1.encode());
        values1.put(Store.Shadow.TIMESTAMP, 1014);

        JsonArray shadows2 = new JsonArray();
        shadows2.add(new JsonObject().put("siid", 1).put("piid", 1).put("value", false));
        shadows2.add(new JsonObject().put("siid", 2).put("piid", 1).put("value", "hi"));
        shadows2.add(new JsonObject().put("siid", 3).put("piid", 2).put("value", 100));
        Map<String, Object> values2 = new HashMap<>();
        values2.put(Store.Shadow.DID, did2);
        values2.put(Store.Shadow.SHADOWS, shadows2.encode());
        values2.put(Store.Shadow.TIMESTAMP, 1014);

        List<Map<String, Object>> list = new ArrayList<>();
        list.add(values1);
        list.add(values2);

        return proxy.bulkUpsert("26", Store.Shadow.TABLE, Store.Shadow.DID, list);
    }
}
