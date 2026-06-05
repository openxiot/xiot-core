package cn.geekcity.xiot.spec.codec.fastjson.operation;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;

import java.util.List;
import java.util.Map;

public final class PropertyOperationCodec {

    private PropertyOperationCodec() {
    }

    public static class Get {
        public static final Query QUERY = new Query();
        public static final Result RESULT = new Result();

        public static class Query extends AbstractOperationCodec<PropertyOperation, String> {

            @Override
            public PropertyOperation decode(Object o) {
                if (! (o instanceof String)) {
                    return null;
                }

                return new PropertyOperation((String) o);
            }

            @Override
            public String encode(PropertyOperation p) {
                if (p.isError()) {
                    return null;
                }

                return p.pid().toString();
            }
        }

        public static class Result extends AbstractOperationCodec<PropertyOperation, JSONObject> {

            @Override
            public PropertyOperation decode(Object object) {
                JSONObject o;
                if (object instanceof JSONObject) {
                    o = (JSONObject) object;
                } else if (object instanceof Map) {
                    o = (JSONObject) JSONObject.toJSON(object);
                } else {
                    return null;
                }

                String pid = o.getString("pid");
                Object value = o.get("value");
                int status = FastJsonUtil.getIntWithDefault(o, "status", Status.COMPLETED);

                PropertyOperation p = new PropertyOperation(pid);
                p.status(status);

                if (p.isError()) {
                    p.description(o.getString("description"));
                } else {
                    if (value instanceof JSONArray) {
                        Map<Integer, Object> v = CombinationValueCodec.decode((JSONArray) value);
                        if (v != null) {
                            // 数组值，先按照组合属性取值
                            p.value(v);
                        } else {
                            // 不是组合属性值，则为属性列表值
                            p.value(ElementValueCodec.decode((JSONArray) value));
                        }
                    } else if (value instanceof JSONObject) {
                        p.argumentsCompact(true);
                        p.value(CombinationValueCodec.decode((JSONObject) value));
                    } else {
                        p.value(value);
                    }
                }

                return p;
            }

            @Override
            public JSONObject encode(PropertyOperation p) {
                JSONObject object = (new JSONObject()).fluentPut("pid", p.pid().toString());

                if (p.isError()) {
                    object.put("status", p.status());
                    object.put("description", p.description());
                } else {
                    if (p.value() instanceof List<?>) {
                        object.put("value", ElementValueCodec.encode((List<Object>) p.value()))  ;
                    } else if (p.value() instanceof Map<?, ?>) {
                        object.put("value", CombinationValueCodec.encode(p.argumentsCompact(), (Map<?, ?>) p.value()));
                    } else {
                        object.put("value", p.value());
                    }
                }

                return object;
            }
        }
    }

    public static class Set {
        public static final Query QUERY = new Query();
        public static final Result RESULT = new Result();

        public static class Query extends AbstractOperationCodec<PropertyOperation, JSONObject> {

            @Override
            public PropertyOperation decode(Object object) {
                JSONObject o;
                if (object instanceof JSONObject) {
                    o = (JSONObject) object;
                } else if (object instanceof Map) {
                    o = (JSONObject) JSONObject.toJSON(object);
                } else {
                    return null;
                }

                String pid = FastJsonUtil.getStringWithDefault(o, "pid", "");
                Object value = o.get("value");

                PropertyOperation p = new PropertyOperation(pid);

                if (value != null) {
                    if (value instanceof JSONArray) {
                        Map<Integer, Object> v = CombinationValueCodec.decode((JSONArray) value);
                        if (v != null) {
                            p.value(v);
                        } else {
                            p.value(ElementValueCodec.decode((JSONArray) value));
                        }
                    } else if (value instanceof JSONObject) {
                        p.argumentsCompact(true);
                        p.value(CombinationValueCodec.decode((JSONObject) value));
                    } else {
                        p.value(value);
                    }
                }

                return p;
            }

            @Override
            public JSONObject encode(PropertyOperation p) {
                if (p.isError()) {
                    return null;
                }

                JSONObject o = new JSONObject();
                o.put("pid", p.pid().toString());
                if (p.value() instanceof List<?>) {
                    o.put("value", ElementValueCodec.encode((List<Object>) p.value()))  ;
                } else if (p.value() instanceof Map<?, ?>) {
                    o.put("value", CombinationValueCodec.encode(p.argumentsCompact(), (Map<?, ?>) p.value()));
                } else {
                    o.put("value", p.value());
                }

                return o;
            }
        }

        public static class Result extends AbstractOperationCodec<PropertyOperation, JSONObject> {

            @Override
            public PropertyOperation decode(Object object) {
                JSONObject o;
                if (object instanceof JSONObject) {
                    o = (JSONObject) object;
                } else if (object instanceof Map) {
                    o = (JSONObject) JSONObject.toJSON(object);
                } else {
                    return null;
                }
                String pid = FastJsonUtil.getStringWithDefault(o, "pid", "");
                int status = FastJsonUtil.getIntWithDefault(o, "status", Status.COMPLETED);

                PropertyOperation p = new PropertyOperation(pid);
                p.status(status);

                if (! p.isCompleted()) {
                    p.description(FastJsonUtil.getStringWithDefault(o, "description", ""));
                }

                return p;
            }

            @Override
            public JSONObject encode(PropertyOperation p) {
                JSONObject object = new JSONObject();

                object.put("pid", p.pid().toString());
                object.put("status", p.status());

                if (! p.isCompleted()) {
                    object.put("description", p.description());
                }

                return object;
            }
        }
    }

    public static class Notify {
        public static final Query QUERY = new Query();
        public static final Result RESULT = new Result();

        public static class Query extends AbstractOperationCodec<PropertyOperation, JSONObject> {

            @Override
            public PropertyOperation decode(Object object) {
                JSONObject o;
                if (object instanceof JSONObject) {
                    o = (JSONObject) object;
                } else if (object instanceof Map) {
                    o = (JSONObject) JSONObject.toJSON(object);
                } else {
                    return null;
                }
                String pid = FastJsonUtil.getStringWithDefault(o, "pid", "");
                Object value = o.get("value");
                int status = FastJsonUtil.getIntWithDefault(o, "status", 0);
                String description = FastJsonUtil.getStringWithDefault(o, "description", "");

                PropertyOperation p = new PropertyOperation(pid);
                p.status(status);
                p.description(description);

                if (value != null) {
                    if (value instanceof JSONArray) {
                        Map<Integer, Object> v = CombinationValueCodec.decode((JSONArray) value);
                        if (v != null) {
                            p.value(v);
                        } else {
                            p.value(ElementValueCodec.decode((JSONArray) value));
                        }
                    } else if (value instanceof JSONObject) {
                        p.argumentsCompact(true);
                        p.value(CombinationValueCodec.decode((JSONObject) value));
                    } else {
                        p.value(value);
                    }
                }

                return p;
            }

            @Override
            public JSONObject encode(PropertyOperation p) {

                JSONObject o = new JSONObject();
                o.put("pid", p.pid().toString());

                if (!p.isCompleted()) {
                    o.put("status", p.status());
                    o.put("description", p.description());
                }

                if (p.value() != null) {
                    if (p.value() instanceof List<?>) {
                        o.put("value", ElementValueCodec.encode((List<Object>) p.value()))  ;
                    } else if (p.value() instanceof Map<?, ?>) {
                        o.put("value", CombinationValueCodec.encode(p.argumentsCompact(), (Map<?, ?>) p.value()));
                    } else {
                        o.put("value", p.value());
                    }
                }

                return o;
            }
        }

        public static class Result extends AbstractOperationCodec<PropertyOperation, JSONObject> {

            @Override
            public PropertyOperation decode(Object object) {
                JSONObject o;
                if (object instanceof JSONObject) {
                    o = (JSONObject) object;
                } else if (object instanceof Map) {
                    o = (JSONObject) JSONObject.toJSON(object);
                } else {
                    return null;
                }
                String pid = FastJsonUtil.getStringWithDefault(o, "pid", "");
                int status = FastJsonUtil.getIntWithDefault(o, "status", 0);

                PropertyOperation p = new PropertyOperation(pid);
                p.status(status);

                if (p.isError()) {
                    p.description(FastJsonUtil.getStringWithDefault(o, "description", ""));
                }

                return p;
            }

            @Override
            public JSONObject encode(PropertyOperation p) {
                JSONObject o = new JSONObject();
                o.put("pid", p.pid().toString());
                o.put("status", p.status());

                if (p.isError()) {
                    o.put("description", p.description());
                }

                return o ;
            }
        }
    }
}
