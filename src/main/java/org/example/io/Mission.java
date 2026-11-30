package org.example.io;

import org.example.domain.World;

import java.util.List;
import java.util.Objects;

/**
 * Everything the input describes: the world, and the robots to send onto it in order.
 *
 * @param world  the world, with no scents yet
 * @param robots the robots in input order; each runs to completion before the next starts
 */
public record Mission(World world, List<RobotOrders> robots) {

  public Mission {
    Objects.requireNonNull(world, "world");
    robots = List.copyOf(Objects.requireNonNull(robots, "robots"));
  }
}
