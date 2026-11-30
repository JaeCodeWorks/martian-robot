# Martian Robots

A small Java program that moves robots around a rectangular, bounded grid on Mars and reports where each one ends up.
A robot that walks off the edge is lost, but it leaves a scent that stops later robots falling off at the same grid point.

- Reads a world and a list of robots with instructions from a file or standard input
- Runs the robots one after another, applying turns, moves and the scent rule
- Prints each robot's final position, with `LOST` if it fell off the world

## Requirements

- JDK 25 or newer. The Maven wrapper downloads Maven on first use, so an internet connection is needed once.
- No frameworks and no runtime dependencies. Tests use JUnit 6 and AssertJ.

## Build, run and test

macOS and Linux:

```bash
./mvnw test
./mvnw package
java -jar target/martian-robot.jar examples/sample-input.txt
java -jar target/martian-robot.jar < examples/sample-input.txt
```

Windows (PowerShell):

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
java -jar target\martian-robot.jar examples\sample-input.txt
Get-Content examples\sample-input.txt | java -jar target\martian-robot.jar
```

`test` compiles and runs the tests, and `package` also builds `target/martian-robot.jar`. In cmd, drop the leading `.\`;
`<` works there for standard input.

No internet? On macOS or Linux a JDK alone is enough to compile and run the program:

```bash
javac -d out $(find src/main/java -name '*.java')
java -cp out org.example.MartianRobot examples/sample-input.txt
```

The program reads the mission from the file given as the only argument, or from standard input when there is none, and
prints one report line per robot.

| Exit status | Meaning |
|---|---|
| 0 | Success |
| 1 | Invalid input. The message names the line, and nothing is printed to standard output. |
| 2 | The file cannot be read, or there is more than one argument |

### Example

`examples/sample-input.txt`:

```text
5 3
1 1 E
RFRFRFRF
3 2 N
FRRFLLFFRRFLL
0 3 W
LLFFFLFLFL
```

Output (`examples/sample-output.txt`):

```text
1 1 E
3 3 N LOST
2 3 S
```

The third robot would have fallen off at the same point as the second, but the second robot's scent makes it ignore
that one move and carry on.

### Input format

- The first line is the upper-right corner of the world, such as `5 3`. The lower-left corner is always `0 0`.
- Each robot then takes two lines: its start position (`x y O`, where `O` is `N`, `E`, `S` or `W`) and its
  instructions (`L`, `R` and `F`).
- Coordinates are 0 to 50, and an instruction line must be under 100 characters. A blank instruction line means the
  robot does nothing.

### Using your own input

Save a mission in that format anywhere you like, for example `my-mission.txt`, and run it. The path is relative to the
folder you run the command from.

macOS and Linux:

```bash
java -jar target/martian-robot.jar my-mission.txt
java -jar target/martian-robot.jar < my-mission.txt
```

Windows (PowerShell):

```powershell
java -jar target\martian-robot.jar my-mission.txt
Get-Content my-mission.txt | java -jar target\martian-robot.jar
```

To keep it with the project, put it in `examples/`.

### Try it

To try some instructions without creating a file, pipe a mission in. Each line is a line of input: the world, then a
robot's position, then its instructions.

macOS and Linux:

```bash
printf '5 3\n2 3 N\nF\n2 3 N\nF\n' | java -jar target/martian-robot.jar
```

Windows (PowerShell):

```powershell
"5 3","2 3 N","F","2 3 N","F" | java -jar target\martian-robot.jar
```

| Mission | Output | What it shows |
|---|---|---|
| `5 3`, `2 3 N`, `F`, `2 3 N`, `F` | `2 3 N LOST`, then `2 3 N` | The first robot is lost, and its scent protects the second |
| `5 3`, `1 1 E`, `RFRFRFRF` | `1 1 E` | A robot that stays on the world |
| `5 3`, `1 1 E`, `RFXF` | `Invalid input. Line 3: Unknown command 'X'.` | A typo is rejected with its line number, and nothing runs |

## How it works

The input is parsed completely before anything runs. Then each robot runs to completion, one after another, on the same
world, so a scent left by one robot is there for the next.

```text
org.example
├── MartianRobot          command-line front end: reads the file or stdin, prints, sets the exit status
├── MissionRunner         runs a mission: parse, run each robot on one world, format
├── domain                the model
│   ├── Orientation         N, E, S, W: knows how to turn and how a step changes the coordinates
│   ├── Position            an x, y grid coordinate (may be off the world)
│   ├── Robot               position + orientation + lost flag; immutable
│   └── World               the bounds, and the scents left by lost robots (the only mutable state)
├── command               the instructions
│   ├── Command             the extension point: Robot apply(Robot, World)
│   ├── TurnLeft, TurnRight, MoveForward
│   └── CommandRegistry     maps a symbol (L, R, F) to its Command
├── simulation
│   └── Simulator           runs one robot through an instruction string
├── io                    text in, text out
│   ├── InputParser         lines to a Mission, with line-numbered errors
│   ├── Mission, RobotOrders   the parsed input
│   └── OutputFormatter     a robot to "x y O" or "x y O LOST"
└── exception             InvalidInputException, UnknownCommandException
```

Dependencies run one way: `MartianRobot` to `MissionRunner` to `io` and `simulation` to `command` to `domain`.
The domain knows nothing about text.

### Adding a new instruction

The brief says more command types may be needed, so this is the one place designed for change. Say a robot should
be able to reverse with `B`:

1. Write the command in `org.example.command`:

```java
public final class MoveBackward implements Command {

  @Override
  public Robot apply(Robot robot, World world) {
    // same rules as MoveForward, but in the opposite direction
  }
}
```

2. Register it in `CommandRegistry.standard()`, so the program accepts `B` in its input:

```java
return new CommandRegistry(Map.of(
    'L', new TurnLeft(),
    'R', new TurnRight(),
    'F', new MoveForward(),
    'B', new MoveBackward()));
```

3. Add a unit test for the command, and an end-to-end case in `MissionRulesIntTest`.

The registry is shared by the parser and the simulator, so nothing else changes: `B` becomes valid in the input, and a
typo such as `X` is still rejected.

To try a command without editing `standard()`, for example in a test, build a runner from an extended registry. `with`
refuses a symbol that is already registered, so an extension cannot quietly change what `L`, `R` or `F` mean.

```java
MissionRunner runner = new MissionRunner(CommandRegistry.standard().with('B', new MoveBackward()));
```

## Decisions and assumptions

The brief leaves a few things open. These are the choices I made, and why.

- **A scent belongs to a grid point, not a direction**, because the brief says a move off the world "from a grid point
  from which a robot has been previously lost" is ignored.
- **The scent is left at the last position on the world.** A lost robot keeps that position and ignores its remaining
  instructions.
- **An ignored move does not stop the robot.** Only that move is skipped; its later instructions still run.
- **A robot that starts outside the world is invalid input**, not already lost, because treating it as lost would hide a
  data error.
- **An unknown instruction is an error**, not skipped, because skipping `X` or `f` could silently change the result.
- **Input is case-sensitive**, but extra spaces, tabs, Windows line endings and blank lines are ignored. A blank
  instruction line means that robot has none.
- **The brief's limits are enforced:** coordinates 0 to 50, and instructions under 100 characters.
- **Everything is immutable except the scents.** They live in `World` because they belong to the planet, not to a robot.
- **No service layer, framework or dependencies.** There is nothing to coordinate, and `MissionRunner` strings the steps
  together.

The brief's sample output ends with `2 3` for the third robot. The program prints `2 3 S`. Every report includes the
orientation, so I take the missing `S` to be a typo in the brief.

## Trade-offs

| Choice | What it buys | What it costs |
|---|---|---|
| Scents keyed by grid point only | Matches the brief's wording; the scent is just a set of points | At a corner, a scent left going one way also blocks the other. Keying by point and direction would be a small change in `World` and `MoveForward`. |
| Scent held in `World`, the one mutable piece | Robots stay immutable, and the scent is naturally shared with later robots | `MoveForward` has a side effect when it loses a robot, so commands are not pure |
| Parse and validate everything before running | No partial output; every error names its line | Stops at the first error, and holds the whole input in memory |
| Strict, case-sensitive input | A typo such as `f` or `n` is caught, not silently skipped | Less forgiving of hand-written files |
| A `Command` interface plus a registry | A new instruction is one class and one line in the registry | A little more structure than a `switch` for three instructions |

## Testing

Run `./mvnw test`. Many of the tests are parameterised.

- Each class has unit tests next to it: turning, movement, the world's bounds, scents, the registry, the parser and the
  formatter.
- `MissionRulesIntTest` and `MissionRunnerIntTest` are integration tests that run the real program end to end, with no
  mocks. The first runs the cases the brief names, from input text to report lines. The second runs the brief's sample
  as the acceptance test.
- `MartianRobotTest` covers the command line: file and standard input, error messages and exit statuses.
- Tests are named `givenX_whenY_thenZ`, so a failing test reads as a sentence. Integration tests end in `IntTest`; the
  rest are unit tests.

### Edge cases tested

This list is not exhaustive. Known gaps are under "What I did not do".

**Lost robots**

- Lost off each of the four edges and at each corner, reporting its last position
- A lost robot ignores its remaining instructions
- Reaching an edge, or walking along one, is not lost

**Scent**

- A later robot taking the same step is not lost
- Only the move off the world is ignored; the rest of that robot's instructions still run
- A scent does not block moves into the world, or protect other grid points
- Scents do not carry over between runs

**Input**

- Empty instructions, extra whitespace, blank lines and Windows line endings
- Malformed input is rejected with its line number

## What I did not do

- **Report every input error at once.** The parser stops at the first one. Collecting them would be friendlier for large
  inputs but is more machinery than the brief needs.
- **Make the scent policy configurable** (point, or point and direction). It is a one-line decision today.
- **Property-based tests**, for example that four turns return to the start, or that a robot is never left outside the
  world unless it is lost.
- **Robots colliding, obstacles, or other grid shapes.** None of these was asked for.
- **A byte order mark at the start of an input file.** It is rejected with a confusing message about the first number.
  Stripping it would be a one-line change in the parser.
- **CI and a container image.** Given more time I would add a GitHub Actions build and test run.
- **Friendlier I/O errors.** An unreadable file prints the underlying Java exception name.

## How I used AI

I used Claude Code as a pair programmer throughout: to talk through the problem and the edge cases, to draft the classes
and tests in small steps, and to keep the style and naming consistent. I decided the structure, the names and every
behavioural choice above, and read and reworked the code at each step.
