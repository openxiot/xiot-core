package cn.geekcity.xiot.device.web;

import cn.geekcity.xiot.device.web.root.DeviceRoot;
import cn.geekcity.xiot.device.web.management.DeviceManagement;
import cn.geekcity.xiot.device.web.management.DeviceManagementOpenapiResource;
import cn.geekcity.xiot.device.web.operation.DeviceOperation;
import cn.geekcity.xiot.device.web.operation.DeviceOperationOpenapiResource;
import cn.geekcity.xiot.device.web.product.DeviceProduct;
import cn.geekcity.xiot.device.web.product.DeviceProductOpenapiResource;
import cn.geekcity.xiot.resty.backend.Backend;
import cn.geekcity.xiot.resty.web.RestApplication;
import cn.geekcity.xiot.resty.web.resource.web.impl.OpenapiResourceUI;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.DeviceControlled;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpServer;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class DeviceWebVerticle extends RestApplication {

    private final DeviceControlled device;
    private final OpenapiResourceUI ui;

    public DeviceWebVerticle(DeviceControlled device) {
        this(device, new OpenapiResourceUI("/device/openapi/ui"));
    }

    public DeviceWebVerticle(DeviceControlled device, OpenapiResourceUI ui) {
        super("device");
        this.device = device;
        this.ui = ui;
    }

    @Override
    protected Backend backend() {
        return null;
    }

    @Override
    protected List<Object> resources(Vertx vertx, HttpServer server, JsonObject config) {
        List<Object> list = new ArrayList<>();
        list.add(new DeviceRoot());
        list.add(new DeviceManagement(device));
        list.add(new DeviceOperation(device));
        list.add(new DeviceProduct(device));
        list.add(new DeviceManagementOpenapiResource());
        list.add(new DeviceOperationOpenapiResource());
        list.add(new DeviceProductOpenapiResource());
        list.add(ui);
        return list;
    }
}
