package cn.geekcity.xiot.resty.web.result;

import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;

import javax.xml.bind.annotation.XmlElement;

//@XmlRootElement(name = "Result")
public class Result {

    private String msg;
    private Object data;
    private final Future<?> future;

    private Result(Future<?> future) {
        this.future = future;
    }

    public static Result of(Future<?> future) {
        return new Result(future);
    }

    @XmlElement(name = "msg", required = true, type = String.class)
    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    @XmlElement(name = "data", required = false, type = JsonObject.class)
    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public Future<?> future() {
        return future;
    }
}
