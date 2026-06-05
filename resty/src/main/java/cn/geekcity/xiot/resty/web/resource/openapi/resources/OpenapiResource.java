package cn.geekcity.xiot.resty.web.resource.openapi.resources;

import io.swagger.v3.oas.annotations.Operation;

import javax.servlet.ServletConfig;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.*;
import java.util.Set;

@Path("/openapi.{type:json|yaml}")
public class OpenapiResource extends AbstractOpenapiResource {

    @Context
    ServletConfig config;

    @Context
    Application app;

    public OpenapiResource(Class<?> ...classes) {
        super(classes);
    }

    public OpenapiResource(Set<Class<?>> classes) {
        super(classes);
    }

    @GET
    @Produces({MediaType.APPLICATION_JSON, "application/yaml"})
    @Operation(hidden = true)
    public Response getOpenApi(
            @Context HttpHeaders headers,
            @Context UriInfo uriInfo,
            @PathParam("type") String type
    ) throws Exception {
        return super.getOpenApi(headers, config, app, uriInfo, type);
    }
}
