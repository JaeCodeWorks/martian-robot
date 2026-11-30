package org.example.domain;

/**
 * A grid coordinate. Immutable; carries no bounds,
 * so it can also describe a point just off the world.
 *
 * @param x the x-coordinate, increasing to the east
 * @param y the y-coordinate, increasing to the north
 */
public record Position(int x, int y) {

}
