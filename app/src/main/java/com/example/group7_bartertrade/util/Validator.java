package com.example.group7_bartertrade.util;

public class Validator {
  // Existing code for user validation stays the same
  public boolean validateName(String name) {
    if (name.isEmpty()) {
      return false;
    }
    char[] nameArr = name.toCharArray();
    for (char c : nameArr) {
      if (!Character.isLetter(c) && !Character.isSpaceChar(c)) {
        return false;
      }
    }
    return true;
  }

  public boolean validateEmail(String email) {
    final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
    return email.matches(EMAIL_REGEX);
  }

  public boolean validatePassword(String password) {
    String PASSWORD_REGEX = "^[A-Za-z0-9_.!?&]{8,12}$";
    return password.matches(PASSWORD_REGEX);
  }

  public boolean validateRole(String role) {
    if (role.isEmpty())
      return false;
    return role.equals("Provider") || role.equals("Receiver");
  }

  public boolean userIsValid(String name, String email, String password, String role) {
    return validateName(name) && validateEmail(email) && validatePassword(password) && validateRole(role);
  }

  public boolean validLoginFormat(String email, String password){
    return validateEmail(email) && validatePassword(password);
  }

  // Modified product validation methods
  public boolean validateProductName(String name) {
    return name != null && !name.trim().isEmpty();
  }

  public boolean validateProductNameLength(String name) {
    return name != null && name.trim().length() >= 2 && name.trim().length() <= 100;
  }

  public boolean validateProductCategory(String category) {
    return category != null && !category.isEmpty() && !category.equals("Select Category");
  }

  public boolean validateProductCondition(String condition) {
    return condition != null && !condition.isEmpty() && !condition.equals("Select Condition");
  }

  public boolean validateProductDescription(String description) {
    return description != null && !description.trim().isEmpty();
  }

  public boolean validateProductDescriptionLength(String description) {
    return description != null && description.trim().length() >= 2 && description.trim().length() <= 500;
  }

  public boolean validateForm(String name, String category, String condition, String description) {
    return validateProductName(name) && validateProductNameLength(name) &&
            validateProductCategory(category) && validateProductCondition(condition) &&
            validateProductDescription(description) && validateProductDescriptionLength(description);
  }
}