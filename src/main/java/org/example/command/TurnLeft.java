package org.example.command;

import org.example.domain.Robot;
import org.example.domain.World;

/**
 * The {@code L} instruction: turn 90 degrees to the left, staying on the same grid point.
 */
public final class TurnLeft implements Command {

  @Override
  public Robot apply(Robot robot, World world) {
    return robot.withOrientation(robot.orientation().left());
  }
}
