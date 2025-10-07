package com.example.group7_bartertrade.Espresso;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.location.Location;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;

import org.junit.Before;
import org.junit.Test;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.maps.Locator;
import com.example.group7_bartertrade.ui.SearchProductActivity;

import java.io.IOException;

public class SearchProductEspressoTest {
  ActivityScenario<SearchProductActivity> activityScenario;


  @Before
    public void setup() throws IOException {

        UiDevice device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.executeShellCommand("settings put global window_animation_scale 0");
            device.executeShellCommand("settings put global transition_animation_scale 0");
            device.executeShellCommand("settings put global animator_duration_scale 0");

        Location mockLocation = new Location("");
        mockLocation.setLatitude(37.4220936);
        mockLocation.setLongitude(-122.083922);
        Locator.setMockLocation(mockLocation);

    activityScenario = ActivityScenario.launch(SearchProductActivity.class);
    activityScenario.onActivity(activity -> {
    });
    }

    /*
    @Test
    public void testSearchProduct() {
        onView(withId(R.id.searchBar)).perform(typeText("ove")); //Stove
        Espresso.closeSoftKeyboard();
        onView(withId(R.id.searchBtn)).perform(click());
        onView(withText("its amazinggg")).check(matches(isDisplayed())); //Discrpition of a stove
    }

    @Test
    public void testIfSearchByCategory() {
        onView(withId(R.id.categoryFilter)).perform(click());
        onView(withText("Home Appliances")).perform(click());

        onView(withId(R.id.searchBtn)).perform(click());
        onView(withText("its amazinggg")).check(matches(isDisplayed()));
    }

    */

   @Test
    public void testIfNoSearchResults() {
        onView(withId(R.id.searchBar)).perform(typeText("no results"));
        Espresso.closeSoftKeyboard();
        onView(withId(R.id.searchBtn)).perform(click());
        onView(withText(R.string.NO_SEARCH_RESULTS)).check(matches(isDisplayed()));

   }

}
