package cn.geekcity.xiot.spec.product.resource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductResource {

    private String productId;
    private String name;
    private Map<String, String> description = new HashMap<>();
    private Map<String, Object> extra = new HashMap<>();
    private List<ResourceVersion> versions = new ArrayList<>();

    public String productId() {
        return productId;
    }

    public ProductResource productId(String productId) {
        this.productId = productId;
        return this;
    }

    public String name() {
        return name;
    }

    public ProductResource name(String name) {
        this.name = name;
        return this;
    }

    public Map<String, String> description() {
        return description;
    }

    public ProductResource description(Map<String, String> description) {
        this.description = description;
        return this;
    }

    public Map<String, Object> extra() {
        return extra;
    }

    public ProductResource extra(Map<String, Object> extra) {
        this.extra = extra;
        return this;
    }

    public List<ResourceVersion> versions() {
        return versions;
    }

    public ProductResource versions(List<ResourceVersion> versions) {
        this.versions = versions;
        return this;
    }
}
