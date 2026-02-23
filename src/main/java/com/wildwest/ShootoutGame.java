package com.wildwest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import java.util.Random;

/** Runs the shootout and writes the JSON protocol. */
public class ShootoutGame {

    public record Result(Path protocolFile, String sha256Hex) {}

    private static final int startingHp = 10;

    private final int numberOfCowboys;
    private final OptionalLong seed;
    private final Random random;

    public ShootoutGame(int numberOfCowboys, OptionalLong seed) {
        this.numberOfCowboys = numberOfCowboys;
        this.seed = seed;
        this.random = seed.isPresent() ? new Random(seed.getAsLong()) : new Random();
    }

    public Result run() {
        List<Cowboy> circle = createCowboys(numberOfCowboys);

        int activeIndex = random.nextInt(circle.size());
        Cowboy startingCowboy = circle.get(activeIndex);

        ProtocolFile protocol = new ProtocolFile();
        protocol.createdAtIsoUtc = Instant.now().toString();
        protocol.startingCowboys = numberOfCowboys;
        protocol.randomSeedUsed = seed.isPresent() ? seed.getAsLong() : null;
        protocol.startingCowboyId = startingCowboy.id();

        System.out.println("Starting cowboys: " + numberOfCowboys);
        System.out.println("Starting cowboy: Cowboy#" + startingCowboy.id());
        System.out.println();

        int shotCounter = 0;

        while (circle.size() > 1) {
            Cowboy shooter = circle.get(activeIndex);

            int targetIndex = pickNeighborIndex(shooter, activeIndex, circle.size());
            Cowboy target = circle.get(targetIndex);

            int damage = randomDamage();
            target.takeDamage(damage);

            shotCounter++;

            boolean targetDied = !target.isAlive();
            int hpAfter = target.hp();

            System.out.println(formatShotLine(shotCounter, shooter, target, damage, hpAfter, targetDied));

            if (targetDied) {
                circle.remove(targetIndex);

                if (targetIndex < activeIndex) {
                    activeIndex--;
                }

                if (activeIndex >= circle.size()) {
                    activeIndex = 0;
                }
            } else {
                activeIndex = targetIndex;
            }

            protocol.shots.add(new ShotLogEntry(
                    shotCounter,
                    shooter.id(),
                    target.id(),
                    damage,
                    hpAfter,
                    targetDied,
                    circle.size()
            ));
        }

        Cowboy winner = circle.get(0);
        protocol.winnerCowboyId = winner.id();

        System.out.println();
        System.out.println("Winner: Cowboy#" + winner.id() + " (hp=" + winner.hp() + ")");

        Path protocolFile = writeProtocolJson(protocol);
        String checksum = Hashing.sha256Hex(protocolFile);

        return new Result(protocolFile, checksum);
    }

    public String fairnessNote() {
        return """
                This game is not fully fair.
                A kill gives the shooter an immediate extra shot, which can grow into a chain advantage.
                The first shooter is slightly favored because he acts before others and can start that chain early.
                Random damage makes luck important, and early luck can be amplified by the extra shot rule.
                """.trim();
    }

    private List<Cowboy> createCowboys(int count) {
        List<Cowboy> result = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            result.add(new Cowboy(i, startingHp));
        }
        return result;
    }

    private int pickNeighborIndex(Cowboy shooter, int shooterIndex, int size) {
        if (shooter.hp() % 2 == 0) {
            return (shooterIndex + 1) % size;          // right
        } else {
            return (shooterIndex - 1 + size) % size;   // left
        }
    }

    private int randomDamage() {
        return 1 + random.nextInt(5);
    }

    private String formatShotLine(
            int shotNumber,
            Cowboy shooter,
            Cowboy target,
            int damage,
            int hpAfter,
            boolean targetDied
    ) {
        String status = targetDied ? "KILLED" : "ALIVE";
        return String.format(
                "Shot %d: Cowboy#%d hit Cowboy#%d for %d damage. Target hp now %d. %s",
                shotNumber, shooter.id(), target.id(), damage, hpAfter, status
        );
    }

    private Path writeProtocolJson(ProtocolFile protocol) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);

            String json = mapper.writeValueAsString(protocol);

            String fileName = "shootout_protocol_" + Instant.now().toString().replace(":", "_") + ".json";
            Path out = Path.of(fileName);

            Files.writeString(out, json, StandardCharsets.UTF_8);
            return out;
        } catch (Exception e) {
            throw new RuntimeException("Writing protocol file failed.", e);
        }
    }
}