package cn.geekcity.xiot.spec.image;

import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.instance.Action;
import cn.geekcity.xiot.spec.instance.Argument;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import cn.geekcity.xiot.spec.status.Status;

import java.util.*;

public class ActionImage extends Action {

    public ActionImage(int iid, ActionType type) {
        super(iid, type);
    }

    public ActionImage(int iid, ActionType type, Map<String, String> description, List<Argument> in, List<Argument> out) {
        super(iid, type, description, in, out);
    }

    public void tryInvoke(ActionOperation o, Map<Integer, Property<?>> properties) {
        o.status(Status.COMPLETED);

        for (Argument spec : this.in().values()) {
            ArgumentOperation arg = o.in().get(spec.piid());

            //参数为空时，视规范定义判断是否报错
            if (arg == null) {
                if (spec.minRepeat() > 0) {
                    o.status(Status.ACTION_IN_ERROR);
                    o.description("action in is null !");
                    break;
                } else {
                    continue;
                }
            }

            if (arg.values().size() > spec.maxRepeat()) {
                o.status(Status.ACTION_IN_ERROR);
                o.description("action in.size() > maxRepeat !");
                break;
            }

            Property<?> property = properties.get(spec.piid());
            if (! property.trySetValues(arg.values())) {
                o.status(Status.ACTION_IN_VALUE_INVALID);
                o.description("action in value invalid, piid: " + spec.piid());
                break;
            }
        }
    }
}