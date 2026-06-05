package cn.geekcity.xiot.support.codegen.vertx.typedef.controller;

import cn.geekcity.xiot.spec.where.Somewhere;

import java.util.function.Consumer;

public class SomewhereController extends Somewhere {

    private Consumer<Somewhere> listener;

    public SomewhereController(Somewhere other) {
        super(other);
    }

    public void listener(Consumer<Somewhere> listener) {
        this.listener = listener;
    }

    public boolean update(Somewhere other) {
        boolean changed = change(other);

        if (changed) {
            if (this.listener != null) {
                this.listener.accept(this);
            }
        }

        return changed;
    }
}
