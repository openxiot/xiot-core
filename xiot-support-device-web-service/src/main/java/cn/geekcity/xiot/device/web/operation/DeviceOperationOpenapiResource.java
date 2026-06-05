package cn.geekcity.xiot.device.web.operation;

import cn.geekcity.xiot.resty.web.resource.openapi.resources.OpenapiResource;

import javax.ws.rs.Path;

@Path("/openapi-operation.{type:json|yaml}")
public class DeviceOperationOpenapiResource extends OpenapiResource {

    public DeviceOperationOpenapiResource() {
        super(Metadata.class, DeviceOperation.class);
    }
}
