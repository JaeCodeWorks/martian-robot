package org.example.domain;

import java.util.Objects;

/**
 * The state of a robot at one moment: where it is, which way it faces and whether it has been lost.
 * <p>
 * Immutable. Commands never change a robot; they return a new one.
 * A lost robot keeps the last grid point it
 * occupied on the world, which is where its scent is left.
 * </p>
 *
 * @param position    the grid point the robot occupies, or occupied last if it is lost
 * @param orientation the direction the robot faces
 * @param lost        whether the robot has fallen off the edge of the world
 */
public record Robot(Position position, Orientation orientation, boolean lost) {

  public Robot {
    Objects.requireNonNull(position, "position");
    Objects.requireNonNull(orientation, "orientation");
  }

  /** Creates a robot that is still on the world. */
  public Robot(Position position, Orientation orientation) {
    this(position, orientation, false);
  }

  /** Returns a copy of this robot facing {@code newOrientation} at the same grid point. */
  public Robot withOrientation(Orientation newOrientation) {
    return new Robot(position, newOrientation, lost);
  }

  /** Returns a copy of this robot at {@code newPosition} with the same orientation. */
  public Robot withPosition(Position newPosition) {
    return new Robot(newPosition, orientation, lost);
  }

  /** Returns a copy of this robot marked as lost,
   * keeping its last grid point and orientation.
   * */
  public Robot markedLost() {
    return new Robot(position, orientation, true);
  }
}
