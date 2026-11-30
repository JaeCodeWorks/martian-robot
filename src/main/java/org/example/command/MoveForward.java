package org.example.command;

import org.example.domain.Position;
import org.example.domain.Robot;
import org.example.domain.World;

/**
 * The {@code F} instruction: move one grid point in the direction the robot faces.
 * <p>
 * A move that would leave the world loses the robot, which stays on the last grid point it occupied and leaves a
 * scent there. If a robot has already been lost from that grid point, the move is ignored instead and the robot
 * carries on with its remaining instructions.
 * </p>
 */
public final class MoveForward implements Command {

  @Override
  public Robot apply(Robot robot, World world) {
    Position target = new Position(
        robot.position().x() + robot.orientation().getDx(),
        robot.position().y() + robot.orientation().getDy());

    if (world.contains(target)) {
      return robot.withPosition(target);
    }

    if (world.hasScent(robot.position())) {
      return robot;
    }

    world.leaveScent(robot.position());
    return robot.markedLost();
  }
}
