package com.example.selffit.data;
public class User {

    private int userId;
    private String name;
    private String email;
    private String password;
    private float weight;
    private float height;
    private int age;
    private String goal;

    // Constructor
    public User( String name, String email, String password, int age, float weight,String goal) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.weight = weight;
        this.age=age;
        this.goal=goal;
    }

    public User(int anInt, String string, String string1, Object o, int anInt1, double aDouble, String string2) {
    }

    // Getters and Setters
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

    public void setGoal(String  goal) {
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
