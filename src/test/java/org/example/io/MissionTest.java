package org.example.io;

import org.example.domain.Orientation;
import org.example.domain.Position;
import org.example.domain.Robot;
import org.example.domain.World;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MissionTest {

  private static final RobotOrders ROBOT_ORDERS = new RobotOrders(new Robot(new Position(1, 1), Orientation.N), "F");

  private final World world = new World(5, 3);

  @Test
  void givenRobotList_whenCreating_thenKeepsTheirOrder() {
    RobotOrders other = new RobotOrders(new Robot(new Position(2, 2), Orientation.E), "L");

    Mission mission = new Mission(world, List.of(ROBOT_ORDERS, other));

    assertThat(mission.robots()).containsExactly(ROBOT_ORDERS, other);
  }

  @Test
  void givenRobotList_whenTheListIsChangedAfterwards_thenTheRequestIsUnaffected() {
    List<RobotOrders> robots = new ArrayList<>(List.of(ROBOT_ORDERS));
    Mission mission = new Mission(world, robots);

    robots.clear();

    assertThat(mission.robots()).containsExactly(ROBOT_ORDERS);
  }

  @Test
  void givenMission_whenChangingItsRobots_thenThrows() {
    Mission mission = new Mission(world, List.of(ROBOT_ORDERS));

    assertThatThrownBy(() -> mission.robots().clear())
        .isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  void givenNullWorld_whenCreating_thenThrows() {
    assertThatThrownBy(() -> new Mission(null, List.of()))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("world");
  }

  @Test
  void givenNullRobots_whenCreating_thenThrows() {
    assertThatThrownBy(() -> new Mission(world, null))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("robots");
  }
}
