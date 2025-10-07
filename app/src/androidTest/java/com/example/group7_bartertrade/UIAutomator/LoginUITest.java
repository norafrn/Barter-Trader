package com.example.group7_bartertrade.UIAutomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;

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

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LoginUITest {

  private static final String PACKAGE_NAME = "com.example.group7_bartertrade";
  private static final int LAUNCH_TIMEOUT = 5000;
  private UiDevice device;

  @Before
  public void setup() {
    // Initialize UiDevice instance
    device = UiDevice.getInstance(getInstrumentation());

    // Start from home screen
    device.pressHome();

    // Launch the app
    Context context = ApplicationProvider.getApplicationContext();
    Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME);
    intent.setClassName(PACKAGE_NAME, "com.example.group7_bartertrade.ui.LoginActivity");
    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
    context.startActivity(intent);

    // Wait for the app to appear
    device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), LAUNCH_TIMEOUT);
  }

  @Test
  public void checkIfMovedToDashboard() throws UiObjectNotFoundException {
    // Wait for the login screen to load
    device.wait(Until.hasObject(By.pkg(PACKAGE_NAME)), LAUNCH_TIMEOUT);

    // Find email field by resource ID
    UiObject emailField = device.findObject(new UiSelector()
            .resourceId(PACKAGE_NAME + ":id/emailBox"));
    emailField.waitForExists(LAUNCH_TIMEOUT);
    emailField.setText("provider3@dal.ca");

    // Find password field by resource ID
    UiObject passwordField = device.findObject(new UiSelector()
            .resourceId(PACKAGE_NAME + ":id/passwordBox"));
    passwordField.waitForExists(LAUNCH_TIMEOUT);
    passwordField.setText("password");

    // Find and click login button by resource ID
    UiObject loginButton = device.findObject(new UiSelector()
            .resourceId(PACKAGE_NAME + ":id/loginBtn"));
    loginButton.waitForExists(LAUNCH_TIMEOUT);
    loginButton.click();

    // Wait for the dashboard to appear (longer timeout for network operation)
    device.wait(Until.hasObject(By.textContains("Dashboard")), 10000);

    // Verify dashboard is shown
    UiObject dashboardTitle = device.findObject(new UiSelector()
            .textContains("Dashboard"));
    assertTrue("Dashboard screen not found", dashboardTitle.waitForExists(5000));
  }
}