package org.example.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RobotTest {

  private static final Position POSITION = new Position(1, 2);
  private static final Robot ROBOT = new Robot(POSITION, Orientation.N);

  @Test
  void givenNewRobot_whenCreatedWithoutLostFlag_thenIsNotLost() {
    assertThat(ROBOT.lost()).isFalse();
  }

  @Test
  void givenRobot_whenChangingOrientation_thenFacesNewOrientation() {
    Robot turned = ROBOT.withOrientation(Orientation.W);

    assertThat(turned.orientation()).isEqualTo(Orientation.W);
  }

  @Test
  void givenRobot_whenChangingOrientation_thenPositionIsUnchanged() {
    Robot turned = ROBOT.withOrientation(Orientation.W);

    assertThat(turned.position()).isEqualTo(POSITION);
  }

  @Test
  void givenRobot_whenChangingOrientation_thenOriginalIsNotModified() {
    ROBOT.withOrientation(Orientation.W);

    assertThat(ROBOT).isEqualTo(new Robot(POSITION, Orientation.N));
  }

  @Test
  void givenRobot_whenMoving_thenIsAtNewPositionWithSameOrientation() {
    Robot moved = ROBOT.withPosition(new Position(1, 3));

    assertThat(moved).isEqualTo(new Robot(new Position(1, 3), Orientation.N));
  }

  @Test
  void givenRobot_whenMarkedLost_thenIsLostAtSamePositionWithSameOrientation() {
    Robot lost = ROBOT.markedLost();

    assertThat(lost).isEqualTo(new Robot(POSITION, Orientation.N, true));
  }

  @Test
  void givenLostRobot_whenChangingOrientation_thenStaysLost() {
    Robot turned = ROBOT.markedLost().withOrientation(Orientation.S);

    assertThat(turned.lost()).isTrue();
  }

  @Test
  void givenLostRobot_whenMoving_thenStaysLost() {
    Robot moved = ROBOT.markedLost().withPosition(new Position(1, 3));

    assertThat(moved.lost()).isTrue();
  }

  @Test
  void givenNullPosition_whenCreating_thenThrows() {
    assertThatThrownBy(() -> new Robot(null, Orientation.N))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("position");
  }

  @Test
  void givenNullOrientation_whenCreating_thenThrows() {
    assertThatThrownBy(() -> new Robot(POSITION, null))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("orientation");
  }
}
