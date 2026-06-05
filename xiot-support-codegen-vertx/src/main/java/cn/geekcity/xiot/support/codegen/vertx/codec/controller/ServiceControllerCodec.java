package cn.geekcity.xiot.support.codegen.vertx.codec.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.ActionController;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.EventController;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.ServiceController;
import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;

import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.PropertyController;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

public class ServiceControllerCodec {

    private static ServiceController decode(JsonObject object) {
        int iid = object.getInteger(Spec.IID, -1);
        ServiceType type = ServiceType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<PropertyController<Object>> properties = PropertyControllerCodec.decode(object.getJsonArray(Spec.PROPERTIES));
        List<ActionController> actions = ActionControllerCodec.decode(object.getJsonArray(Spec.ACTIONS));
        List<EventController> events = EventControllerCodec.decode(object.getJsonArray(Spec.EVENTS));
        return new ServiceController(iid, type, description, properties, actions, events);
    }

    public static List<ServiceController> decode(JsonArray array) {
        List<ServiceController> services = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                services.add(decode(array.getJsonObject(i)));
            }
        }

        return services;
    }
}
