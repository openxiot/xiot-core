package cn.geekcity.xiot.device.web.management;

import cn.geekcity.xiot.resty.web.resource.rest.RestResource;
import cn.geekcity.xiot.resty.web.result.Result;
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

@Path("/management")
@Produces({MediaType.APPLICATION_JSON})
public class DeviceManagement extends RestResource {

    private final DeviceControlled device;

    public DeviceManagement(DeviceControlled device) {
        this.device = device;
    }

    @GET
    @Path("/health")
    @Operation(summary = "健康检查", tags = {"其他"}, responses = {
            @ApiResponse(responseCode = "200", description = "健康数据", content = @Content(schema = @Schema(implementation = Result.class))),
    })
    public void getHealth(
            @Suspended final AsyncResponse ar
    ) {
        Future.succeededFuture(new JsonObject().put("hello", "I'm DeviceManagement!")).onComplete(x -> handle(x, ar));
    }
}
