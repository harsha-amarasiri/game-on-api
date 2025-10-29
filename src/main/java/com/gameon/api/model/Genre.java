package com.gameon.api.model;

public enum Genre {

    ACTION("Action"),
    ADVENTURE("Adventure"),
    FIGHTING("Fighting"),
    HORROR("Horror"),
    MUSIC("Music"),
    PUZZLE("Puzzle"),
    RACING("Racing"),
    ROGUELIKE("Roguelike"),
    SIMULATION("Simulation"),
    SPORTS("Sports"),
    STRATEGY("Strategy"),
    TRIVIA("Trivia"),
    OTHER("Other");

    private final String name;

    Genre(String name) {
        this.name = name;
    }
}
