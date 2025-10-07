package com.example.group7_bartertrade.Espresso;

import androidx.test.core.app.ActivityScenario;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.ui.MyProductsActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.junit.Before;
import org.junit.Test;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class MyProductEspressoTest {
    private FirebaseAuth mockAuth;
    private FirebaseUser mockUser;

    @Before
    public void setup() {
        mockAuth = mock(FirebaseAuth.class);
        mockUser = mock(FirebaseUser.class);

        when(mockUser.getUid()).thenReturn("7RpdaKIsvMbSPY8xW2DMvowIWU2");
        when(mockAuth.getCurrentUser()).thenReturn(mockUser);

        // Launch the activity
        ActivityScenario<MyProductsActivity> activityScenario = ActivityScenario.launch(MyProductsActivity.class);
        activityScenario.onActivity(activity -> {
            activity.setFirebaseAuth(mockAuth);
        });
    }

}