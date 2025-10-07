package com.example.group7_bartertrade.Espresso;


import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.isClickable;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.core.app.ActivityScenario;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.ui.DirectMessageActivity;

import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import org.junit.Before;
import org.junit.Test;

public class DirectMessageEspressoTest {


  private ActivityScenario<DirectMessageActivity> activityScenario;

  @Before
  public void setup(){
    activityScenario = ActivityScenario.launch(DirectMessageActivity.class);
    activityScenario.onActivity(activity -> {
    });
  }

  @Test
  public void isSendBtnClickable(){
    onView(withId(R.id.chatSendBtn)).check(matches(isClickable()));
  }

  @Test
  public void backButtonExists() {
    onView(withText("Back")).check(matches(isDisplayed()));

  }
}
