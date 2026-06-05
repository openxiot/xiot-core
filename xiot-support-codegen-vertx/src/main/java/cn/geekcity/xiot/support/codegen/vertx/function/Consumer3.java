package cn.geekcity.xiot.support.codegen.vertx.function;


@FunctionalInterface
public interface Consumer3<A, B, C> {
    void accept(A var1, B var2, C var3);

//    default TriConsumer<T, U, X> andThen(TriConsumer<? super T, ? super U, ? super X> var1) {
//        Objects.requireNonNull(var1);
//        return (var2, var3) -> {
//            this.accept(var2, var3);
//            var1.accept(var2, var3);
//        };
//    }
}