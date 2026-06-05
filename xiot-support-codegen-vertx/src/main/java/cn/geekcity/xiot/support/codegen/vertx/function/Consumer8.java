package cn.geekcity.xiot.support.codegen.vertx.function;


@FunctionalInterface
public interface Consumer8<A, B, C, D, E, F, G, H> {
    void accept(A var1, B var2, C var3, D var4, E var5, F var6, G var7, H var8);

//    default TriConsumer<T, U, X> andThen(TriConsumer<? super T, ? super U, ? super X> var1) {
//        Objects.requireNonNull(var1);
//        return (var2, var3) -> {
//            this.accept(var2, var3);
//            var1.accept(var2, var3);
//        };
//    }
}