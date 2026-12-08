package com.datastructures;

import static org.assertj.core.api.Assertions.assertThat;

import com.algorithms.AppendNegativesAndRemoveByPosition;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntFunction;
import org.junit.jupiter.api.Test;

class AppendNegativesAndRemoveByPositionPerformanceTest {
  private static final int SMALL_SIZE = 2_000;
  private static final int LARGE_SIZE = SMALL_SIZE * 4;
  private static final int WARMUP_RUNS = 2;
  private static final int MEASURED_RUNS = 5;
  private static final double MAX_LINEAR_SCALING_FACTOR = 8.0;

  // Timing ratios are a rough signal, not proof of asymptotic complexity; JVM warm-up,
  // GC, and system load affect results.
  @Test
  void should_scale_approximately_linearly_for_repeated_front_removals() {
    assertApproximatelyLinear("front removals", this::frontRemovalWorkload);
  }

  @Test
  void should_scale_approximately_linearly_for_repeated_middle_removals() {
    assertApproximatelyLinear("middle removals", this::middleRemovalWorkload);
  }

  private void assertApproximatelyLinear(String workloadName, IntFunction<Workload> workloadFactory) {
    var smallWorkload = workloadFactory.apply(SMALL_SIZE);
    var largeWorkload = workloadFactory.apply(LARGE_SIZE);

    for (int i = 0; i < WARMUP_RUNS; i++) {
      assertResult(smallWorkload);
      assertResult(largeWorkload);
    }

    var smallMedianNanos = medianExecutionTime(smallWorkload);
    var largeMedianNanos = medianExecutionTime(largeWorkload);

    assertThat(largeMedianNanos)
        .as(
            "%s: small input (%d values) took %d ns; 4x input (%d values) took %d ns",
            workloadName,
            smallWorkload.input().length,
            smallMedianNanos,
            largeWorkload.input().length,
            largeMedianNanos)
        .isLessThanOrEqualTo((long) (smallMedianNanos * MAX_LINEAR_SCALING_FACTOR));
  }

  private long medianExecutionTime(Workload workload) {
    var executionTimes = new long[MEASURED_RUNS];
    for (int i = 0; i < MEASURED_RUNS; i++) {
      var startNanos = System.nanoTime();
      var actual = AppendNegativesAndRemoveByPosition.processArray(workload.input());
      executionTimes[i] = System.nanoTime() - startNanos;
      assertThat(actual).containsExactlyElementsOf(workload.expected());
    }

    Arrays.sort(executionTimes);
    return executionTimes[MEASURED_RUNS / 2];
  }

  private void assertResult(Workload workload) {
    assertThat(AppendNegativesAndRemoveByPosition.processArray(workload.input()))
        .containsExactlyElementsOf(workload.expected());
  }

  private Workload frontRemovalWorkload(int size) {
    var input = new int[size + size / 2];
    var expected = new ArrayList<Integer>(size / 2);
    for (int i = 0; i < size; i++) {
      input[i] = -(i + 1);
      if (i >= size / 2) {
        expected.add(-(i + 1));
      }
    }
    for (int i = size; i < input.length; i++) {
      input[i] = 1;
    }
    return new Workload(input, expected);
  }

  private Workload middleRemovalWorkload(int size) {
    var input = new int[size + size / 2];
    var expected = new ArrayList<Integer>(size);
    for (int i = 0; i < size; i++) {
      input[i] = -(i + 1);
      expected.add(-(i + 1));
    }

    var remainingSize = size;
    for (int i = size; i < input.length; i++) {
      var removalPosition = (remainingSize + 1) / 2;
      input[i] = removalPosition;
      expected.remove(removalPosition - 1);
      remainingSize--;
    }
    return new Workload(input, expected);
  }

  private record Workload(int[] input, List<Integer> expected) {
  }
}