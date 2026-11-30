package org.example.exception;


public final class UnknownCommandException extends RuntimeException {

  public UnknownCommandException(char symbol) {
    super(String.format("Unknown command '%s'.", symbol));
  }
}
