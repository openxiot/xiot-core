package cn.geekcity.xiot.resty.example.web.resource;

import cn.geekcity.xiot.resty.web.resource.web.impl.AdvancedWebResource;

import javax.ws.rs.Path;

@Path("/admin")
public class ExampleUI extends AdvancedWebResource {

    private static final String ROOT = "/webroot";

    public ExampleUI() {
        super(ROOT);
    }
}