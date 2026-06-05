package cn.geekcity.xiot.device.web.root;

import cn.geekcity.xiot.resty.web.resource.web.impl.NormalWebResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.core.Response;

@Path("/")
public class DeviceRoot extends NormalWebResource {

    public DeviceRoot() {
        super("/device/openapi/ui");
    }

    @GET
    @Path("/")
    @Operation(summary = "读取API文档", hidden = true, tags = {"API"}, responses = {@ApiResponse(description = "文件内容")})
    public Response getIndex() {
        return Response.status(Response.Status.FOUND).header("location", "/api/index.html").build();
    }
}
