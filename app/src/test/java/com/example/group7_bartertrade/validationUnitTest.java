package com.example.group7_bartertrade;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.group7_bartertrade.util.Validator;

import org.junit.Test;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class validationUnitTest {
  @Test
  public void name_isValid() {
    Validator validator = new Validator();
    assertTrue(validator.validateName("Nora Forghani"));
    assertTrue(validator.validateName("Kevin"));
  }

  @Test
  public void name_isInvalid() {
    Validator validator = new Validator();
    assertFalse(validator.validateName("Nora8"));
    assertFalse(validator.validateName("Teianna_"));
  }

  @Test
  public void email_isValid(){
    Validator validator = new Validator();
    assertTrue(validator.validateEmail("nr212452@dal.ca"));
    assertTrue(validator.validateEmail("nora.forghani13@gmail.com"));
    assertTrue(validator.validateEmail("example-@cloud.edu"));
  }

  @Test
  public void email_isInValid(){
    Validator validator = new Validator();
    assertFalse(validator.validateEmail("nora.forghani13gmail.com"));
    assertFalse(validator.validateEmail("hello@world@yahoo.com"));
    assertFalse(validator.validateEmail("invalid*#email@com"));
  }

  @Test
  public void password_isInValid(){
    Validator validator = new Validator();
    assertFalse(validator.validatePassword("hhh%la()"));
    assertFalse(validator.validatePassword("ka"));
    assertFalse(validator.validatePassword("pass@word^"));
    assertFalse(validator.validatePassword("woihfoiwh1fi14312rifn"));

  }
}