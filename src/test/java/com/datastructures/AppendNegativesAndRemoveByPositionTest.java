package com.datastructures;

import static org.assertj.core.api.Assertions.assertThat;

import com.algorithms.AppendNegativesAndRemoveByPosition;
import org.junit.jupiter.api.Test;

class AppendNegativesAndRemoveByPositionTest {
  @Test
  void should_return_an_empty_list_for_empty_input() {
    assertThat(AppendNegativesAndRemoveByPosition.processArray(new int[] {})).isEmpty();
  }

  @Test
  void should_append_negative_values_in_order() {
    assertThat(AppendNegativesAndRemoveByPosition.processArray(new int[] {-1, -2, -3}))
        .containsExactly(-1, -2, -3);
  }

  @Test
  void should_ignore_zero() {
    assertThat(AppendNegativesAndRemoveByPosition.processArray(new int[] {-1, 0, -2}))
        .containsExactly(-1, -2);
  }

  @Test
  void should_remove_by_position_even_when_values_are_duplicated() {
    assertThat(AppendNegativesAndRemoveByPosition.processArray(new int[] {-4, -4, 2}))
        .containsExactly(-4);
  }

  @Test
  void should_remove_the_first_element() {
    assertThat(AppendNegativesAndRemoveByPosition.processArray(new int[] {-1, -2, -3, 1}))
        .containsExactly(-2, -3);
  }

  @Test
  void should_remove_the_last_element() {
    assertThat(AppendNegativesAndRemoveByPosition.processArray(new int[] {-1, -2, -3, 3}))
        .containsExactly(-1, -2);
  }

  @Test
  void should_ignore_out_of_range_removals_and_continue_processing() {
    assertThat(AppendNegativesAndRemoveByPosition.processArray(new int[] {-1, 2, -2, 4}))
        .containsExactly(-1, -2);
  }

  @Test
  void should_apply_removals_and_insertions_sequentially() {
    assertThat(AppendNegativesAndRemoveByPosition.processArray(new int[] {-1, -2, -3, 2, -4, 2}))
        .containsExactly(-1, -4);
  }

  @Test
  void should_handle_integer_extremes() {
    assertThat(AppendNegativesAndRemoveByPosition.processArray(new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE, -2, 1}))
        .containsExactly(-2);
  }
}