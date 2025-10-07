package com.example.group7_bartertrade.UIAutomator;

import com.example.group7_bartertrade.core.User;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.group7_bartertrade.firebase.FirebaseCRUD;
import com.google.firebase.auth.FirebaseAuth;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.assertArrayEquals;

public class UserUITest {

    @Test
    public void testSetPreferredCategories() {
        User user = new User("John Doe", "john.doe@example.com", "password123", "Provider");

        ArrayList<String> categories = new ArrayList<>();
        categories.add("Clothing");
        categories.add("Books");
        categories.add("Toys");

        user.setPreferredCategories(categories);

        ArrayList<String> expectedCategories = new ArrayList<>();
        expectedCategories.add("Clothing");
        expectedCategories.add("Books");
        expectedCategories.add("Toys");

        assertArrayEquals(expectedCategories.toArray(), user.getPreferredCategories().toArray());
    }
}