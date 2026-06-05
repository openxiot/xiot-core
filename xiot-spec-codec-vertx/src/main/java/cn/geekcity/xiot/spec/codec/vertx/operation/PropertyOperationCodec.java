package cn.geekcity.xiot.spec.codec.vertx.operation;

import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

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
                if (!(o instanceof String)) {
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

        public static class Result extends AbstractOperationCodec<PropertyOperation, JsonObject> {

            @Override
            public PropertyOperation decode(Object o) {
                if (!(o instanceof JsonObject)) {
                    return null;
                }

                JsonObject object = (JsonObject) o;

                String pid = object.getString("pid");
                Object value = object.getValue("value", null);
                int status = object.getInteger("status", Status.COMPLETED);

                PropertyOperation p = new PropertyOperation(pid);
                p.status(status);

                if (p.isError()) {
                    p.description(object.getString("description", ""));
                } else {
                    if (value instanceof JsonArray) {
                        Map<Integer, Object> v = CombinationValueCodec.decode((JsonArray) value);
                        if (v != null) {
                            // 数组值，先按照组合属性取值
                            p.value(v);
                        } else {
                            // 不是组合属性值，则为属性列表值
                            p.value(ElementValueCodec.decode((JsonArray) value));
                        }
                    } else if (value instanceof JsonObject) {
                        p.argumentsCompact(true);
                        p.value(CombinationValueCodec.decode((JsonObject) value));
                    } else {
                        p.value(value);
                    }
                }

                return p;
            }

            @Override
            public JsonObject encode(PropertyOperation p) {
                JsonObject object = new JsonObject().put("pid", p.pid().toString());

                if (p.isError()) {
                    object.put("status", p.status());
                    object.put("description", p.description());
                } else {
                    if (p.value() instanceof List<?>) {
                        object.put("value", ElementValueCodec.encode((List<?>) p.value()))  ;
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

        public static class Query extends AbstractOperationCodec<PropertyOperation, JsonObject> {

            @Override
            public PropertyOperation decode(Object o) {
                if (!(o instanceof JsonObject)) {
                    return null;
                }

                JsonObject object = (JsonObject) o;
                String pid = object.getString("pid");
                Object value = object.getValue("value", null);

                PropertyOperation p = new PropertyOperation(pid);
                if (value instanceof JsonArray) {
                    Map<Integer, Object> v = CombinationValueCodec.decode((JsonArray) value);
                    if (v != null) {
                        p.value(v);
                    } else {
                        p.value(ElementValueCodec.decode((JsonArray) value));
                    }
                } else if (value instanceof JsonObject) {
                    p.argumentsCompact(true);
                    p.value(CombinationValueCodec.decode((JsonObject) value));
                } else {
                    p.value(value);
                }

                return p;
            }

            @Override
            public JsonObject encode(PropertyOperation p) {
                if (p.isError()) {
                    return null;
                }

                JsonObject o = new JsonObject().put("pid", p.pid().toString());
                if (p.value() instanceof List<?>) {
                    o.put("value", ElementValueCodec.encode((List<?>) p.value()))  ;
                } else if (p.value() instanceof Map<?, ?>) {
                    o.put("value", CombinationValueCodec.encode(p.argumentsCompact(), (Map<?, ?>) p.value()));
                } else {
                    o.put("value", p.value());
                }

                return o;
            }
        }

        public static class Result extends AbstractOperationCodec<PropertyOperation, JsonObject> {

            @Override
            public PropertyOperation decode(Object o) {
                if (!(o instanceof JsonObject)) {
                    return null;
                }

                JsonObject object = (JsonObject) o;

                String pid = object.getString("pid", "");
                int status = object.getInteger("status", 0);

                PropertyOperation p = new PropertyOperation(pid);
                p.status(status);

                if (!p.isCompleted()) {
                    p.description(object.getString("description", ""));
                }

                return p;
            }

            @Override
            public JsonObject encode(PropertyOperation p) {
                JsonObject object = new JsonObject().put("pid", p.pid().toString()).put("status", p.status());
                if (!p.isCompleted()) {
                    object.put("description", p.description());
                }

                return object;
            }
        }
    }

    public static class Notify {
        public static final Query QUERY = new Query();
        public static final Result RESULT = new Result();

        public static class Query extends AbstractOperationCodec<PropertyOperation, JsonObject> {

            @Override
            public PropertyOperation decode(Object o) {
                if (!(o instanceof JsonObject)) {
                    return null;
                }

                JsonObject object = (JsonObject) o;
                String pid = object.getString("pid");
                Object value = object.getValue("value", null);
                Integer status = object.getInteger("status", 0);
                String description = object.getString("description", "");

                PropertyOperation p = new PropertyOperation(pid);
                p.status(status);
                p.description(description);

                if (value != null) {
                    if (value instanceof JsonArray) {
                        Map<Integer, Object> v = CombinationValueCodec.decode((JsonArray) value);
                        if (v != null) {
                            p.value(v);
                        } else {
                            p.value(ElementValueCodec.decode((JsonArray) value));
                        }
                    } else if (value instanceof JsonObject) {
                        p.argumentsCompact(true);
                        p.value(CombinationValueCodec.decode((JsonObject) value));
                    } else {
                        p.value(value);
                    }
                }

                return p;
            }

            @Override
            public JsonObject encode(PropertyOperation p) {

                JsonObject o = new JsonObject();
                o.put("pid", p.pid().toString());

                if (!p.isCompleted()) {
                    o.put("status", p.status());
                    o.put("description", p.description());
                }

                if (p.value() != null) {
                    if (p.value() instanceof List<?>) {
                        o.put("value", ElementValueCodec.encode((List<?>) p.value()))  ;
                    } else if (p.value() instanceof Map<?, ?>) {
                        o.put("value", CombinationValueCodec.encode(p.argumentsCompact(), (Map<?, ?>) p.value()));
                    } else {
                        o.put("value", p.value());
                    }
                }

                return o;
            }
        }

        public static class Result extends AbstractOperationCodec<PropertyOperation, JsonObject> {

            @Override
            public PropertyOperation decode(Object o) {
                if (!(o instanceof JsonObject)) {
                    return null;
                }

                JsonObject object = (JsonObject) o;

                String pid = object.getString("pid", "");
                int status = object.getInteger("status", Status.COMPLETED);

                PropertyOperation p = new PropertyOperation(pid);
                p.status(status);

                if (p.isError()) {
                    p.description(object.getString("description", ""));
                }

                return p;
            }

            @Override
            public JsonObject encode(PropertyOperation p) {
                JsonObject object = new JsonObject().put("pid", p.pid().toString()).put("status", p.status());
                if (p.isError()) {
                    object.put("description", p.description());
                }

                return object;
            }
        }
    }
}