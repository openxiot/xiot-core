package cn.geekcity.xiot.spec.lifecycle;

public abstract class WithLifecycle {

    private Lifecycle lifecycle = Lifecycle.UNDEFINED;

    public Lifecycle lifecycle() {
        return lifecycle;
    }

    public void lifecycle(Lifecycle lifecycle) {
        this.lifecycle = lifecycle;
    }

    public void lifecycle(String lifecycle) {
        this.lifecycle = Lifecycle.of(lifecycle);
    }
}
