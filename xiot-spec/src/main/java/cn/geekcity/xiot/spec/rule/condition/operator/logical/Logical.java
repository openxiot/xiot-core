package cn.geekcity.xiot.spec.rule.condition.operator.logical;

import java.util.List;

public interface Logical {

    boolean check(List<Boolean> values);
}
