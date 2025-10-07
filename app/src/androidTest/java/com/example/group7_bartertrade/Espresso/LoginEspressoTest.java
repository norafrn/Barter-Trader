package com.example.group7_bartertrade.Espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.matcher.ViewMatchers;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.ui.LoginActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class LoginEspressoTest {

  ActivityScenario<LoginActivity> activityScenario;

  @Before
  public void setup(){
    activityScenario = ActivityScenario.launch(LoginActivity.class);
    activityScenario.onActivity(activity -> {
    });
  }

  @Test
  public void checkIfEmailIsInvalidFormat(){
    Espresso.onView(ViewMatchers.withId(R.id.emailBox)).perform(typeText("sdot@@gmail.com"));
    Espresso.onView(withId(R.id.passwordBox)).perform(typeText("password902"));
    Espresso.closeSoftKeyboard();
    Espresso.onView(withId(R.id.loginBtn)).perform(click());
    onView(withText(R.string.INVALID_FORMAT)).check(matches(isDisplayed()));
  }

    @Test
  public void checkIfPasswordIsInvalidFormat(){
    Espresso.onView(withId(R.id.emailBox)).perform(typeText("al935400@dal.ca"));
    Espresso.onView(withId(R.id.passwordBox)).perform(typeText("abc#"));
    Espresso.closeSoftKeyboard();
    Espresso.onView(withId(R.id.loginBtn)).perform(click());
    onView(withText(R.string.INVALID_FORMAT)).check(matches(isDisplayed()));
  }

  @Test
  public void checkIfIncorrectPasswordEntered(){
    Espresso.onView(withId(R.id.emailBox)).perform(typeText("al935400@dal.ca"));
    Espresso.onView(withId(R.id.passwordBox)).perform(typeText("testingLOL"));
    Espresso.closeSoftKeyboard();
    Espresso.onView(withId(R.id.loginBtn)).perform(click());
    Espresso.onView(withText(R.string.INCORRECT_CREDENTIALS)).check(matches(isDisplayed()));
  }

  @Test
  public void checkIfIncorrectEmailIsEntered(){
    Espresso.onView(withId(R.id.emailBox)).perform(typeText("jo123400@dal.ca"));
    Espresso.onView(withId(R.id.passwordBox)).perform(typeText("password12"));
    Espresso.closeSoftKeyboard();
    Espresso.onView(withId(R.id.loginBtn)).perform(click());
    Espresso.onView(withText(R.string.INCORRECT_CREDENTIALS)).check(matches(isDisplayed()));
  }

  @After
  public void tearDown() throws Exception{

    }
}
