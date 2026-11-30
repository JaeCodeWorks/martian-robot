package org.example.exception;

/**
 * Thrown when the mission input is malformed, naming the line that is at fault.
 */
public final class InvalidInputException extends RuntimeException {

  public InvalidInputException(int lineNumber, String detail) {
    super("Line " + lineNumber + ": " + detail);
  }

  public InvalidInputException(int lineNumber, String detail, Throwable cause) {
    super("Line " + lineNumber + ": " + detail, cause);
  }
}
