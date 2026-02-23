package com.wildwest;

import java.util.OptionalLong;

/** Starts with the simulation. */
public class Main {

    public static void main(String[] args) {
        if (args.length < 1) {
            printUsageAndExit();
        }

        int numberOfCowboys = parseInt(args[0], "numberOfCowboys");
        if (numberOfCowboys < 2) {
            System.out.println("numberOfCowboys must be at least 2.");
            System.exit(1);
        }

        OptionalLong seed = OptionalLong.empty();
        if (args.length >= 2) {
            seed = OptionalLong.of(parseLong(args[1], "seed"));
        }

        ShootoutGame game = new ShootoutGame(numberOfCowboys, seed);
        ShootoutGame.Result result = game.run();

        System.out.println();
        System.out.println("Protocol file: " + result.protocolFile().toAbsolutePath());
        System.out.println("SHA256 checksum: " + result.sha256Hex());

        System.out.println();
        System.out.println("Fairness note:");
        System.out.println(game.fairnessNote());
    }

    private static void printUsageAndExit() {
        System.out.println("How to run:");
        System.out.println("  1) If you use the wrapper: ./gradlew run --args=\"10\"");
        System.out.println("  2) Optional seed:           ./gradlew run --args=\"10 12345\"");
        System.exit(1);
    }

    private static int parseInt(String raw, String name) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid " + name + ": " + raw);
            System.exit(1);
            return -1;
        }
    }

    private static long parseLong(String raw, String name) {
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid " + name + ": " + raw);
            System.exit(1);
            return -1L;
        }
    }
}