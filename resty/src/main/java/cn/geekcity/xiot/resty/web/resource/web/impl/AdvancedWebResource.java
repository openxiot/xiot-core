package cn.geekcity.xiot.resty.web.resource.web.impl;

import cn.geekcity.xiot.resty.web.resource.web.WebResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

/**
 * 高级WebResource，Angular工程编译后的web页面，需要AdvancedWebResource。
 */
@Path("/angular")
public class AdvancedWebResource implements WebResource {

    private static final String TAG = AdvancedWebResource.class.getSimpleName();
    private static final Logger logger = LoggerFactory.getLogger(TAG);
    private final String root;

    public AdvancedWebResource(String root) {
        this.root = root;
    }

    @GET
    @Path("/")
    @Operation(summary = "读取index.html", hidden = true, tags = {"file"}, responses = {@ApiResponse(description = "文件内容")})
    public Object getIndex() {
        return getFile("index.html");
    }

    @GET
    @Path("/{path:.*}")
    @Operation(summary = "读取文件", hidden = true, tags = {"file"}, responses = {@ApiResponse(description = "文件内容")})
    public Object getFile(
            @Parameter(description = "文件名", required = true) @PathParam("path") String path
    ) {
        String file = root.endsWith("/") ? root + path : root + "/" + path;

        logger.info(path + " => " + file);

        try {
            if (path.endsWith(".js")) {
                // 缺省情况下，js文件返回Content-Type: application/octet-stream，angular规范要求必须返回: text/javascript
                // https://angular.cn/guide/deployment#configuring-correct-mime-type-for-javascript-assets
                return Response.status(200).type("text/javascript").entity(getContentInResource(file)).build();
            } else if (path.endsWith(".svg")) {
                // svg文件返回Content-Type: image/avif，也需要修正
                return Response.status(200).type("image/svg+xml").entity(getContentInResource(file)).build();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(500).type(MediaType.TEXT_PLAIN).entity(e.getMessage()).build();
        }

        return getClass().getResourceAsStream(file);
    }

    // native环境下getContent会出异常
    // 非native环境: URLConnection实例化为sun.net.www.protocol.jar.JarURLConnection
    // native环境：URLConnection实例化为com.oracle.svm.core.jdk.resources.ResourceURLConnection
    protected Object getContentInResource(String file) throws IOException {
        URL url = getClass().getResource(file);
        if (url == null) {
            logger.info("getContentInResource error, file not found: " + file);
            throw new IOException("not found");
        }

        if (url.openConnection().getClass().getSimpleName().equals("JarURLConnection")) {
            return url.getContent();
        }

        return getBytesInResource(file);
    }

    protected byte[] getBytesInResource(String file) throws IOException {
        try (InputStream is = this.getClass().getResourceAsStream(file)) {
            assert is != null;
            byte[] bytes = new byte[is.available()];
            int size = is.read(bytes);
            return bytes;
        }
    }
}