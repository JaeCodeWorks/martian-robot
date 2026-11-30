package org.example.io;

import org.example.domain.Orientation;
import org.example.domain.Position;
import org.example.domain.Robot;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RobotOrdersTest {

  private static final Robot ROBOT = new Robot(new Position(1, 1), Orientation.N);

  @Test
  void givenNullRobot_whenCreating_thenThrows() {
    assertThatThrownBy(() -> new RobotOrders(null, "F"))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("robot");
  }

  @Test
  void givenNullInstructions_whenCreating_thenThrows() {
    assertThatThrownBy(() -> new RobotOrders(ROBOT, null))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("instructions");
  }
}
