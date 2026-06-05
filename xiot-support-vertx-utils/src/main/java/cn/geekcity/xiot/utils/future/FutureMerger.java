package cn.geekcity.xiot.utils.future;

import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Promise;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public final class FutureMerger {

    private FutureMerger() {
    }

//    public static <T> Future<List<T>> mergeList(List<Future<List<T>>> futures) {
//        Future<List<T>> future = Future.future();
//
//        Map<String, AsyncResult<List<T>>> results = new HashMap<>();
//        AtomicInteger count = new AtomicInteger(1);
//
//        futures.forEach(x -> {
//            count.incrementAndGet();
//            x.onComplete(ar -> {
//                results.put(ar.result().toString(), ar);
//                if (count.decrementAndGet() == 0) {
//                    future.complete(mergeList(results));
//                }
//            });
//        });
//
//        if (count.decrementAndGet() == 0) {
//            future.complete(mergeList(results));
//        }
//
//        return future;
//    }
//
//    private static <T> List<T> mergeList(Map<String, AsyncResult<List<T>>> results) {
//        List<T> result = new ArrayList<>();
//
//        for (AsyncResult<List<T>> ar : results.values()) {
//            if (ar.succeeded()) {
//                result.addAll(ar.result());
//            }
//        }
//
//        return result;
//    }
//
//    public static <T> Future<List<T>> merge(List<Future<T>> futures) {
//        Future<List<T>> future = Future.future();
//
//        Map<String, AsyncResult<T>> results = new HashMap<>();
//        AtomicInteger count = new AtomicInteger(1);
//
//        futures.forEach(x -> {
//            count.incrementAndGet();
//            x.onComplete(ar -> {
//                results.put(ar.result().toString(), ar);
//                if (count.decrementAndGet() == 0) {
//                    future.complete(merge(results));
//                }
//            });
//        });
//
//        if (count.decrementAndGet() == 0) {
//            future.complete(merge(results));
//        }
//
//        return future;
//    }
//
//    private static <T> List<T> merge(Map<String, AsyncResult<T>> results) {
//        List<T> result = new ArrayList<>();
//
//        for (AsyncResult<T> ar : results.values()) {
//            if (ar.succeeded()) {
//                result.add(ar.result());
//            }
//        }
//
//        return result;
//    }

    public static <T> Future<List<T>> mergeList(List<Future<List<T>>> futures) {

        if (futures.isEmpty()) {
            return Future.succeededFuture(new ArrayList<>());
        }

        Promise<List<T>> promise = Promise.promise();

        List<AsyncResult<List<T>>> results = new ArrayList<>();
        AtomicInteger count = new AtomicInteger(futures.size());

        futures.forEach(x -> x.onComplete(ar -> {
            results.add(ar);
            if (count.decrementAndGet() == 0) {
                List<T> result = new ArrayList<>();
                results.stream()
                        .filter(AsyncResult::succeeded)
                        .map(AsyncResult::result)
                        .forEach(result::addAll);
                promise.complete(result);
            }
        }));

        return promise.future();
    }

    public static <T> Future<Collection<T>> mergeCollection(List<Future<Collection<T>>> futures) {

        if (futures.isEmpty()) {
            return Future.succeededFuture(new ArrayList<>());
        }

        Promise<Collection<T>> promise = Promise.promise();

        List<AsyncResult<Collection<T>>> results = new ArrayList<>();
        AtomicInteger count = new AtomicInteger(futures.size());

        futures.forEach(x -> x.onComplete(ar -> {
            results.add(ar);
            if (count.decrementAndGet() == 0) {
                List<T> result = new ArrayList<>();
                results.stream()
                        .filter(AsyncResult::succeeded)
                        .map(AsyncResult::result)
                        .forEach(result::addAll);
                promise.complete(result);
            }
        }));

        return promise.future();
    }

    public static <T> Future<List<T>> merge(List<Future<T>> futures) {

        if (futures.isEmpty()) {
            return Future.succeededFuture(new ArrayList<>());
        }

        Promise<List<T>> promise = Promise.promise();

        List<AsyncResult<T>> results = new ArrayList<>();
        AtomicInteger count = new AtomicInteger(futures.size());

        futures.forEach(x -> x.onComplete(ar -> {
            results.add(ar);
            if (count.decrementAndGet() == 0) {
                promise.complete(results.stream()
                        .filter(AsyncResult::succeeded)
                        .map(AsyncResult::result)
                        .collect(Collectors.toList()));
            }
        }));

        return promise.future();
    }

    public static <T, V> Future<Map<T, V>> mergeMap(List<Future<Map<T, V>>> futures) {

        if (futures.isEmpty()) {
            return Future.succeededFuture(new HashMap<>());
        }

        Promise<Map<T, V>> promise = Promise.promise();

        List<AsyncResult<Map<T, V>>> results = new ArrayList<>();
        AtomicInteger count = new AtomicInteger(futures.size());

        futures.forEach(x -> x.onComplete(ar -> {
            results.add(ar);
            if (count.decrementAndGet() == 0) {
                Map<T, V> result = new HashMap<>();
                results.stream()
                        .filter(AsyncResult::succeeded)
                        .map(AsyncResult::result)
                        .forEach(result::putAll);
                promise.complete(result);
            }
        }));

        return promise.future();
    }

}