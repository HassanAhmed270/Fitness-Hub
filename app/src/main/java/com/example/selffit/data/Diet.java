package com.example.selffit.data;

public class Diet implements DisplayItem {

    private String name;
    private String description;

    public Diet(String name, String description) {
        this.name = name;
        this.description = description;
    }

    @Override
    public String getTitle() {
        return name;
    }

    @Override
    public String getSubtitle() {
        return description;
    }

    public static Diet[] dietList = {
            new Diet("Breakfast", "Oats, Eggs, Banana"),
            new Diet("Lunch", "Grilled Chicken, Rice, Salad"),
            new Diet("Dinner", "Fish, Vegetables"),
            new Diet("Snacks", "Nuts, Fruits")
    };
}
