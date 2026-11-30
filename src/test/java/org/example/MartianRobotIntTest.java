package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MartianRobotIntTest {

  private static final String SAMPLE_INPUT = "sample-input.txt";
  private static final String SAMPLE_OUTPUT = "sample-output.txt";

  private final MartianRobot application = new MartianRobot(MissionRunner.standard());
  private final ByteArrayOutputStream out = new ByteArrayOutputStream();
  private final ByteArrayOutputStream err = new ByteArrayOutputStream();

  @TempDir
  private Path tempDir;

  @Test
  void givenAFileArgument_whenRunningCommandLine_thenPrintsTheReportsAndSucceeds() throws IOException {
    Path file = Files.write(tempDir.resolve("mission.txt"), resourceLines(SAMPLE_INPUT));

    int status = runCommandLine(new String[] {file.toString()}, "");

    assertThat(status).isZero();
    assertThat(lines(out)).isEqualTo(resourceLines(SAMPLE_OUTPUT));
    assertThat(lines(err)).isEmpty();
  }

  @Test
  void givenNoArguments_whenRunningCommandLine_thenReadsStandardInput() throws IOException {
    int status = runCommandLine(new String[] {}, String.join("\n", resourceLines(SAMPLE_INPUT)));

    assertThat(status).isZero();
    assertThat(lines(out)).isEqualTo(resourceLines(SAMPLE_OUTPUT));
  }

  @Test
  void givenWindowsLineEndingsOnStandardInput_whenRunningCommandLine_thenReportsTheSameOutput() throws IOException {
    int status = runCommandLine(new String[] {}, String.join("\r\n", resourceLines(SAMPLE_INPUT)) + "\r\n");

    assertThat(status).isZero();
    assertThat(lines(out)).isEqualTo(resourceLines(SAMPLE_OUTPUT));
  }

  @Test
  void givenInvalidInput_whenRunningCommandLine_thenExplainsOnStandardErrorAndPrintsNoReports() {
    int status = runCommandLine(new String[] {}, "5 3\n1 1 X\nF\n");

    assertThat(status).isEqualTo(1);
    assertThat(lines(err)).containsExactly("Invalid input. Line 2: 'X' is not an orientation; use N, E, S or W.");
    assertThat(lines(out)).isEmpty();
  }

  @Test
  void givenARobotThatWouldReportBeforeALaterError_whenRunningCommandLine_thenNothingIsPrinted() {
    int status = runCommandLine(new String[] {}, "5 3\n1 1 E\nF\n9 9 N\nF\n");

    assertThat(status).isEqualTo(1);
    assertThat(lines(out)).isEmpty();
  }

  @Test
  void givenEmptyStandardInput_whenRunningCommandLine_thenAsksForTheWorld() {
    int status = runCommandLine(new String[] {}, "");

    assertThat(status).isEqualTo(1);
    assertThat(lines(err)).containsExactly("Invalid input. Line 1: Expected the upper-right coordinates of the world, such as '5 3'.");
  }

  @Test
  void givenAFileThatDoesNotExist_whenRunningCommandLine_thenReportsItCouldNotBeRead() {
    Path missing = tempDir.resolve("missing.txt");

    int status = runCommandLine(new String[] {missing.toString()}, "");

    assertThat(status).isEqualTo(2);
    assertThat(String.join("\n", lines(err))).startsWith("Could not read the input:");
    assertThat(lines(out)).isEmpty();
  }

  @Test
  void givenTwoArguments_whenRunningCommandLine_thenPrintsUsage() {
    int status = runCommandLine(new String[] {"a.txt", "b.txt"}, "");

    assertThat(status).isEqualTo(2);
    assertThat(lines(err)).containsExactly("Usage: martian-robot [input-file]");
  }

  @Test
  void givenNullRunner_whenCreating_thenThrows() {
    assertThatThrownBy(() -> new MartianRobot(null))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("runner");
  }

  private int runCommandLine(String[] args, String standardInput) {
    InputStream in = new ByteArrayInputStream(standardInput.getBytes(StandardCharsets.UTF_8));
    return application.runCommandLine(args, in, new PrintStream(out, true, StandardCharsets.UTF_8), new PrintStream(err, true, StandardCharsets.UTF_8));
  }

  private static List<String> lines(ByteArrayOutputStream stream) {
    return stream.toString(StandardCharsets.UTF_8).lines().toList();
  }

  private static List<String> resourceLines(String name) throws IOException {
    try (InputStream in = MartianRobotIntTest.class.getResourceAsStream("/" + name)) {
      assertThat(in).as("test resource " + name).isNotNull();
      return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
    }
  }
}
