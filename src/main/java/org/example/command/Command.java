package org.example.command;

import org.example.domain.Robot;
import org.example.domain.World;

/**
 * A single instruction a robot can follow.
 * <p>
 * Implementations are stateless and return a new {@link Robot} rather than modifying the one they are given.
 * New instruction types are added by implementing this interface.
 * </p>
 */
public interface Command {

  /**
   * Applies this instruction to a robot.
   *
   * @param robot the robot before the instruction
   * @param world the world the robot is on
   * @return the robot after the instruction
   */
  Robot apply(Robot robot, World world);
}
