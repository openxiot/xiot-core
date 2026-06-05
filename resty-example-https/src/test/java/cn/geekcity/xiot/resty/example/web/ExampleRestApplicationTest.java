package cn.geekcity.xiot.resty.example.web;

import io.vertx.ext.unit.TestContext;
import io.vertx.ext.unit.junit.RunTestOnContext;
import io.vertx.ext.unit.junit.VertxUnitRunner;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(VertxUnitRunner.class)
public class ExampleRestApplicationTest extends AbstractTest {

    @Rule
    public RunTestOnContext rule = new RunTestOnContext();

    @Before
    public void start(TestContext context) {
        start(rule.vertx(), "/default.json")
                .onComplete(context.asyncAssertSuccess());
    }

    @After
    public void after(TestContext context) {
    }

    @Test
    public void getHealth(TestContext context) {
        proxy.getHealth()
                .onComplete(context.asyncAssertSuccess());
    }

    @Test
    public void getPlatforms(TestContext context) {
        proxy.getPlatforms()
                .onComplete(context.asyncAssertSuccess());
    }
}