package org.example.command;

import org.example.exception.UnknownCommandException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Maps instruction symbols to the {@link Command} that carries them out.
 * <p>
 * Immutable. {@link #standard()} knows the three instructions of the brief. A new instruction type is added by
 * implementing {@link Command} and registering it with {@link #with(char, Command)}; nothing else changes.
 * </p>
 */
public final class CommandRegistry {

  private final Map<Character, Command> commands;

  private CommandRegistry(Map<Character, Command> commands) {
    this.commands = Map.copyOf(commands);
  }

  /** Returns a registry with {@code L}, {@code R} and {@code F}. */
  public static CommandRegistry standard() {
    return new CommandRegistry(Map.of(
        'L', new TurnLeft(),
        'R', new TurnRight(),
        'F', new MoveForward()));
  }

  /**
   * Returns a copy of this registry that also knows {@code symbol}. This registry is not modified.
   *
   * @param symbol  the instruction symbol
   * @param command the command to run for that symbol
   * @return the extended registry
   * @throws IllegalArgumentException if a command is already registered for the symbol
   */
  public CommandRegistry with(char symbol, Command command) {
    Objects.requireNonNull(command, "command");

    if (commands.containsKey(symbol)) {
      throw new IllegalArgumentException(String.format("A command is already registered for '%s'.", symbol));
    }

    Map<Character, Command> extended = new HashMap<>(commands);
    extended.put(symbol, command);
    return new CommandRegistry(extended);
  }

  /**
   * Looks up the command for an instruction symbol. Symbols are case-sensitive.
   *
   * @param symbol the instruction symbol
   * @return the command registered for the symbol
   * @throws UnknownCommandException if no command is registered for the symbol
   */
  public Command commandFor(char symbol) {
    Command command = commands.get(symbol);

    if (command == null) {
      throw new UnknownCommandException(symbol);
    }
    return command;
  }
}
