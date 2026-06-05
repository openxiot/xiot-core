package cn.geekcity.xiot.resty.web.resource.web.impl;

import cn.geekcity.xiot.resty.web.resource.web.WebResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Response;
import java.io.InputStream;

/**
 * 简单的Web资源，如openapi的静态Web页面，可以使用NormalWebResource。
 */
@Path("/web")
public class NormalWebResource implements WebResource {

    private final String root;

    public NormalWebResource(String webroot) {
        this.root = webroot;
    }

    @GET
    @Path("/")
    @Operation(summary = "读取index.html", hidden = true, tags = {"file"}, responses = {@ApiResponse(description = "文件内容")})
    public Response getIndex() {
        return Response.status(Response.Status.FOUND).header("location", "/api/index.html").build();
    }

    @GET
    @Path("/{path:.*}")
    @Operation(summary = "读取文件", hidden = true, tags = {"file"}, responses = {@ApiResponse(description = "文件内容")})
    public InputStream getFile(
            @Parameter(description = "文件名", required = true) @PathParam("path") String path
    ) {
        String file = root.endsWith("/") ? root + path : root + "/" + path;
        return getClass().getResourceAsStream(file);
    }
}