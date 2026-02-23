package com.wildwest;

import java.util.ArrayList;
import java.util.List;

/** Root JSON object written to disk. */
public class ProtocolFile {
    public String createdAtIsoUtc;
    public int startingCowboys;
    public Long randomSeedUsed;
    public int startingCowboyId;
    public int winnerCowboyId;

    public List<ShotLogEntry> shots = new ArrayList<>();

    public ProtocolFile() {
        // for JSON library
    }
}