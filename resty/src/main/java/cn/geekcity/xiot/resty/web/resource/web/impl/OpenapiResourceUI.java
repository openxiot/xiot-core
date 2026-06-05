package cn.geekcity.xiot.resty.web.resource.web.impl;

import javax.ws.rs.Path;

@Path("/api")
public class OpenapiResourceUI extends NormalWebResource {

    public static final String DEFAULT_WEBROOT = "/openapi/ui";

    public OpenapiResourceUI() {
        super(DEFAULT_WEBROOT);
    }

    public OpenapiResourceUI(String webroot) {
        super(webroot);
    }
}
