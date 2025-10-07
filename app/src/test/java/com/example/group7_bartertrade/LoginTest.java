package com.example.group7_bartertrade;

import static org.junit.Assert.assertTrue;

import com.example.group7_bartertrade.util.Validator;

import org.junit.Test;

public class LoginTest {

  @Test
  public void validCredentialFormat(){
    Validator validator = new Validator();
    assertTrue("The entered email and password are correctly formatted" +
            "bug in validLoginFormat method" +
            "",validator.validLoginFormat("ab782200@dal.ca","Pizzza52"));
  }

}
