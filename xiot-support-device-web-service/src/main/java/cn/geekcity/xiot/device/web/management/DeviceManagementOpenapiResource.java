package cn.geekcity.xiot.device.web.management;

import cn.geekcity.xiot.resty.web.resource.openapi.resources.OpenapiResource;

import javax.ws.rs.Path;

@Path("/openapi-management.{type:json|yaml}")
public class DeviceManagementOpenapiResource extends OpenapiResource {

    public DeviceManagementOpenapiResource() {
        super(Metadata.class, DeviceManagement.class);
    }
}
