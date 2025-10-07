package com.example.group7_bartertrade.core;

import android.location.Location;

import java.util.ArrayList;

public class User {
  private String name;
  private String email;
  private String password;
  private String role;
  Location location;
  Location preferredLocation;
  private int preferredRadius;
  private ArrayList<String> preferredCategories;
  private String fcmToken;


  public User(String name, String email, String password, String role, Location location) {
    this(name, email, password, role);
    this.setLocation(location);
    this.setPreferredLocation(location);
    this.fcmToken = null;
  }

  public User(String name, String email, String password, String role) {
    this.setName(name);
    this.setEmail(email);
    this.setPassword(password);
    this.setRole(role);
    this.setPreferredRadius(10);
    this.setPreferredCategories(null);
    this.fcmToken = null;
  }

  // Setters
  public void setRole(String role){
    this.role = role;
  }

  public void setName(String input_name){
    name = input_name;
  }

  public void setEmail(String input_email){
    email = input_email;
  }

  public void setPassword(String input_password){
    password = input_password;
  }

  public void setLocation(Location input_location){
    location = input_location;
  }

  public void setPreferredLocation(Location loc){preferredLocation = loc;}

  public void setPreferredRadius(int radius){preferredRadius = radius;}

  public void setPreferredCategories(ArrayList<String> categories){preferredCategories = categories;}

  public void setFcmToken(String token){fcmToken = token;}



  // Getters
  public String getName(){
    return this.name;
  }

  public String getRole(){
    return this.role;
  }

  public String getEmail(){
    return this.email;
  }

  public String getPassword(){
    return this.password;
  }

  public Location getLocation(){
    return this.location;
  }

  public Location getPreferredLocation() {return this.preferredLocation;}

  public int getPreferredRadius() {return this.preferredRadius;}

  public ArrayList<String> getPreferredCategories(){return this.preferredCategories;}

  public String getFcmToken(){return this.fcmToken;}


}
