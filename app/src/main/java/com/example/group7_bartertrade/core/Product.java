package com.example.group7_bartertrade.core;
import android.location.Location;

import com.example.group7_bartertrade.maps.Locator;
import com.google.android.gms.maps.model.LatLng;

import java.io.Serializable;

public class Product implements Serializable {
    private String name;
    private String category;
    private String condition;
    private String description;
    private String userID;
    private Location location;

    //empty constructor
    public Product() {}

    //constructor
    public Product(String productName, String productCategory, String productCondition, String productDescription, String userID, Location location) {
        this.setProductName(productName);
        this.setProductCategory(productCategory);
        this.setProductCondition(productCondition);
        this.setProductDescription(productDescription);
        this.setUserID(userID);
        this.setLocation(location);
    }

    /**
     *
     * @param name
     * @param category
     * @param condition
     * @param description
     * @param userID
     * @param sellerLoc
     */
    public Product(String name, String category, String condition, String description, String userID, LatLng sellerLoc) {
        this.name = name;
        this.category = category;
        this.condition = condition;
        this.description = description;
        this.userID = userID;
        this.location = new Location(""); // Provider name can be empty or a string identifier
        this.location.setLatitude(sellerLoc.latitude);
        this.location.setLongitude(sellerLoc.longitude);
    }
    /*
    For the product details page
     */


    /**
     *
     * @param name
     * @param condition
     * @param category
     * @param description
     * @param userID
     */
    public Product(String name, String condition, String category, String description, String userID){
        this.name = name;
        this.condition = condition;
        this.category = category;
        this.description = description;
        this.userID = userID;
    }

    /**
     *
     * @return
     */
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

    public Location getLocation() {
        return location;
    }


    /**
     *
     * @param productName
     */
    public void setProductName(String productName) {
        this.name = productName;
    }
    public void setLocation(Location location) {
        this.location = location;
    }

    public void setProductCategory(String productCategory) {
        this.category = productCategory;
    }

    public void setProductCondition(String productCondition) {
        this.condition = productCondition;
    }

    public void setProductDescription(String productDescription) {
        this.description = productDescription;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }
}
