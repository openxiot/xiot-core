package cn.geekcity.xiot.device.web.product;

import cn.geekcity.xiot.resty.web.resource.openapi.resources.OpenapiResource;

import javax.ws.rs.Path;

@Path("/openapi-product.{type:json|yaml}")
public class DeviceProductOpenapiResource extends OpenapiResource {

    public DeviceProductOpenapiResource() {
        super(Metadata.class, DeviceProduct.class);
    }
}
