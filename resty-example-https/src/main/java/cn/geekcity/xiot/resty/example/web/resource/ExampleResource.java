package cn.geekcity.xiot.resty.example.web.resource;

import cn.geekcity.xiot.resty.example.service.ExampleService;
import cn.geekcity.xiot.resty.web.resource.rest.RestResource;
import cn.geekcity.xiot.resty.web.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import javax.ws.rs.*;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/console")
@Produces({MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_JSON})
public class ExampleResource extends RestResource {

    private final ExampleService service;

    public ExampleResource(ExampleService service) {
        this.service = service;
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
        service.getPlatforms().onComplete(x -> handle(x, ar));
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
