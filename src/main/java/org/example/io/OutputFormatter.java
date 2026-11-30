package org.example.io;

import org.example.domain.Robot;

/**
 * Turns a robot's final state into its report line, such as {@code "1 1 E"} or {@code "3 3 N LOST"}.
 */
public final class OutputFormatter {

  /**
   * Formats a robot as {@code "x y O"}, followed by {@code " LOST"} if it fell off the world.
   *
   * @param robot the robot after its last instruction
   * @return the report line
   */
  public String format(Robot robot) {
    String report = robot.position().x() + " " + robot.position().y() + " " + robot.orientation();

    if (robot.lost()) {
      return report + " LOST";
    }

    return report;
  }
}
