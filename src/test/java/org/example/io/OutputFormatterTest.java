package org.example.io;

import org.example.domain.Orientation;
import org.example.domain.Position;
import org.example.domain.Robot;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class OutputFormatterTest {

  private final OutputFormatter formatter = new OutputFormatter();

  @ParameterizedTest
  @CsvSource({"1, 1, E, '1 1 E'", "3, 3, N, '3 3 N'", "2, 3, S, '2 3 S'", "0, 0, W, '0 0 W'", "50, 50, N, '50 50 N'"})
  void givenRobotOnTheWorld_whenFormatting_thenReportsPositionAndOrientation(int x, int y, Orientation orientation, String expected) {
    Robot robot = new Robot(new Position(x, y), orientation);

    assertThat(formatter.format(robot)).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"3, 3, N, '3 3 N LOST'", "0, 0, S, '0 0 S LOST'", "5, 0, E, '5 0 E LOST'"})
  void givenLostRobot_whenFormatting_thenReportsItsLastPositionFollowedByLost(int x, int y, Orientation orientation, String expected) {
    Robot robot = new Robot(new Position(x, y), orientation, true);

    assertThat(formatter.format(robot)).isEqualTo(expected);
  }

  @ParameterizedTest
  @EnumSource(Orientation.class)
  void givenAnyOrientation_whenFormatting_thenUsesItsSingleLetter(Orientation orientation) {
    Robot robot = new Robot(new Position(1, 2), orientation);

    assertThat(formatter.format(robot)).isEqualTo("1 2 " + orientation.name());
  }
}
