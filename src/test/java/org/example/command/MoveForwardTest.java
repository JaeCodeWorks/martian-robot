package org.example.command;

import org.example.domain.Orientation;
import org.example.domain.Position;
import org.example.domain.Robot;
import org.example.domain.World;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class MoveForwardTest {

  private final World world = new World(5, 3);
  private final Command command = new MoveForward();

  @ParameterizedTest
  @CsvSource({"N, 2, 2", "E, 3, 1", "S, 2, 0", "W, 1, 1"})
  void givenRobotInsideWorld_whenMovingForward_thenMovesOneStepInItsOrientation(Orientation orientation, int x, int y) {
    Robot result = command.apply(robot(2, 1, orientation), world);

    assertThat(result.position()).isEqualTo(new Position(x, y));
  }

  @ParameterizedTest
  @EnumSource(Orientation.class)
  void givenRobotInsideWorld_whenMovingForward_thenKeepsItsOrientationAndIsNotLost(Orientation orientation) {
    Robot result = command.apply(robot(2, 1, orientation), world);

    assertThat(result.orientation()).isEqualTo(orientation);
    assertThat(result.lost()).isFalse();
  }

  @ParameterizedTest
  @CsvSource({"N, 2, 2", "E, 4, 1", "S, 2, 1", "W, 1, 1"})
  void givenRobotNextToAnEdge_whenMovingForward_thenReachesTheEdgeWithoutBeingLost(Orientation orientation, int x, int y) {
    Robot result = command.apply(robot(x, y, orientation), world);

    assertThat(result.lost()).isFalse();
  }

  @ParameterizedTest
  @CsvSource({"N, 2, 3", "E, 5, 1", "S, 2, 0", "W, 0, 1"})
  void givenRobotOnAnEdgeFacingOut_whenMovingForward_thenIsLostAtItsLastPosition(Orientation orientation, int x, int y) {
    Robot result = command.apply(robot(x, y, orientation), world);

    assertThat(result.lost()).isTrue();
    assertThat(result.position()).isEqualTo(new Position(x, y));
    assertThat(result.orientation()).isEqualTo(orientation);
  }

  @ParameterizedTest
  @CsvSource({"N, 5, 3", "E, 5, 3", "S, 0, 0", "W, 0, 0", "N, 0, 3", "W, 0, 3", "S, 5, 0", "E, 5, 0"})
  void givenRobotInACornerFacingOut_whenMovingForward_thenIsLostAtTheCorner(Orientation orientation, int x, int y) {
    Robot result = command.apply(robot(x, y, orientation), world);

    assertThat(result.lost()).isTrue();
    assertThat(result.position()).isEqualTo(new Position(x, y));
  }

  @ParameterizedTest
  @CsvSource({"S, 5, 3", "W, 5, 3", "N, 0, 0", "E, 0, 0"})
  void givenRobotInACornerFacingIn_whenMovingForward_thenIsNotLost(Orientation orientation, int x, int y) {
    Robot result = command.apply(robot(x, y, orientation), world);

    assertThat(result.lost()).isFalse();
  }

  @ParameterizedTest
  @EnumSource(Orientation.class)
  void givenWorldOfOnePoint_whenMovingForwardInAnyOrientation_thenIsLost(Orientation orientation) {
    Robot result = command.apply(robot(0, 0, orientation), new World(0, 0));

    assertThat(result.lost()).isTrue();
  }

  @ParameterizedTest
  @CsvSource({"N, 2, 3", "E, 5, 1", "S, 2, 0", "W, 0, 1"})
  void givenRobotOnAnEdgeFacingOut_whenMovingForward_thenLeavesScentAtItsLastPosition(Orientation orientation, int x, int y) {
    command.apply(robot(x, y, orientation), world);

    assertThat(world.hasScent(new Position(x, y))).isTrue();
  }

  @ParameterizedTest
  @EnumSource(Orientation.class)
  void givenRobotInsideWorld_whenMovingForward_thenLeavesNoScent(Orientation orientation) {
    Robot result = command.apply(robot(2, 1, orientation), world);

    assertThat(world.hasScent(new Position(2, 1))).isFalse();
    assertThat(world.hasScent(result.position())).isFalse();
  }

  @ParameterizedTest
  @CsvSource({"N, 2, 3", "E, 5, 1", "S, 2, 0", "W, 0, 1"})
  void givenScentAtItsPosition_whenMovingOffTheWorld_thenMoveIsIgnored(Orientation orientation, int x, int y) {
    world.leaveScent(new Position(x, y));
    Robot robot = robot(x, y, orientation);

    Robot result = command.apply(robot, world);

    assertThat(result).isEqualTo(robot);
    assertThat(result.lost()).isFalse();
  }

  @Test
  void givenScentAtItsPosition_whenMovingOntoTheWorld_thenMovesNormally() {
    world.leaveScent(new Position(2, 3));

    Robot result = command.apply(robot(2, 3, Orientation.S), world);

    assertThat(result.position()).isEqualTo(new Position(2, 2));
    assertThat(result.lost()).isFalse();
  }

  @Test
  void givenScentAtAnotherPosition_whenMovingOffTheWorld_thenIsLostAndLeavesItsOwnScent() {
    world.leaveScent(new Position(2, 3));

    Robot result = command.apply(robot(3, 3, Orientation.N), world);

    assertThat(result.lost()).isTrue();
    assertThat(world.hasScent(new Position(3, 3))).isTrue();
  }

  @Test
  void givenFirstRobotLost_whenSecondRobotTakesTheSameStep_thenSecondIsNotLost() {
    Robot first = command.apply(robot(2, 3, Orientation.N), world);

    Robot second = command.apply(robot(2, 3, Orientation.N), world);

    assertThat(first.lost()).isTrue();
    assertThat(second.lost()).isFalse();
    assertThat(second.position()).isEqualTo(new Position(2, 3));
  }

  @Test
  void givenIgnoredMove_whenTurningAndMovingOn_thenRobotCarriesOnAwayFromTheEdge() {
    world.leaveScent(new Position(2, 3));
    Robot robot = robot(2, 3, Orientation.N);

    Robot ignored = command.apply(robot, world);
    Robot turned = new TurnRight().apply(ignored, world);
    Robot result = command.apply(turned, world);

    assertThat(result.position()).isEqualTo(new Position(3, 3));
    assertThat(result.orientation()).isEqualTo(Orientation.E);
    assertThat(result.lost()).isFalse();
  }

  @Test
  void givenScentLeftGoingNorthAtACorner_whenRobotGoesEastFromTheSameCorner_thenMoveIsIgnored() {
    command.apply(robot(5, 3, Orientation.N), world);

    Robot result = command.apply(robot(5, 3, Orientation.E), world);

    assertThat(result.lost()).isFalse();
    assertThat(result.position()).isEqualTo(new Position(5, 3));
  }

  private static Robot robot(int x, int y, Orientation orientation) {
    return new Robot(new Position(x, y), orientation);
  }
}
