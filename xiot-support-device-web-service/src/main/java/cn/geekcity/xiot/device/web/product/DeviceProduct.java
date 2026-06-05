package cn.geekcity.xiot.device.web.product;

import cn.geekcity.xiot.resty.web.resource.rest.RestResource;
import cn.geekcity.xiot.resty.web.result.Result;
import cn.geekcity.xiot.spec.codec.vertx.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.DeviceControlled;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.MediaType;

@Path("/product")
@Produces({MediaType.APPLICATION_JSON})
public class DeviceProduct extends RestResource {

    private final DeviceControlled controlled;

    public DeviceProduct(DeviceControlled controlled) {
        this.controlled = controlled;
    }

    @GET
    @Path("/health")
    @Operation(summary = "健康检查", tags = {"其他"}, responses = {
            @ApiResponse(responseCode = "200", description = "健康数据", content = @Content(schema = @Schema(implementation = Result.class))),
    })
    public void getHealth(
            @Suspended final AsyncResponse ar
    ) {
        JsonObject o = new JsonObject().put("hello", "I'm DeviceProduct");
        Future.succeededFuture(o).onComplete(x -> handle(x, ar));
    }

    @GET
    @Path("/v1/instance")
    @Operation(summary = "读取产品实例定义", tags = {"产品"}, responses = {
            @ApiResponse(responseCode = "200", description = "产品实例定义", content = @Content(schema = @Schema(implementation = Result.class))),
    })
    public void getInstance(
            @Suspended final AsyncResponse ar
    ) {
        Future.succeededFuture(DeviceInstanceCodec.encode(controlled)).onComplete(x -> handle(x, ar));
    }
}
