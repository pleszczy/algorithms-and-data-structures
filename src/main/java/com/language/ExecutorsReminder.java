package com.language;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

public class ExecutorsReminder {
  private final ExecutorService executorService = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor();
  private final Map<Integer, BigDecimal> cache = new ConcurrentHashMap<>();

  static void main() throws ExecutionException, InterruptedException {
    System.out.println(new ExecutorsReminder().doSth());
  }

  public BigDecimal doSth() throws ExecutionException, InterruptedException {
    var callables = new ArrayList<Callable<BigDecimal>>();
    for (int i = 0; i < 100; i++) {
      final int key = i;
      callables.add(() -> getSomething(key));
    }

    return sumResults(callables);
  }

  public BigDecimal doSthWithStreams() throws ExecutionException, InterruptedException {
    List<Callable<BigDecimal>> callables = IntStream.range(0, 100)
        .mapToObj(key -> (Callable<BigDecimal>) () -> getSomething(key))
        .toList();

    return sumResults(callables);
  }

  public BigDecimal doSthWithCompletableFuture() throws ExecutionException, InterruptedException {
    return IntStream.range(0, 100)
        .mapToObj(key -> CompletableFuture.supplyAsync(
            () -> getSomethingUnchecked(key), executorService))
        .reduce(CompletableFuture.completedFuture(BigDecimal.ZERO),
            (sum, next) -> sum.thenCombine(next, BigDecimal::add))
        .get();
  }

  private BigDecimal getSomethingUnchecked(int key) {
    try {
      return getSomething(key);
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      throw new CompletionException(exception);
    }
  }

  private BigDecimal sumResults(List<Callable<BigDecimal>> callables) throws InterruptedException {
    return executorService.invokeAll(callables)
        .stream()
        .map(Future::resultNow)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }


  private BigDecimal getSomething(int key) throws InterruptedException {
    if (cache.containsKey(key)) {
      return cache.get(key);
    } else {
      var millis = new Random().nextInt(1_0000);
      Thread.sleep(millis);
      // A plain HashMap can lose entries during concurrent puts: two threads can
      // overwrite the same empty bucket slot or the same next link in a bucket.
      cache.put(key, BigDecimal.valueOf(millis));
      return BigDecimal.valueOf(millis);
    }
  }
}
