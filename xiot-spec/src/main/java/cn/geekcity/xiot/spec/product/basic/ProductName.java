package cn.geekcity.xiot.spec.product.basic;

import cn.geekcity.xiot.spec.name.LocalizedName;

import java.util.ArrayList;
import java.util.List;

public class ProductName {

    private LocalizedName original = new LocalizedName();
    private List<LocalizedName> candidate = new ArrayList<>();

    public LocalizedName original() {
        return original;
    }

    public void original(LocalizedName original) {
        this.original = original;
    }

    public List<LocalizedName> candidate() {
        return candidate;
    }

    public void candidate(List<LocalizedName> candidate) {
        this.candidate = candidate;
    }
}
