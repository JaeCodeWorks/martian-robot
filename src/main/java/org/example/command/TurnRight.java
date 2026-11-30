package org.example.command;

import org.example.domain.Robot;
import org.example.domain.World;

/**
 * The {@code R} instruction: turn 90 degrees to the right, staying on the same grid point.
 */
public final class TurnRight implements Command {

  @Override
  public Robot apply(Robot robot, World world) {
    return robot.withOrientation(robot.orientation().right());
  }
}
