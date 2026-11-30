package org.example.command;

import org.example.exception.UnknownCommandException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommandRegistryTest {

  private static final Command NO_OP = (robot, world) -> robot;

  private final CommandRegistry registry = CommandRegistry.standard();

  @Test
  void givenStandardRegistry_whenLookingUpL_thenReturnsTurnLeft() {
    assertThat(registry.commandFor('L'))
            .isInstanceOf(TurnLeft.class);
  }

  @Test
  void givenStandardRegistry_whenLookingUpR_thenReturnsTurnRight() {
    assertThat(registry.commandFor('R'))
            .isInstanceOf(TurnRight.class);
  }

  @Test
  void givenStandardRegistry_whenLookingUpF_thenReturnsMoveForward() {
    assertThat(registry.commandFor('F'))
            .isInstanceOf(MoveForward.class);
  }

  @ParameterizedTest
  @ValueSource(chars = {'X', 'l', 'r', 'f', '1', ' '})
  void givenSymbolWithNoCommand_whenLookingItUp_thenThrowsUnknownCommand(char symbol) {
    assertThatThrownBy(() -> registry.commandFor(symbol))
        .isInstanceOf(UnknownCommandException.class)
        .hasMessage("Unknown command '" + symbol + "'.");
  }

  @Test
  void givenNewSymbol_whenAddingACommand_thenTheExtendedRegistryKnowsIt() {
    CommandRegistry extended = registry.with('B', NO_OP);

    assertThat(extended.commandFor('B')).isSameAs(NO_OP);
    assertThat(extended.commandFor('F')).isInstanceOf(MoveForward.class);
  }

  @Test
  void givenNewSymbol_whenAddingACommand_thenTheOriginalRegistryIsNotModified() {
    registry.with('B', NO_OP);

    assertThatThrownBy(() -> registry.commandFor('B'))
        .isInstanceOf(UnknownCommandException.class);
  }

  @ParameterizedTest
  @ValueSource(chars = {'L', 'R', 'F'})
  void givenSymbolAlreadyRegistered_whenAddingACommand_thenThrows(char symbol) {
    assertThatThrownBy(() -> registry.with(symbol, NO_OP))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("A command is already registered for '" + symbol + "'.");
  }

  @Test
  void givenNullCommand_whenAddingIt_thenThrows() {
    assertThatThrownBy(() -> registry.with('B', null))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("command");
  }
}
