package cn.geekcity.xiot.spec.rule.condition.operator.logical;

import java.util.List;

public class LogicalOR implements Logical {

    public boolean check(List<Boolean> values) {
        return values.contains(true);
    }
}