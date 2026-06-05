package cn.geekcity.xiot.resty.web.filter;

import org.jboss.resteasy.plugins.interceptors.CorsFilter;
import org.jboss.resteasy.spi.CorsHeaders;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.ext.Provider;
import java.util.Arrays;
import java.util.List;

@Provider
public class RestCorsFilter extends CorsFilter {

    public RestCorsFilter() {
        super.setAllowedMethods(_allowedMethods());
        super.setAllowedHeaders(_allowedHeaders());
        super.getAllowedOrigins().add("*");
    }

    @Override
    public void filter(
            ContainerRequestContext requestContext,
            ContainerResponseContext responseContext
    ) {
        MultivaluedMap<String, String> x = requestContext.getHeaders();
        MultivaluedMap<String, Object> headers = responseContext.getHeaders();

        if (HttpMethod.OPTIONS.equals(requestContext.getMethod())) {
            List<String> originValues = x.get(CorsHeaders.ORIGIN);
            List<String> methodValues = x.get(CorsHeaders.ACCESS_CONTROL_REQUEST_METHOD);
            List<String> headerValues = x.get(CorsHeaders.ACCESS_CONTROL_REQUEST_HEADERS);

            headers.add(CorsHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, String.join(",", originValues));
            headers.add(CorsHeaders.ACCESS_CONTROL_ALLOW_METHODS, String.join(",", methodValues));
            headers.add(CorsHeaders.ACCESS_CONTROL_ALLOW_HEADERS, String.join(",", headerValues));
            headers.add(CorsHeaders.ACCESS_CONTROL_MAX_AGE, "86400");

            responseContext.setStatus(200);
        } else {
            String origin = x.getFirst(CorsHeaders.ORIGIN);
            if (origin != null) {
                headers.add(CorsHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origin);
            }

            headers.add(CorsHeaders.ACCESS_CONTROL_ALLOW_METHODS, requestContext.getMethod());
        }
    }


    private String _allowedMethods() {
        List<String> values = Arrays.asList(
                HttpMethod.OPTIONS,
                HttpMethod.POST,
                HttpMethod.DELETE,
                HttpMethod.PUT,
                HttpMethod.GET,
                HttpMethod.PATCH,
                HttpMethod.HEAD
        );

        return String.join(",", values);
    }

    private String _allowedHeaders() {
        List<String> values = Arrays.asList(
                CorsHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                CorsHeaders.ACCESS_CONTROL_ALLOW_HEADERS,
                CorsHeaders.ACCESS_CONTROL_REQUEST_METHOD,
                CorsHeaders.ACCESS_CONTROL_REQUEST_HEADERS
        );

        return String.join(",", values);
    }
}
