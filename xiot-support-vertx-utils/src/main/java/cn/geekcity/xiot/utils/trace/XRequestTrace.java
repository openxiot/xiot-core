package cn.geekcity.xiot.utils.trace;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * for log:
 *
 * 414343242-342420-29424242424AB3/OauthHandler getToken 1331313
 * 414343242-342420-29424242424AB3/OauthService getToken 1331313
 * ...
 *
 * for Response
 *
 * x-request-id: 414343242-342420-29424242424AB3
 * x-request-trace: add/200, remove/100, update/300, get/1400
 *
 *
 */
public class XRequestTrace {

    public static final String TAG = "x-request-trace";
    public static final String ID = "x-request-id";
    public static final String TRACE = "x-request-trace";
    private final String id;
    private final long start;
    private long end;
    private final List<Stage> stages = new ArrayList<>();

    public void put(String stage) {
        stages.add(new Stage(stage));
    }

    public String trace() {
        return stages.stream().map(x -> x.name + "/" + x.time).collect(Collectors.joining(","));
    }

    public static class Stage {
        private final String name;
        private final long time;

        public Stage(String name) {
            this.name = name;
            this.time = System.currentTimeMillis();
        }
    }

    public XRequestTrace(String requestId) {
        this.id = (requestId != null) ? requestId : UUID.randomUUID().toString();
        this.start = System.currentTimeMillis();
    }

    public String id() {
        return id;
    }

    public long start() {
        return start;
    }

    public List<Stage> stages() {
        return stages;
    }
}