package org.example.io;

import org.example.command.CommandRegistry;
import org.example.domain.Orientation;
import org.example.domain.Position;
import org.example.domain.Robot;
import org.example.domain.World;
import org.example.exception.InvalidInputException;
import org.example.exception.UnknownCommandException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Reads the mission input: the world on the first line, then two lines per robot, a start position and its instructions.
 * <p>
 * Blank lines are ignored wherever a world or a robot position is expected, so leading, trailing and separating blank
 * lines are harmless. A blank line where a robot's instructions are expected means the robot has none. Everything is
 * validated before anything runs, and every error names the line at fault.
 * </p>
 */
public final class InputParser {

  private static final int MAX_COORDINATE = 50;
  private static final int INSTRUCTION_LENGTH_LIMIT = 100;
  private static final String WORLD_FORMAT_MESSAGE = "Expected the upper-right coordinates of the world, such as '5 3'.";

  private final CommandRegistry registry;

  /**
   * Creates a parser.
   *
   * @param registry the commands whose symbols are valid in an instruction line
   */
  public InputParser(CommandRegistry registry) {
    this.registry = Objects.requireNonNull(registry, "registry");
  }

  /**
   * Parses the input lines.
   *
   * @param lines the input, one element per line
   * @return the world and the robots to send onto it
   * @throws InvalidInputException if any line is malformed, or a robot starts outside the world
   */
  public Mission parse(List<String> lines) {
    Objects.requireNonNull(lines, "lines");
    LineQueue queue = new LineQueue(lines);

    World world = parseWorld(queue);
    List<RobotOrders> robots = new ArrayList<>();
    Line positionLine = queue.nextNonBlank();

    while (positionLine != null) {
      robots.add(parseRobot(positionLine, queue, world));
      positionLine = queue.nextNonBlank();
    }

    return new Mission(world, robots);
  }

  /**
   * Reads the upper-right coordinates of the world.
   *
   * @param queue the remaining input
   * @return the world, with no scents
   * @throws InvalidInputException if the line is missing, is not two whole numbers, or is out of range
   */
  private World parseWorld(LineQueue queue) {
    Line line = queue.nextNonBlank();

    if (line == null) {
      throw new InvalidInputException(queue.endLineNumber(), WORLD_FORMAT_MESSAGE);
    }

    String[] tokens = line.tokens();
    if (tokens.length != 2) {
      throw new InvalidInputException(line.number(), WORLD_FORMAT_MESSAGE);
    }

    int maxX = parseNumber(tokens[0], line.number());
    int maxY = parseNumber(tokens[1], line.number());
    if (maxX < 0 || maxX > MAX_COORDINATE || maxY < 0 || maxY > MAX_COORDINATE) {
      throw new InvalidInputException(
              line.number(),
              String.format("World coordinates must be between 0 and %s.", MAX_COORDINATE));
    }

    return new World(maxX, maxY);
  }

  /**
   * Reads one robot: its start position, then its instructions.
   *
   * @param positionLine the line holding the start position
   * @param queue        the remaining input, whose next line holds the instructions
   * @param world        the world the robot must start on
   * @return the robot and its instructions
   * @throws InvalidInputException if the position or instructions are malformed, or the robot starts outside the world
   */
  private RobotOrders parseRobot(Line positionLine, LineQueue queue, World world) {
    String[] tokens = positionLine.tokens();
    if (tokens.length != 3) {
      throw new InvalidInputException(positionLine.number(), "Expected a robot position such as '1 1 E'.");
    }

    Position position = new Position(
        parseNumber(tokens[0], positionLine.number()),
        parseNumber(tokens[1], positionLine.number()));
    Orientation orientation = parseOrientation(tokens[2], positionLine.number());
    if (!world.contains(position)) {
      throw new InvalidInputException(positionLine.number(),
          String.format("The robot starts at (%s,%s), which is outside the world.", position.x(), position.y()));
    }

    Line instructionLine = queue.next();
    if (instructionLine == null) {
      throw new InvalidInputException(positionLine.number() + 1,
          String.format("Missing the instructions for the robot on line %s.", positionLine.number()));
    }

    validateInstructions(instructionLine);
    return new RobotOrders(new Robot(position, orientation), instructionLine.text());
  }

  /**
   * Checks the length of an instruction line and that every symbol has a command.
   *
   * @param line the instruction line
   * @throws InvalidInputException if the line is too long or holds an unknown symbol
   */
  private void validateInstructions(Line line) {
    if (line.text().length() >= INSTRUCTION_LENGTH_LIMIT) {
      throw new InvalidInputException(line.number(),
          String.format("Instructions must be fewer than %s characters.", INSTRUCTION_LENGTH_LIMIT));
    }

    for (char symbol : line.text().toCharArray()) {
      try {
        registry.commandFor(symbol);
      } catch (UnknownCommandException e) {
        throw new InvalidInputException(line.number(), e.getMessage(), e);
      }
    }
  }

  /**
   * Parses a whole number.
   *
   * @param token      the text to parse
   * @param lineNumber the line the token came from
   * @return the number
   * @throws InvalidInputException if the token is not a whole number
   */
  private static int parseNumber(String token, int lineNumber) {
    try {
      return Integer.parseInt(token);
    } catch (NumberFormatException e) {
      throw new InvalidInputException(lineNumber, String.format("'%s' is not a whole number.", token), e);
    }
  }

  /**
   * Parses an orientation letter. Only the capitals {@code N}, {@code E}, {@code S} and {@code W} are accepted.
   *
   * @param token      the text to parse
   * @param lineNumber the line the token came from
   * @return the orientation
   * @throws InvalidInputException if the token is not an orientation
   */
  private static Orientation parseOrientation(String token, int lineNumber) {
    for (Orientation orientation : Orientation.values()) {
      if (orientation.name().equals(token)) {
        return orientation;
      }
    }
    throw new InvalidInputException(lineNumber, String.format("'%s' is not an orientation; use N, E, S or W.", token));
  }

  /** One input line, trimmed, with its 1-based position in the input. */
  private record Line(int number, String text) {

    String[] tokens() {
      return text.split("\\s+");
    }
  }

  /** Hands out the input lines one at a time, remembering their line numbers. */
  private static final class LineQueue {

    private final List<String> lines;
    private int index;

    LineQueue(List<String> lines) {
      this.lines = lines;
    }

    /** Returns the next line, blank or not,
     * or {@code null} when the input is exhausted.
     * */
    Line next() {
      if (index >= lines.size()) {
        return null;
      }
      Line line = new Line(index + 1, lines.get(index).trim());
      index++;
      return line;
    }

    /** Returns the next line that is not blank,
     * or {@code null} when only blank lines remain.
     * */
    Line nextNonBlank() {
      Line line = next();
      while (line != null && line.text().isEmpty()) {
        line = next();
      }
      return line;
    }

    /** The line number just past the end of the input. */
    int endLineNumber() {
      return lines.size() + 1;
    }
  }
}
