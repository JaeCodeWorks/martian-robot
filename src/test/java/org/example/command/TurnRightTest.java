package org.example.command;

import org.example.domain.Orientation;
import org.example.domain.Position;
import org.example.domain.Robot;
import org.example.domain.World;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class TurnRightTest {

  private static final Position POSITION = new Position(3, 4);
  private static final World WORLD = new World(5, 5);

  private final Command command = new TurnRight();

  @ParameterizedTest
  @CsvSource({"N, E", "E, S", "S, W", "W, N"})
  void givenRobotWithOrientation_whenTurningRight_thenFacesClockwise(Orientation orientation, Orientation expected) {
    Robot result = command.apply(robot(orientation), WORLD);

    assertThat(result.orientation()).isEqualTo(expected);
  }

  @ParameterizedTest
  @EnumSource(Orientation.class)
  void givenRobotWithAnyOrientation_whenTurningRight_thenStaysOnSamePoint(Orientation orientation) {
    Robot result = command.apply(robot(orientation), WORLD);

    assertThat(result.position()).isEqualTo(POSITION);
  }

  private static Robot robot(Orientation orientation) {
    return new Robot(POSITION, orientation);
  }
}
