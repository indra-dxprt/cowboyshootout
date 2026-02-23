package com.wildwest;

/** One fighter with an id and hit points. */
public class Cowboy {
    private final int id;
    private int hp;

    public Cowboy(int id, int hp) {
        this.id = id;
        this.hp = hp;
    }

    public int id() {
        return id;
    }

    public int hp() {
        return hp;
    }

    public void takeDamage(int amount) {
        hp -= amount;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    @Override
    public String toString() {
        return "Cowboy#" + id + "(hp=" + hp + ")";
    }
}