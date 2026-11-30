package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The cases the brief names, run through the whole application from input text to report lines.
 * Each test reads as one sentence of the brief.
 */
class MissionRulesIntTest {

  // --- Lost robots ---

  @ParameterizedTest
  @CsvSource({"2 3 N, '2 3 N LOST'", "5 1 E, '5 1 E LOST'", "2 0 S, '2 0 S LOST'", "0 1 W, '0 1 W LOST'"})
  void givenARobotOnAnEdgeFacingOut_whenItMovesForward_thenItIsLostAtItsLastPosition(String start, String expected) {
    List<String> reports = run("5 3", start, "F");

    assertThat(reports).containsExactly(expected);
  }

  @ParameterizedTest
  @CsvSource({"5 3 N, '5 3 N LOST'", "5 3 E, '5 3 E LOST'", "0 0 S, '0 0 S LOST'", "0 0 W, '0 0 W LOST'"})
  void givenARobotInACornerFacingOut_whenItMovesForward_thenItIsLostAtTheCorner(String start, String expected) {
    List<String> reports = run("5 3", start, "F");

    assertThat(reports).containsExactly(expected);
  }

  @Test
  void givenARobotThatDrivesOffTheWorld_whenItHasInstructionsLeft_thenTheyAreNotExecuted() {
    List<String> reports = run("5 3", "2 3 N", "FRRFFFLL");

    assertThat(reports).containsExactly("2 3 N LOST");
  }

  @Test
  void givenARobotThatWalksAlongAnEdge_whenItNeverLeavesTheWorld_thenItIsNotLost() {
    List<String> reports = run("5 3", "0 0 E", "FFFFF");

    assertThat(reports).containsExactly("5 0 E");
  }

  @Test
  void givenAWorldOfASinglePoint_whenARobotMovesForward_thenItIsLost() {
    List<String> reports = run("0 0", "0 0 N", "F");

    assertThat(reports).containsExactly("0 0 N LOST");
  }

  // --- Scent ---

  @Test
  void givenARobotWasLostAtAPoint_whenALaterRobotTakesTheSameStep_thenItIsNotLost() {
    List<String> reports = run("5 3", "2 3 N", "F", "2 3 N", "F");

    assertThat(reports).containsExactly("2 3 N LOST", "2 3 N");
  }

  @Test
  void givenAScentAtAPoint_whenALaterRobotIsToldToMoveOffTheWorldThere_thenOnlyThatMoveIsIgnored() {
    List<String> reports = run("5 3", "2 3 N", "F", "2 3 N", "FRF");

    assertThat(reports).containsExactly("2 3 N LOST", "3 3 E");
  }

  @Test
  void givenAScentAtOnePoint_whenALaterRobotMovesOffTheWorldFromAnotherPoint_thenItIsStillLost() {
    List<String> reports = run("5 3", "2 3 N", "F", "3 3 N", "F");

    assertThat(reports).containsExactly("2 3 N LOST", "3 3 N LOST");
  }

  @Test
  void givenAScentAtAPoint_whenALaterRobotMovesAwayFromItIntoTheWorld_thenTheScentDoesNotStopIt() {
    List<String> reports = run("5 3", "2 3 N", "F", "2 3 S", "F");

    assertThat(reports).containsExactly("2 3 N LOST", "2 2 S");
  }

  @Test
  void givenAScentAtACorner_whenALaterRobotFacesTheOtherWayOffTheWorldThere_thenThatMoveIsIgnoredToo() {
    List<String> reports = run("5 3", "5 3 N", "F", "5 3 E", "F");

    assertThat(reports).containsExactly("5 3 N LOST", "5 3 E");
  }

  @Test
  void givenSeveralRobotsFollowingTheSameRoute_whenTheFirstIsLost_thenEveryOtherIsSpared() {
    List<String> reports = run("5 3", "2 3 N", "F", "2 3 N", "F", "2 3 N", "F");

    assertThat(reports).containsExactly("2 3 N LOST", "2 3 N", "2 3 N");
  }

  @Test
  void givenTheSameMissionRunTwice_whenRunningTheSecondTime_thenItStartsWithoutScents() {
    MissionRunner runner = MissionRunner.standard();
    List<String> input = List.of("5 3", "2 3 N", "F");

    runner.run(input);

    assertThat(runner.run(input)).containsExactly("2 3 N LOST");
  }

  // --- The brief's own sample, and its robots one at a time ---

  @Test
  void givenTheThirdSampleRobotOnAFreshWorld_whenRunningIt_thenItIsLostWhereTheSecondRobotWas() {
    List<String> reports = run("5 3", "0 3 W", "LLFFFLFLFL");

    assertThat(reports).containsExactly("3 3 N LOST");
  }

  @Test
  void givenTheThirdSampleRobotAfterTheSecond_whenRunningThem_thenItsMoveOffTheWorldIsIgnored() {
    List<String> reports = run("5 3", "3 2 N", "FRRFLLFFRRFLL", "0 3 W", "LLFFFLFLFL");

    assertThat(reports).containsExactly("3 3 N LOST", "2 3 S");
  }

  // --- Instructions and input ---

  @Test
  void givenARobotWithNoInstructions_whenRunning_thenItReportsItsStartingPosition() {
    List<String> reports = run("5 3", "1 1 N", "");

    assertThat(reports).containsExactly("1 1 N");
  }

  @Test
  void givenTheLongestAllowedInstructions_whenRunning_thenTheRobotRunsThemAll() {
    List<String> reports = run("50 50", "0 0 N", "F".repeat(99));

    assertThat(reports).containsExactly("0 50 N LOST");
  }

  @Test
  void givenNoRobotsAtAll_whenRunning_thenThereIsNothingToReport() {
    assertThat(run("5 3")).isEmpty();
  }

  private static List<String> run(String... inputLines) {
    return MissionRunner.standard().run(List.of(inputLines));
  }
}
