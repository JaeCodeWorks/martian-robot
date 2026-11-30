package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import org.example.exception.InvalidInputException;

/**
 * The command-line front end of the Martian Robots application.
 * <p>
 * Reads the mission from the file named by the single argument, or from standard input when there is none, and prints
 * one report line per robot. The exit status is 0 on success, 1 if the input is invalid and 2 if the input cannot be
 * read or the arguments are wrong. Running the mission itself is left to {@link MissionRunner}.
 * </p>
 */
public final class MartianRobot {

    private static final int STATUS_OK = 0;
    private static final int STATUS_INVALID_INPUT = 1;
    private static final int STATUS_UNREADABLE_INPUT = 2;

    private final MissionRunner runner;

    public MartianRobot(MissionRunner runner) {
        this.runner = Objects.requireNonNull(runner, "runner");
    }

    public static void main(String[] args) {
        int status = new MartianRobot(MissionRunner.standard()).runCommandLine(args, System.in, System.out, System.err);
        if (status != STATUS_OK) {
            System.exit(status);
        }
    }

    /**
     * The command-line behaviour, separated from {@link #main(String[])} so it can be tested without ending the JVM.
     *
     * @param args the command-line arguments: at most one input file
     * @param in   standard input, read when there is no file argument
     * @param out  receives the report lines
     * @param err  receives error messages
     * @return the exit status
     */
    int runCommandLine(String[] args, InputStream in, PrintStream out, PrintStream err) {
        if (args.length > 1) {
            err.println("Usage: martian-robot [input-file]");
            return STATUS_UNREADABLE_INPUT;
        }

        try {
            String input = args.length == 1
                    ? Files.readString(Path.of(args[0]))
                    : new String(in.readAllBytes(), StandardCharsets.UTF_8);
            runner.run(input.lines().toList()).forEach(out::println);
            return STATUS_OK;

        } catch (InvalidInputException e) {
            err.println("Invalid input. " + e.getMessage());
            return STATUS_INVALID_INPUT;

        } catch (IOException e) {
            err.println("Could not read the input: " + e);
            return STATUS_UNREADABLE_INPUT;
        }
    }
}
