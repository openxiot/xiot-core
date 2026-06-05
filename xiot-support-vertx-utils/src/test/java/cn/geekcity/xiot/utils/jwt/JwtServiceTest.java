package cn.geekcity.xiot.utils.jwt;

import cn.geekcity.xiot.spec.codec.vertx.jwt.JwtCodec;
import cn.geekcity.xiot.utils.resources.FileInResources;
import io.vertx.core.Future;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.unit.TestContext;
import io.vertx.ext.unit.junit.RunTestOnContext;
import io.vertx.ext.unit.junit.VertxUnitRunner;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(VertxUnitRunner.class)
public class JwtServiceTest {

    private static final String TAG = "JwtServiceTest";

    @Rule
    public RunTestOnContext rule = new RunTestOnContext();

    @Test
    public void test(TestContext context){
        Logger logger = LoggerFactory.getLogger(TAG);
        JsonObject config = FileInResources.getInstance().getJsonObjectBlocking("/jwt.json");
        logger.info("config: " + config);

        JwtService service = JwtService.create(rule.vertx(), logger, JwtCodec.decode(config));

        String id = "xyz";
        JsonObject o = new JsonObject().put("id", id);
        logger.info("object: " + o);

        String token = service.sign(o);
        logger.info("token: " + token);

        service.verify(token)
                .compose(x -> check(x, id))
                .onComplete(context.asyncAssertSuccess());
    }

    private Future<Void> check(JsonObject a, String id) {
        String value = a.getString("id");
        if (id.equals(value)) {
            return Future.succeededFuture();
        } else {
            return Future.failedFuture(id + " not equals: " + value);
        }
    }
}
