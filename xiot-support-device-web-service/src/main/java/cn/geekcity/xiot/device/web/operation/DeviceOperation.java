package cn.geekcity.xiot.device.web.operation;

import cn.geekcity.xiot.resty.web.resource.rest.RestResource;
import cn.geekcity.xiot.resty.web.result.Result;
import cn.geekcity.xiot.spec.codec.vertx.device.DeviceCodec;
import cn.geekcity.xiot.spec.codec.vertx.operation.ActionOperationCodec;
import cn.geekcity.xiot.spec.codec.vertx.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.codec.vertx.shadow.DeviceShadowCodec;
import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.intent.OperationIntent;
import cn.geekcity.xiot.spec.intent.OperationIntentHelper;
import cn.geekcity.xiot.spec.intent.OperationIntentType;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.DeviceControlled;
import cn.geekcity.xiot.utils.future.FutureMerger;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.vertx.core.Future;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import javax.ws.rs.*;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.MediaType;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Path("/operation")
@Produces({MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_JSON})
public class DeviceOperation extends RestResource {

    private final DeviceControlled device;

    public DeviceOperation(DeviceControlled device) {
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
        JsonObject o = new JsonObject().put("hello", "I'm DeviceOperation");
        Future.succeededFuture(o).onComplete(x -> handle(x, ar));
    }

    @GET
    @Path("/v1/device")
    @Operation(summary = "读取设备", tags = {"设备操作"}, responses = {
            @ApiResponse(responseCode = "200", description = "设备摘要", content = @Content(schema = @Schema(implementation = Result.class))),
    })
    public void getDevice(
            @Suspended final AsyncResponse ar
    ) {
        Future.succeededFuture(new Device(device.did(), device.summary())).map(DeviceCodec::encode).onComplete(x -> handle(x, ar));
    }

    @GET
    @Path("/v1/shadow")
    @Operation(summary = "读取多个设备的影子", tags = {"设备操作"}, responses = {
            @ApiResponse(responseCode = "200", description = "健康数据", content = @Content(schema = @Schema(implementation = Result.class))),
    })
    public void getShadow(
            @Suspended final AsyncResponse ar
    ) {
       device.getShadow().map(DeviceShadowCodec::encode).onComplete(x -> handle(x, ar));
    }

    @GET
    @Path("/v1/properties")
    @Operation(summary = "读属性", tags = {"设备操作"}, responses = {
            @ApiResponse(responseCode = "200", description = "操作结果", content = @Content(schema = @Schema(implementation = Result.class))),
    })
    public void getProperties(
            @Suspended final AsyncResponse ar,
            @Parameter(description = "待读的属性列表", required = true) @QueryParam("pid") List<String> properties
    ) {
        logger.info("getProperties: " + String.join(",", properties));
        List<PropertyOperation> list = properties.stream().map(PropertyOperation::new).collect(Collectors.toList());
        Collection<OperationIntent<PropertyOperation>> intents = OperationIntentHelper.from(list, OperationIntentType.GET_PROPERTIES);
        List<Future<OperationIntent<PropertyOperation>>> futures = intents.stream().map(device::execute).collect(Collectors.toList());
        FutureMerger.merge(futures).map(OperationIntentHelper::to).map(PropertyOperationCodec.Get.RESULT::encode).onComplete(x -> handle(x, ar));
    }


    @PUT
    @Path("/v1/properties")
    @Operation(summary = "写属性", tags = {"设备操作"}, responses = {
            @ApiResponse(responseCode = "200", description = "操作结果", content = @Content(schema = @Schema(implementation = Result.class))),
    })
    public void setProperties(
            @Suspended final AsyncResponse ar,
            @Parameter(description = "待写的属性列表", required = true) List<?> properties
    ) {
        JsonArray array = new JsonArray(properties);
        logger.info("setProperties: " + array);
        List<PropertyOperation> list = PropertyOperationCodec.Set.QUERY.decode(array);
        Collection<OperationIntent<PropertyOperation>> intents = OperationIntentHelper.from(list, OperationIntentType.SET_PROPERTIES);
        List<Future<OperationIntent<PropertyOperation>>> futures = intents.stream().map(device::execute).collect(Collectors.toList());
        FutureMerger.merge(futures).map(OperationIntentHelper::to).map(PropertyOperationCodec.Set.RESULT::encode).onComplete(x -> handle(x, ar));
    }

    @PUT
    @Path("/v1/actions")
    @Operation(summary = "执行方法", tags = {"设备操作"}, responses = {
            @ApiResponse(responseCode = "200", description = "操作结果", content = @Content(schema = @Schema(implementation = Result.class))),
    })
    public void invokeActions(
            @Suspended final AsyncResponse ar,
            @Parameter(description = "待执行的方法列表", required = true) List<?> actions
    ) {
        JsonArray array = new JsonArray(actions);
        logger.info("invokeActions: " + array);
        List<ActionOperation> list = ActionOperationCodec.QUERY.decode(array);
        Collection<OperationIntent<ActionOperation>> intents = OperationIntentHelper.from(list, OperationIntentType.INVOKE_ACTIONS);
        List<Future<OperationIntent<ActionOperation>>> futures = intents.stream().map(device::execute).collect(Collectors.toList());
        FutureMerger.merge(futures).map(OperationIntentHelper::to).map(ActionOperationCodec.RESULT::encode).onComplete(x -> handle(x, ar));
    }
}
