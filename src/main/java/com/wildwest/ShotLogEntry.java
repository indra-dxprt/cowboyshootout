package com.wildwest;

/** One protocol entry for one shot. */
public class ShotLogEntry {
    public int shotNumber;
    public int shooterId;
    public int targetId;
    public int damage;
    public int targetHpAfter;
    public boolean targetDied;
    public int cowboysLeftAfterShot;

    public ShotLogEntry() {
        // for JSON library
    }

    public ShotLogEntry(
            int shotNumber,
            int shooterId,
            int targetId,
            int damage,
            int targetHpAfter,
            boolean targetDied,
            int cowboysLeftAfterShot
    ) {
        this.shotNumber = shotNumber;
        this.shooterId = shooterId;
        this.targetId = targetId;
        this.damage = damage;
        this.targetHpAfter = targetHpAfter;
        this.targetDied = targetDied;
        this.cowboysLeftAfterShot = cowboysLeftAfterShot;
    }
}