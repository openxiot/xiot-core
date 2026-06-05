package cn.geekcity.xiot.support.codegen.vertx.typedef.controller;

import java.util.function.Consumer;

import cn.geekcity.xiot.spec.summary.Summary;

public class SummaryController extends Summary {

    private Consumer<Summary> listener;

    public SummaryController(Summary summary) {
        super(summary);
    }

    public void listener(Consumer<Summary> listener) {
        this.listener = listener;
    }

    public boolean update(Summary summary) {
        boolean changed = change(summary);

        if (changed) {
            if (this.listener != null) {
                this.listener.accept(this);
            }
        }

        return changed;
    }
}
