package cn.geekcity.xiot.support.codegen.vertx.typedef.controller;

import java.util.List;
import java.util.Map;

import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.operator.ActionInvokerWrapper;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Argument;

public class ActionController extends Action {

    private ActionInvokerWrapper invoker;

    public ActionController(int iid, ActionType type) {
        super(iid, type);
    }

    public ActionController(int iid, ActionType type, Map<String, String> description, List<Argument> in, List<Argument> out) {
        super(iid, type, description, in, out);
    }

    public void invoker(ActionInvokerWrapper invoker) {
        this.invoker = invoker;
    }

    protected ActionInvokerWrapper invoker() {
        return invoker;
    }
}
