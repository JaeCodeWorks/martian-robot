package org.example;

import org.example.command.Command;
import org.example.command.CommandRegistry;
import org.example.domain.Position;
import org.example.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MissionRunnerIntTest {

  private static final String SAMPLE_INPUT = "sample-input.txt";
  private static final String SAMPLE_OUTPUT = "sample-output.txt";

  private final MissionRunner runner = MissionRunner.standard();

  @Test
  void givenTheBriefsSampleInput_whenRunning_thenReportsTheBriefsSampleOutput() throws IOException {
    List<String> reports = runner.run(resourceLines(SAMPLE_INPUT));

    assertThat(reports).isEqualTo(resourceLines(SAMPLE_OUTPUT));
  }

  @Test
  void givenNoRobots_whenRunning_thenReportsNothing() {
    assertThat(runner.run(List.of("5 3"))).isEmpty();
  }

  @Test
  void givenInvalidInput_whenRunning_thenThrowsNamingTheLine() {
    assertThatThrownBy(() -> runner.run(List.of("5 3", "1 1 X", "F")))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 2: 'X' is not an orientation; use N, E, S or W.");
  }

  @Test
  void givenTheSameInputRunTwice_whenRunning_thenScentsDoNotCarryOverBetweenRuns() throws IOException {
    List<String> input = resourceLines(SAMPLE_INPUT);

    runner.run(input);

    assertThat(runner.run(input)).isEqualTo(resourceLines(SAMPLE_OUTPUT));
  }

  @Test
  void givenRunnerBuiltFromAnExtendedRegistry_whenRunning_thenTheExtraInstructionIsAcceptedAndApplied() {
    Command moveBack = (robot, world) -> robot.withPosition(new Position(robot.position().x(), robot.position().y() - 1));
    MissionRunner extended = new MissionRunner(CommandRegistry.standard().with('B', moveBack));

    assertThat(extended.run(List.of("5 3", "2 2 N", "B"))).containsExactly("2 1 N");
  }

  @Test
  void givenRunnerWithoutAnExtraInstruction_whenInputUsesIt_thenItIsRejected() {
    assertThatThrownBy(() -> runner.run(List.of("5 3", "2 2 N", "B")))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 3: Unknown command 'B'.");
  }

  @Test
  void givenNullRegistry_whenCreating_thenThrows() {
    assertThatThrownBy(() -> new MissionRunner(null))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("registry");
  }

  private static List<String> resourceLines(String name) throws IOException {
    try (InputStream in = MissionRunnerIntTest.class.getResourceAsStream("/" + name)) {
      assertThat(in).as("test resource " + name).isNotNull();
      return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
    }
  }
}
