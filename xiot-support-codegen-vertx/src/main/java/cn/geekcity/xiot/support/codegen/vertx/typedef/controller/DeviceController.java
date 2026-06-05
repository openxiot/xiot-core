package cn.geekcity.xiot.support.codegen.vertx.typedef.controller;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.spec.where.Somewhere;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.operator.ActionInvokerWrapper;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.operator.PropertySetterWrapper;
import io.vertx.core.Future;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class DeviceController<T> extends DeviceInstance {

    private String did;
    private SummaryController summary;
    private SomewhereController somewhere;
    private T additional;

    public DeviceController(Urn type) {
        super(type);
    }

    public DeviceController(Urn type, Map<String, String> description, List<ServiceController> services) {
        super(type, description, null);
        for (ServiceController service : services) {
            this.services().put(service.iid(), service);
        }
    }

    public String did() {
        return this.did;
    }

    public SummaryController summary() {
        return summary;
    }

    public SomewhereController somewhere() {
        return somewhere;
    }

    public void did(String did) {
        this.did = did;
    }

    public void summary(Summary summary) {
        this.summary = new SummaryController(summary);
    }

    public void somewhere(Somewhere somewhere) {
        this.somewhere = new SomewhereController(somewhere);
    }

    public T additional() {
        return additional;
    }

    public void additional(T additional) {
        this.additional = additional;
    }

    public boolean handleSummaryChanged(Summary summary) {
        return this.summary.update(summary);
    }

    public boolean handleSomewhereChanged(Somewhere somewhere) {
        return this.somewhere.update(somewhere);
    }

    public void handlePropertyChanged(List<PropertyOperation> list) throws IotError {
        for (PropertyOperation o : list) {
            this.handlePropertyChanged(o);
        }
    }

    public void handlePropertyChanged(PropertyOperation o) throws IotError {
        ServiceController service = (ServiceController) services().get(o.siid());
        if (service != null) {
            service.handlePropertyChanged(o);
        } else {
            throw new IotError(Status.SERVICE_NOT_FOUND, "handlePropertyChanged, service not found: " + o.siid());
        }
    }

    public void handleEventOccurred(EventOperation e) {
        ServiceController service = (ServiceController) services().get(e.siid());
        if (service != null) {
            service.handleEventOccurred(e);
        } else {
            throw new IllegalArgumentException("handleEventOccurred, service not found: " + e.siid());
        }
    }

    public void setOperator(
            Function<PropertyOperation, Future<PropertyOperation>> setter,
            Function<ActionOperation, Future<ActionOperation>> invoker
    ) {
        services().forEach((siid, service) -> {
            PropertySetterWrapper setterWrapper = new PropertySetterWrapper(did, siid, setter);
            ActionInvokerWrapper invokerWrapper = new ActionInvokerWrapper(did, siid, invoker);
            service.properties().forEach((piid, property) -> ((PropertyController<?>) property).setter(setterWrapper));
            service.actions().forEach((aiid, action) -> ((ActionController) action).invoker(invokerWrapper));
        });
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        DeviceController<?> deviceController = (DeviceController<?>) o;
        return did.equals(deviceController.did);
    }

    @Override
    public int hashCode() {
        return Objects.hash(did);
    }
}
