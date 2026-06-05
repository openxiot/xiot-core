package cn.geekcity.xiot.spec.product.resource;

public class ProductResourceVersion extends ResourceVersion {

    private String productId;
    private String name;

    public ProductResourceVersion() {
    }

    public ProductResourceVersion(String productId, String name, ResourceVersion x) {
        super(x);
        this.productId = productId;
        this.name = name;
    }

    public ProductResourceVersion(ResourceVersion x) {
        super(x);
    }

    public String productId() {
        return productId;
    }

    public ProductResourceVersion productId(String productId) {
        this.productId = productId;
        return this;
    }

    public String name() {
        return name;
    }

    public ProductResourceVersion name(String name) {
        this.name = name;
        return this;
    }
}
