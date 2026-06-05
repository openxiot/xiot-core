package cn.geekcity.xiot.device.xcp.controller;

import cn.geekcity.xiot.spec.codec.vertx.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.intent.OperationIntent;
import cn.geekcity.xiot.spec.intent.OperationIntentHelper;
import cn.geekcity.xiot.spec.intent.OperationIntentType;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.shadow.DeviceShadow;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.DeviceControlled;
import cn.geekcity.xiot.utils.future.FutureMerger;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.XcpControllerHandler;
import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class DeviceControllerHandler implements XcpControllerHandler {

    private final DeviceControlled device;

    public DeviceControllerHandler(DeviceControlled device) {
        this.device = device;
    }

    @Override
    public Future<JsonObject> getHealth() {
        return Future.succeededFuture(new JsonObject().put("Hi", "I'm DeviceControllerHandler"));
    }

    @Override
    public Future<Device> getRoot() {
        return Future.succeededFuture(new Device(device.did(), device.summary()));
    }

    @Override
    public Future<Collection<Device>> getDevices() {
        return Future.succeededFuture(Collections.singletonList(new Device(device.did(), device.summary())));
    }

    @Override
    public Future<Device> getDevice(String did) {
        if (did.equals(device.did())) {
            return Future.succeededFuture(new Device(device.did(), device.summary()));
        } else {
            return Future.failedFuture("did not found: " + did);
        }
    }

    @Override
    public Future<JsonObject> getInstance(String type) {
        if (type.equals(device.type().toString())) {
            return Future.succeededFuture(DeviceInstanceCodec.encode(device));
        } else {
            return Future.failedFuture("Not Found");
        }
    }

    @Override
    public Future<DeviceShadow> getShadow(String did) {
        if (did.equals(device.did())) {
            return Future.succeededFuture(new DeviceShadow(did, device.getShadow()));
        } else {
            return Future.failedFuture("did not found: " + did);
        }
    }

    @Override
    public Future<List<DeviceShadow>> getShadows(List<String> deviceIds) {
        List<DeviceShadow> list = new ArrayList<>();

        for (String did : deviceIds) {
            if (did.equals(device.did())) {
                list.add(new DeviceShadow(did, device.getShadow()));
            }
        }

        return Future.succeededFuture(list);
    }

    @Override
    public Future<PropertyOperation> getProperty(PropertyOperation property) {
        OperationIntent<PropertyOperation> intent = new OperationIntent<>(property.did(), OperationIntentType.GET_PROPERTIES);
        intent.operations().add(property);
        return device.execute(intent)
                .map(x -> intent.operations().get(0));
    }

    @Override
    public Future<PropertyOperation> setProperty(PropertyOperation property) {
        OperationIntent<PropertyOperation> intent = new OperationIntent<>(property.did(), OperationIntentType.SET_PROPERTIES);
        intent.operations().add(property);
        return device.execute(intent)
                .map(x -> intent.operations().get(0));
    }

    @Override
    public Future<ActionOperation> invokeAction(ActionOperation action) {
        OperationIntent<ActionOperation> intent = new OperationIntent<>(action.did(), OperationIntentType.INVOKE_ACTIONS);
        intent.operations().add(action);
        return device.execute(intent)
                .map(x -> intent.operations().get(0));
    }

    @Override
    public Future<Collection<PropertyOperation>> getProperties(List<PropertyOperation> properties) {
        Collection<OperationIntent<PropertyOperation>> intents = OperationIntentHelper.from(properties, OperationIntentType.GET_PROPERTIES);
        List<Future<OperationIntent<PropertyOperation>>> futures = intents.stream().map(device::execute).collect(Collectors.toList());
        return FutureMerger.merge(futures).map(OperationIntentHelper::to);
    }

    @Override
    public Future<Collection<PropertyOperation>> setProperties(List<PropertyOperation> properties) {
        Collection<OperationIntent<PropertyOperation>> intents = OperationIntentHelper.from(properties, OperationIntentType.SET_PROPERTIES);
        List<Future<OperationIntent<PropertyOperation>>> futures = intents.stream().map(device::execute).collect(Collectors.toList());
        return FutureMerger.merge(futures).map(OperationIntentHelper::to);
    }

    @Override
    public Future<Collection<ActionOperation>> invokeActions(List<ActionOperation> actions) {
        Collection<OperationIntent<ActionOperation>> intents = OperationIntentHelper.from(actions, OperationIntentType.INVOKE_ACTIONS);
        List<Future<OperationIntent<ActionOperation>>> futures = intents.stream().map(device::execute).collect(Collectors.toList());
        return FutureMerger.merge(futures).map(OperationIntentHelper::to);
    }
}
