package org.example.simulation;

import org.example.command.Command;
import org.example.command.CommandRegistry;
import org.example.domain.Robot;
import org.example.domain.World;
import org.example.exception.UnknownCommandException;

import java.util.List;
import java.util.Objects;

/**
 * Runs a robot through a string of instructions on a world.
 * <p>
 * Every symbol is looked up before anything is executed, so an unknown instruction is rejected without touching the
 * robot or the world's scents. Execution then stops at the first instruction after the robot is lost.
 * </p>
 */
public final class Simulator {

  private final CommandRegistry registry;

  public Simulator(CommandRegistry registry) {
    this.registry = Objects.requireNonNull(registry, "registry");
  }

  /**
   * Executes the instructions one after another.
   *
   * @param robot        the robot before the first instruction
   * @param instructions the instruction symbols, such as {@code "RFRFRFRF"}; may be empty
   * @param world        the world the robot is on; scents left by a lost robot are recorded on it
   * @return the robot after its last executed instruction
   * @throws UnknownCommandException if any symbol has no registered command
   */
  public Robot run(Robot robot, String instructions, World world) {
    Objects.requireNonNull(instructions, "instructions");

    List<Command> commands = instructions.chars()
        .mapToObj(symbol -> registry.commandFor((char) symbol))
        .toList();

    Robot current = robot;
    for (Command command : commands) {
      if (current.lost()) {
        break;
      }

      current = command.apply(current, world);
    }

    return current;
  }
}
