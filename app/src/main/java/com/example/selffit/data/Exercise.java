package com.example.selffit.data;

public class Exercise {

    private String name;
    private int sets;

    public Exercise(String name, int sets) {
        this.name = name;
        this.sets = sets;
    }

    public String getName() {
        return name;
    }

    public int getSets() {
        return sets;
    }

    // Static array of exercises (constant data for now)
    public static Exercise[] exerciseList = {
            new Exercise("Push ups", 4),
            new Exercise("Squats", 4),
            new Exercise("Plank", 3),
            new Exercise("Pull ups", 3),
            new Exercise("Lunges", 3),
            new Exercise("Shoulder Press", 4),
            new Exercise("Bicep Curls", 3)
    };
}
