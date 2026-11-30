package org.example.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WorldTest {

  private final World world = new World(5, 3);

  @ParameterizedTest
  @CsvSource({"0, 0", "5, 0", "0, 3", "5, 3", "2, 1"})
  void givenPositionInsideOrOnEdge_whenCheckingContains_thenTrue(int x, int y) {
    assertThat(world.contains(new Position(x, y))).isTrue();
  }

  @ParameterizedTest
  @CsvSource({"-1, 0", "0, -1", "6, 0", "5, 4", "-1, -1", "6, 4"})
  void givenPositionOutside_whenCheckingContains_thenFalse(int x, int y) {
    assertThat(world.contains(new Position(x, y))).isFalse();
  }

  @Test
  void givenZeroSizedWorld_whenCheckingContains_thenOnlyTheOriginIsInside() {
    World single = new World(0, 0);

    assertThat(single.contains(new Position(0, 0))).isTrue();
    assertThat(single.contains(new Position(1, 0))).isFalse();
    assertThat(single.contains(new Position(0, 1))).isFalse();
  }

  @Test
  void givenNegativeMaxX_whenCreating_thenThrows() {
    assertThatThrownBy(() -> new World(-1, 3))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("must not be negative");
  }

  @Test
  void givenNegativeMaxY_whenCreating_thenThrows() {
    assertThatThrownBy(() -> new World(5, -1))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("must not be negative");
  }

  @ParameterizedTest
  @CsvSource({"0, 0", "5, 3", "2, 1"})
  void givenNewWorld_whenCheckingScent_thenThereIsNone(int x, int y) {
    assertThat(world.hasScent(new Position(x, y))).isFalse();
  }

  @Test
  void givenScentLeft_whenCheckingTheSamePosition_thenThereIsScent() {
    world.leaveScent(new Position(2, 3));

    assertThat(world.hasScent(new Position(2, 3))).isTrue();
  }

  @Test
  void givenScentLeft_whenCheckingAnotherPosition_thenThereIsNone() {
    world.leaveScent(new Position(2, 3));

    assertThat(world.hasScent(new Position(3, 3))).isFalse();
    assertThat(world.hasScent(new Position(2, 2))).isFalse();
  }

  @Test
  void givenScentLeftTwice_whenCheckingThePosition_thenThereIsStillScent() {
    world.leaveScent(new Position(2, 3));
    world.leaveScent(new Position(2, 3));

    assertThat(world.hasScent(new Position(2, 3))).isTrue();
  }

  @Test
  void givenScentLeftInOneWorld_whenCheckingAnotherWorld_thenThereIsNone() {
    World other = new World(5, 3);

    world.leaveScent(new Position(2, 3));

    assertThat(other.hasScent(new Position(2, 3))).isFalse();
  }

  @ParameterizedTest
  @CsvSource({"-1, 0", "6, 0", "0, 4", "6, 4"})
  void givenPositionOutsideTheWorld_whenLeavingScent_thenThrows(int x, int y) {
    assertThatThrownBy(() -> world.leaveScent(new Position(x, y)))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Unable to leave sent at");
  }
}
