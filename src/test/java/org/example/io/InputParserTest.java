package org.example.io;

import org.example.command.CommandRegistry;
import org.example.domain.Orientation;
import org.example.domain.Position;
import org.example.domain.Robot;
import org.example.exception.InvalidInputException;
import org.example.exception.UnknownCommandException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InputParserTest {

  private static final List<String> SAMPLE_INPUT = List.of(
      "5 3",
      "1 1 E",
      "RFRFRFRF",
      "3 2 N",
      "FRRFLLFFRRFLL",
      "0 3 W",
      "LLFFFLFLFL");

  private final InputParser parser = new InputParser(CommandRegistry.standard());

  @Test
  void givenSampleInput_whenParsing_thenReadsTheWorld() {
    Mission mission = parser.parse(SAMPLE_INPUT);

    assertThat(mission.world().contains(new Position(5, 3))).isTrue();
    assertThat(mission.world().contains(new Position(6, 3))).isFalse();
    assertThat(mission.world().contains(new Position(5, 4))).isFalse();
  }

  @Test
  void givenSampleInput_whenParsing_thenReadsEveryRobotInOrder() {
    Mission mission = parser.parse(SAMPLE_INPUT);

    assertThat(mission.robots()).containsExactly(
        robotOrders(1, 1, Orientation.E, "RFRFRFRF"),
        robotOrders(3, 2, Orientation.N, "FRRFLLFFRRFLL"),
        robotOrders(0, 3, Orientation.W, "LLFFFLFLFL"));
  }

  @Test
  void givenOnlyTheWorldLine_whenParsing_thenThereAreNoRobots() {
    Mission mission = parser.parse(List.of("5 3"));

    assertThat(mission.robots()).isEmpty();
  }

  @Test
  void givenExtraSpacesAndTabs_whenParsing_thenTheyAreIgnored() {
    Mission mission = parser.parse(List.of("5\t 3", "  1   1\tE ", "  RF  "));

    assertThat(mission.robots()).containsExactly(robotOrders(1, 1, Orientation.E, "RF"));
  }

  @Test
  void givenWindowsLineEndings_whenParsing_thenTheyAreIgnored() {
    Mission mission = parser.parse(List.of("5 3\r", "1 1 E\r", "RFRF\r"));

    assertThat(mission.robots()).containsExactly(robotOrders(1, 1, Orientation.E, "RFRF"));
  }

  @Test
  void givenBlankLinesBeforeBetweenAndAfter_whenParsing_thenTheyAreIgnored() {
    Mission mission = parser.parse(List.of("", "5 3", "", "1 1 E", "RF", "", "", "3 2 N", "FRR", "", ""));

    assertThat(mission.robots()).containsExactly(
        robotOrders(1, 1, Orientation.E, "RF"),
        robotOrders(3, 2, Orientation.N, "FRR"));
  }

  @Test
  void givenBlankInstructionLine_whenParsing_thenTheRobotHasNoInstructions() {
    Mission mission = parser.parse(List.of("5 3", "1 1 N", ""));

    assertThat(mission.robots()).containsExactly(robotOrders(1, 1, Orientation.N, ""));
  }

  @Test
  void givenBlankInstructionLineFollowedByAnotherRobot_whenParsing_thenBothRobotsAreRead() {
    Mission mission = parser.parse(List.of("5 3", "1 1 N", "", "", "2 2 E", "F"));

    assertThat(mission.robots()).containsExactly(
        robotOrders(1, 1, Orientation.N, ""),
        robotOrders(2, 2, Orientation.E, "F"));
  }

  @Test
  void givenRobotsOnEdgesAndCorners_whenParsing_thenTheyAreAccepted() {
    Mission mission = parser.parse(List.of("5 3", "0 0 S", "F", "5 3 N", "F", "5 0 E", "F"));

    assertThat(mission.robots()).hasSize(3);
  }

  @Test
  void givenLargestAllowedValues_whenParsing_thenTheyAreAccepted() {
    Mission mission = parser.parse(List.of("50 50", "50 50 N", "F".repeat(99)));

    assertThat(mission.robots()).hasSize(1);
    assertThat(mission.robots().getFirst().instructions()).hasSize(99);
  }

  @Test
  void givenNoInput_whenParsing_thenThrowsAskingForTheWorld() {
    assertThatThrownBy(() -> parser.parse(List.of()))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 1: Expected the upper-right coordinates of the world, such as '5 3'.");
  }

  @ParameterizedTest
  @ValueSource(strings = {"5", "5 3 1", "five"})
  void givenWorldLineWithTheWrongNumberOfValues_whenParsing_thenThrows(String worldLine) {
    assertThatThrownBy(() -> parser.parse(List.of(worldLine)))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 1: Expected the upper-right coordinates of the world, such as '5 3'.");
  }

  @Test
  void givenWorldCoordinateThatIsNotANumber_whenParsing_thenThrowsNamingIt() {
    assertThatThrownBy(() -> parser.parse(List.of("5 x")))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 1: 'x' is not a whole number.");
  }

  @Test
  void givenWorldCoordinateTooLargeForAnInteger_whenParsing_thenThrowsNamingIt() {
    assertThatThrownBy(() -> parser.parse(List.of("99999999999 3")))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 1: '99999999999' is not a whole number.");
  }

  @ParameterizedTest
  @ValueSource(strings = {"51 3", "5 51", "-1 3", "5 -1"})
  void givenWorldCoordinateOutsideZeroToFifty_whenParsing_thenThrows(String worldLine) {
    assertThatThrownBy(() -> parser.parse(List.of(worldLine)))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 1: World coordinates must be between 0 and 50.");
  }

  @ParameterizedTest
  @ValueSource(strings = {"1 1", "1 1 N N", "N"})
  void givenRobotLineWithTheWrongNumberOfValues_whenParsing_thenThrows(String robotLine) {
    assertThatThrownBy(() -> parser.parse(List.of("5 3", robotLine, "F")))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 2: Expected a robot position such as '1 1 E'.");
  }

  @ParameterizedTest
  @ValueSource(strings = {"X", "n", "NE", "1"})
  void givenRobotOrientationThatIsNotNESOrW_whenParsing_thenThrowsNamingIt(String orientation) {
    assertThatThrownBy(() -> parser.parse(List.of("5 3", "1 1 " + orientation, "F")))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 2: '" + orientation + "' is not an orientation; use N, E, S or W.");
  }

  @Test
  void givenRobotCoordinateThatIsNotANumber_whenParsing_thenThrowsNamingIt() {
    assertThatThrownBy(() -> parser.parse(List.of("5 3", "a 1 N", "F")))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 2: 'a' is not a whole number.");
  }

  @ParameterizedTest
  @ValueSource(strings = {"6 1 N", "1 4 N", "-1 1 N", "1 -1 N"})
  void givenRobotStartingOutsideTheWorld_whenParsing_thenThrows(String robotLine) {
    String[] values = robotLine.split(" ");

    assertThatThrownBy(() -> parser.parse(List.of("5 3", robotLine, "F")))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 2: The robot starts at (" + values[0] + "," + values[1] + "), which is outside the world.");
  }

  @Test
  void givenRobotPositionWithNoInstructionLineAfterIt_whenParsing_thenThrowsNamingTheRobot() {
    assertThatThrownBy(() -> parser.parse(List.of("5 3", "1 1 N")))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 3: Missing the instructions for the robot on line 2.");
  }

  @Test
  void givenInstructionsOfOneHundredCharacters_whenParsing_thenThrows() {
    assertThatThrownBy(() -> parser.parse(List.of("5 3", "1 1 N", "F".repeat(100))))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 3: Instructions must be fewer than 100 characters.");
  }

  @ParameterizedTest
  @ValueSource(strings = {"FXF", "fff", "F F", "F1"})
  void givenInstructionWithNoCommand_whenParsing_thenThrowsNamingTheSymbol(String instructions) {
    char unknown = instructions.chars()
        .mapToObj(symbol -> (char) symbol)
        .filter(symbol -> "LRF".indexOf(symbol) < 0)
        .findFirst()
        .orElseThrow();

    assertThatThrownBy(() -> parser.parse(List.of("5 3", "1 1 N", instructions)))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 3: Unknown command '" + unknown + "'.")
        .hasCauseInstanceOf(UnknownCommandException.class);
  }

  @Test
  void givenErrorAfterBlankLines_whenParsing_thenTheMessageUsesTheRealLineNumber() {
    assertThatThrownBy(() -> parser.parse(List.of("", "5 3", "", "1 1 X", "F")))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 4: 'X' is not an orientation; use N, E, S or W.");
  }

  @Test
  void givenErrorInALaterRobot_whenParsing_thenTheMessageNamesItsLine() {
    assertThatThrownBy(() -> parser.parse(List.of("5 3", "1 1 E", "F", "9 9 N", "F")))
        .isInstanceOf(InvalidInputException.class)
        .hasMessage("Line 4: The robot starts at (9,9), which is outside the world.");
  }

  @Test
  void givenRegistryWithAnExtraCommand_whenParsing_thenItsSymbolIsAccepted() {
    InputParser extended = new InputParser(CommandRegistry.standard().with('B', (robot, world) -> robot));

    Mission mission = extended.parse(List.of("5 3", "1 1 N", "FBF"));

    assertThat(mission.robots()).containsExactly(robotOrders(1, 1, Orientation.N, "FBF"));
  }

  @Test
  void givenNullLines_whenParsing_thenThrows() {
    assertThatThrownBy(() -> parser.parse(null))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("lines");
  }

  @Test
  void givenNullRegistry_whenCreating_thenThrows() {
    assertThatThrownBy(() -> new InputParser(null))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("registry");
  }

  private static RobotOrders robotOrders(int x, int y, Orientation orientation, String instructions) {
    return new RobotOrders(new Robot(new Position(x, y), orientation), instructions);
  }
}
