package org.example.simulation;

import org.example.command.Command;
import org.example.command.CommandRegistry;
import org.example.domain.Orientation;
import org.example.domain.Position;
import org.example.domain.Robot;
import org.example.domain.World;
import org.example.exception.UnknownCommandException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SimulatorTest {

  private final World world = new World(5, 3);
  private final Simulator simulator = new Simulator(CommandRegistry.standard());

  @Test
  void givenNoInstructions_whenRunning_thenRobotIsUnchanged() {
    Robot robot = robot(1, 1, Orientation.E);

    Robot result = simulator.run(robot, "", world);

    assertThat(result).isEqualTo(robot);
  }

  @Test
  void givenTurnsOnly_whenRunning_thenRobotStaysOnTheSamePosition() {
    Robot result = simulator.run(robot(1, 1, Orientation.N), "RRL", world);

    assertThat(result).isEqualTo(robot(1, 1, Orientation.E));
  }

  @Test
  void givenInstructionsThatStayOnTheWorld_whenRunning_thenRobotEndsWhereTheyLeadIt() {
    Robot result = simulator.run(robot(1, 1, Orientation.E), "RFRFRFRF", world);

    assertThat(result).isEqualTo(robot(1, 1, Orientation.E));
  }

  @Test
  void givenInstructionsThatLeaveTheWorld_whenRunning_thenRobotIsLostAtItsLastPosition() {
    Robot result = simulator.run(robot(3, 2, Orientation.N), "FRRFLLFFRRFLL", world);

    assertThat(result).isEqualTo(new Robot(new Position(3, 3), Orientation.N, true));
  }

  @Test
  void givenRobotIsLost_whenRunningTheRemainingInstructions_thenTheyAreNotExecuted() {
    Robot result = simulator.run(robot(2, 3, Orientation.N), "FLFFF", world);

    assertThat(result).isEqualTo(new Robot(new Position(2, 3), Orientation.N, true));
  }

  @Test
  void givenEarlierRobotWasLost_whenALaterRobotRunsTheSameWay_thenItsMoveOffTheWorldIsIgnored() {
    simulator.run(robot(3, 2, Orientation.N), "FRRFLLFFRRFLL", world);

    Robot result = simulator.run(robot(0, 3, Orientation.W), "LLFFFLFLFL", world);

    assertThat(result).isEqualTo(robot(2, 3, Orientation.S));
  }

  @Test
  void givenNoEarlierRobotWasLost_whenALaterRobotRunsTheSameWay_thenItIsLost() {
    Robot result = simulator.run(robot(0, 3, Orientation.W), "LLFFFLFLFL", world);

    assertThat(result).isEqualTo(new Robot(new Position(3, 3), Orientation.N, true));
  }

  @Test
  void givenUnknownInstruction_whenRunning_thenThrowsNamingTheSymbol() {
    assertThatThrownBy(() -> simulator.run(robot(1, 1, Orientation.N), "FXF", world))
        .isInstanceOf(UnknownCommandException.class)
        .hasMessage("Unknown command 'X'.");
  }

  @Test
  void givenUnknownInstructionAfterTheRobotWouldBeLost_whenRunning_thenStillThrows() {
    assertThatThrownBy(() -> simulator.run(robot(2, 3, Orientation.N), "FX", world))
        .isInstanceOf(UnknownCommandException.class);
  }

  @Test
  void givenUnknownInstruction_whenRunning_thenNoScentIsLeftBehind() {
    assertThatThrownBy(() -> simulator.run(robot(2, 3, Orientation.N), "FX", world))
        .isInstanceOf(UnknownCommandException.class);

    assertThat(world.hasScent(new Position(2, 3))).isFalse();
  }

  @Test
  void givenRegistryWithAnExtraCommand_whenRunning_thenTheExtraCommandIsApplied() {
    Command moveBack = (robot, targetWorld) -> robot.withPosition(new Position(robot.position().x(), robot.position().y() - 1));
    Simulator extended = new Simulator(CommandRegistry.standard().with('B', moveBack));

    Robot result = extended.run(robot(2, 2, Orientation.N), "BF", world);

    assertThat(result).isEqualTo(robot(2, 2, Orientation.N));
  }

  @Test
  void givenNullInstructions_whenRunning_thenThrows() {
    assertThatThrownBy(() -> simulator.run(robot(1, 1, Orientation.N), null, world))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("instructions");
  }

  @Test
  void givenNullRegistry_whenCreating_thenThrows() {
    assertThatThrownBy(() -> new Simulator(null))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("registry");
  }

  private static Robot robot(int x, int y, Orientation orientation) {
    return new Robot(new Position(x, y), orientation);
  }
}
