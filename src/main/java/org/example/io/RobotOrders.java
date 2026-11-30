package org.example.io;

import org.example.domain.Robot;

import java.util.Objects;

/**
 * One robot of the mission: where it starts and the instructions it is sent.
 *
 * @param robot        the robot at its starting position, on the world
 * @param instructions the instruction symbols to run, such as {@code "RFRFRFRF"}; may be empty
 */
public record RobotOrders(Robot robot, String instructions) {

  public RobotOrders {
    Objects.requireNonNull(robot, "robot");
    Objects.requireNonNull(instructions, "instructions");
  }
}
