package com.example.group7_bartertrade.core;

import java.io.Serializable;

public class SerializableProduct implements Serializable {
    private String name;
    private String category;
    private String condition;
    private String description;
    private String userID;
    private double latitude;
    private double longitude;

    public SerializableProduct(String name, String category, String condition, String description, String userID, double latitude, double longitude) {
        this.name = name;
        this.category = category;
        this.condition = condition;
        this.description = description;
        this.userID = userID;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getCondition() {
        return condition;
    }

    public String getDescription() {
        return description;
    }

    public String getUserID() {
        return userID;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
