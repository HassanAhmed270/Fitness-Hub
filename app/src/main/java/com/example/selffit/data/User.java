package com.example.selffit.data;

public class User {

    private int userId;
    private String name;
    private String email;
    private String password;
    private float weight;
    private float height; // optional, keep for future
    private int age;
    private String goal;

    // Registration constructor (without userId)
    public User(String name, String email, String password, int age, float weight, String goal) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.weight = weight;
        this.age = age;
        this.goal = goal;
    }

    // DB constructor (with userId)
    public User(int userId, String name, String email, String password, int age, double weight, String goal) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.age = age;
        this.weight = (float) weight; // cast double to float
        this.goal = goal;
    }

    // ---------------- Getters & Setters ----------------
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public float getWeight() {
        return weight;
    }

    public void setWeight(float weight) {
        this.weight = weight;
    }
}
