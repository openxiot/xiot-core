package cn.geekcity.xiot.resty.example.web.resource;

import cn.geekcity.xiot.resty.example.service.ExampleService;
import cn.geekcity.xiot.resty.web.resource.rest.RestResource;
import cn.geekcity.xiot.resty.web.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;

import javax.ws.rs.*;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.sse.OutboundSseEvent;
import javax.ws.rs.sse.Sse;
import javax.ws.rs.sse.SseEventSink;

@Path("/console")
@Produces({MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_JSON})
public class ExampleResource extends RestResource {

    private final Vertx vertx;
    private final ExampleService service;

    public ExampleResource(Vertx vertx, ExampleService service) {
        this.vertx = vertx;
        this.service = service;
    }


    @GET
    @Path("/event")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    public void getEvent(
            @Context Sse sse,
            @Context SseEventSink eventSink
    ) {
        logger.info("getEvent: new SSE connection");

        vertx.setPeriodic(3000, id -> {
            // 连接被关闭，取消定时器
            if (eventSink.isClosed()) {
                logger.info("SSE connection closed: " + id);
                vertx.cancelTimer(id);
                return;
            }

            // 浏览器端收到的数据如下：
            //
            // event: device-event
            // id: event-id-1
            // retry: 3000
            // data: {
            //    "type": "property-changed",
            //    "payload": {
            //        "property": {
            //            "pid": "47a5521d-4d28-4ad1-8126-03bd2910bcdc.1.3",
            //            "value": "hello"
            //        },
            //        "timestamp": 1640164172915
            //    }
            // }

            JsonObject object = new JsonObject()
                    .put("type", "property-changed")
                    .put("payload", new JsonObject()
                            .put("property", new JsonObject().put("pid", "aaaa.1.3").put("value", "hello"))
                    );

            // 构建事件
            OutboundSseEvent event = sse.newEventBuilder()
                    .name("device-event")
                    .id("event-id-1")
                    .reconnectDelay(3000) // 告诉浏览器，重新发起连接的时间间隔
                    .data(object)
                    .build();

            // 发送事件
            eventSink.send(event);
        });
    }

    @GET
    @Path("/health")
    @Operation(summary = "健康检查", tags = {"检查"}, responses = {
            @ApiResponse(responseCode = "200", description = "健康数据"),
    })
    public void getHealth(
            @Suspended final AsyncResponse ar
    ) {
        service.getHealth().onComplete(x -> handle(x, ar));
    }

    @GET
    @Path("/v1/oauth2/platforms")
    @Operation(summary = "读取第三方账号平台", tags = {"第三方账号平台"}, responses = {
            @ApiResponse(responseCode = "200", description = "第三方账号平台列表", content = @Content(schema = @Schema(implementation = Result.class))),
    })
    public void getPlatforms(
            @Suspended final AsyncResponse ar
    ) {
        service.getPlatforms().onComplete(x -> {
            if (x.failed()) {
                x.cause().printStackTrace();
                System.out.println("getPlatforms failed: " + x.cause().getMessage());
                System.out.println("getPlatforms: " + x.cause().getClass().getName());
            }
            handle(x, ar);
        });
    }

    @GET
    @Path("/v1/organizations/{type}")
    @Operation(summary = "读取组织列表(all, mine, owned, joined)", tags = {"组织"}, responses = {
            @ApiResponse(responseCode = "200", description = "组织列表", content = @Content(schema = @Schema(implementation = Result.class))),
    })
    public Response getOrganizations(
            @Parameter(description = "授权", required = true) @HeaderParam("authorization") String authorization,
            @Parameter(description = "类型", required = true) @PathParam("type") String type,
            @Parameter(description = "账号ID", required = false) @QueryParam("id") int accountId
    ) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
    }
}
