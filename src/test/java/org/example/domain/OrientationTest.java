package org.example.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.example.domain.Orientation.*;

class OrientationTest {

  @ParameterizedTest
  @CsvSource({"N, W", "W, S", "S, E", "E, N"})
  void givenOrientation_whenTurningLeft_thenTurnsCounterClockwise(Orientation orientation, Orientation expected) {
    assertThat(orientation.left()).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"N, E", "E, S", "S, W", "W, N"})
  void givenOrientation_whenTurningRight_thenTurnsClockwise(Orientation orientation, Orientation expected) {
    assertThat(orientation.right()).isEqualTo(expected);
  }

  @ParameterizedTest
  @EnumSource(Orientation.class)
  void givenAnyOrientation_whenTurningLeftThenRight_thenBackToStart(Orientation orientation) {
    assertThat(orientation.left().right()).isEqualTo(orientation);
    assertThat(orientation.right().left()).isEqualTo(orientation);
  }

  @ParameterizedTest
  @EnumSource(Orientation.class)
  void givenAnyOrientation_whenTurningLeftFourTimes_thenBackToStart(Orientation orientation) {
    assertThat(orientation.left().left().left().left()).isEqualTo(orientation);
  }

  @ParameterizedTest
  @EnumSource(Orientation.class)
  void givenAnyOrientation_whenTurningRightFourTimes_thenBackToStart(Orientation orientation) {
    assertThat(orientation.right().right().right().right()).isEqualTo(orientation);
  }

  @ParameterizedTest
  @EnumSource(Orientation.class)
  void givenAnyOrientation_whenTurningTwiceEitherWay_thenFacesOpposite(Orientation orientation) {
    assertThat(orientation.left().left()).isEqualTo(orientation.right().right());
  }

  @ParameterizedTest
  @CsvSource({"N, 0, 1", "E, 1, 0", "S, 0, -1", "W, -1, 0"})
  void givenOrientation_whenReadingForwardDelta_thenMatchesCompassDirection(Orientation orientation, int dx, int dy) {
    assertThat(orientation.getDx()).isEqualTo(dx);
    assertThat(orientation.getDy()).isEqualTo(dy);
  }

  @ParameterizedTest
  @EnumSource(Orientation.class)
  void givenAnyOrientation_whenComparingWithOpposite_thenDeltasAreNegated(Orientation orientation) {
    Orientation opposite = orientation.left().left();

    assertThat(opposite.getDx()).isEqualTo(-orientation.getDx());
    assertThat(opposite.getDy()).isEqualTo(-orientation.getDy());
  }

  @Test
  void givenBriefDefinition_whenReadingDeltas_thenNorthIsPlusYAndEastIsPlusX() {
    assertThat(N.getDy()).isEqualTo(1);
    assertThat(S.getDy()).isEqualTo(-1);
    assertThat(E.getDx()).isEqualTo(1);
    assertThat(W.getDx()).isEqualTo(-1);
  }
}
