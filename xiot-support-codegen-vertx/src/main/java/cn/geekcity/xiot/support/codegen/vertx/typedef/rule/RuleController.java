package cn.geekcity.xiot.support.codegen.vertx.typedef.rule;

import cn.geekcity.xiot.spec.rule.Rule;
import cn.geekcity.xiot.support.codegen.vertx.typedef.rule.status.RuleStatus;
import cn.geekcity.xiot.support.codegen.vertx.typedef.rule.status.impl.RuleReady;
import io.vertx.core.Future;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;

public class RuleController {

    private Rule rule;
    private Function<RuleController, Future<Void>> executor;
    private Function<RuleController, Future<Void>> updater;
    private RuleStatus status = new RuleReady();
    private final Map<String, Consumer<RuleStatus>> observers = new ConcurrentHashMap<>();

    public RuleController(Rule rule) {
        this.rule = rule;
    }

    public RuleController(Rule rule, Function<RuleController, Future<Void>> executor, Function<RuleController, Future<Void>> updater) {
        this.rule = rule;
        this.executor = executor;
        this.updater = updater;
    }

    public String id() {
        return rule.id();
    }

    public Rule rule() {
        return rule;
    }

    public void rule(Rule rule) {
        this.rule = rule;
    }

    public Future<Void> execute() {
        if (executor != null) {
            return executor.apply(this);
        } else {
            return Future.failedFuture("not implemented");
        }
    }

    public void executor(Function<RuleController, Future<Void>> executor) {
        this.executor = executor;
    }

    public Future<Void> update() {
        if (updater != null) {
            return updater.apply(this);
        } else {
            return Future.failedFuture("not implemented");
        }
    }

    public void updater(Function<RuleController, Future<Void>> updater) {
        this.updater = updater;
    }

    public RuleStatus status() {
        return status;
    }

    public void status(RuleStatus status) {
        this.status = status;
        this.observers.forEach((x, y) -> y.accept(status));
    }

    public void addObserver(Consumer<RuleStatus> observer) {
        observers.put(observer.toString(), observer);
    }

    public void removeObserver(Consumer<RuleStatus> observer) {
        observers.remove(observer.toString());
    }
}
