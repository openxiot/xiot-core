package cn.geekcity.xiot.spec.codec.fastjson.rule.parser;

import cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.RuleContentJsonParser;
import cn.geekcity.xiot.spec.rule.RuleContent;
import cn.geekcity.xiot.spec.rule.RuleFormat;
import cn.geekcity.xiot.spec.rule.parser.rdl.RuleContentRdlParser;
import com.alibaba.fastjson.JSONObject;

public class RuleContentHelper {

    private static final RuleContentJsonParser json = new RuleContentJsonParser();
    private static final RuleContentRdlParser rdl = new RuleContentRdlParser();

    public static RuleContent decode(RuleFormat format, Object value) {
        if (format == RuleFormat.RDL && value instanceof String) {
            return rdl.parse((String) value);
        }

        if (format == RuleFormat.JSON && value instanceof JSONObject) {
            return json.decode((JSONObject) value);
        }

        throw new IllegalArgumentException("format: " + format + " not matched: " + value.getClass().getSimpleName());
    }

    public static Object encode(RuleFormat format, RuleContent content) {
        if (format == RuleFormat.RDL) {
            return content.toString();
        }

        if (format == RuleFormat.JSON) {
            return json.encode(content);
        }

        throw new IllegalArgumentException("format not supported: " + format);
    }
}
