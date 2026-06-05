package cn.geekcity.xiot.resty.example.web.resource;

import cn.geekcity.xiot.resty.web.resource.web.impl.AdvancedWebResource;

import javax.ws.rs.Path;

@Path("/demo")
public class DemoUI extends AdvancedWebResource {

    private static final String ROOT = "/demo";

    public DemoUI() {
        super(ROOT);
    }
}