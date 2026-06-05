package cn.geekcity.xiot.resty.web.resource.openapi.scanner;

import io.swagger.v3.oas.integration.api.OpenAPIConfiguration;
import io.swagger.v3.oas.integration.api.OpenApiScanner;

import java.util.*;
import java.util.stream.Collectors;

public class OpenApiScannerImpl implements OpenApiScanner {

    private final Set<Class<?>> classes;

    public OpenApiScannerImpl(Class<?> ...classes) {
        this.classes = Arrays.stream(classes).collect(Collectors.toSet());
    }

    public OpenApiScannerImpl(Set<Class<?>> classes) {
        this.classes = classes;
    }

    @Override
    public void setConfiguration(OpenAPIConfiguration openApiConfiguration) {
    }

    @Override
    public Set<Class<?>> classes() {
        return classes;
    }

    @Override
    public Map<String, Object> resources() {
        return new HashMap<>();
    }
}
