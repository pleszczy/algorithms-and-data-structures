package com.language;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;

public class ExecutorsReminder {
  private final ExecutorService executorService = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor();
  private final Map<Integer, BigDecimal> cache = new ConcurrentHashMap<>();

  static void main() throws ExecutionException, InterruptedException {
    System.out.println(new ExecutorsReminder().doSthNotImportant());
  }

  public BigDecimal doSthNotImportant() throws ExecutionException, InterruptedException {
    var callables = new ArrayList<Callable<BigDecimal>>();
    for (int i = 0; i < 100; i++) {
      final int key = i;
      callables.add(() -> getSomething(key));
    }

    var sum = BigDecimal.ZERO;
    for (var result : executorService.invokeAll(callables)) {
      sum = sum.add(result.get());
    }
    return sum;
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
