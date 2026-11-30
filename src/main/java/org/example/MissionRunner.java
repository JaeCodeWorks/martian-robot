package org.example;

import org.example.command.CommandRegistry;
import org.example.domain.Robot;
import org.example.exception.InvalidInputException;
import org.example.io.InputParser;
import org.example.io.Mission;
import org.example.io.OutputFormatter;
import org.example.io.RobotOrders;
import org.example.simulation.Simulator;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs a whole mission: parses the input, sends each robot onto the world in turn and reports where each one ended up.
 * <p>
 * The one registry it is given decides which instructions both the parser and the simulator understand. Robots run one
 * after another on the same world, so the scent of a lost robot protects the robots that follow it. Each call to
 * {@link #run(List)} starts with a fresh world, so scents never carry over between missions.
 * </p>
 */
public final class MissionRunner {

  private final InputParser parser;
  private final Simulator simulator;
  private final OutputFormatter formatter;

  /**
   * Creates a runner that understands the instructions in {@code registry}.
   *
   * @param registry the instructions the input may use
   */
  public MissionRunner(CommandRegistry registry) {
    this.parser = new InputParser(registry);
    this.simulator = new Simulator(registry);
    this.formatter = new OutputFormatter();
  }

  /** Returns a runner that understands the standard {@code L}, {@code R} and {@code F} instructions. */
  public static MissionRunner standard() {
    return new MissionRunner(CommandRegistry.standard());
  }

  /**
   * Runs a mission.
   *
   * @param inputLines the mission input, one element per line
   * @return one report line per robot, in input order
   * @throws InvalidInputException if the input is malformed
   */
  public List<String> run(List<String> inputLines) {
    Mission mission = parser.parse(inputLines);
    List<String> reports = new ArrayList<>();

    for (RobotOrders orders : mission.robots()) {
      Robot finalState = simulator.run(orders.robot(), orders.instructions(), mission.world());
      reports.add(formatter.format(finalState));
    }

    return reports;
  }
}
