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
public class RegistrationUITest {


  private static final String launcherPackage = "com.example.group7_bartertrade";
  private static final int LAUNCH_TIMEOUT = 5000;
  private UiDevice device;

  @Before
  public void setup() {
    device = UiDevice.getInstance(getInstrumentation());
    Context context = ApplicationProvider.getApplicationContext();//?
    Intent launcherIntent = context.getPackageManager().getLaunchIntentForPackage(launcherPackage);
    launcherIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
    context.startActivity(launcherIntent);
    device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
  }

  @Test
    public void RegistrationPageIsVisible() throws UiObjectNotFoundException {
      UiObject home = device.findObject(new UiSelector().text("Create an Account"));
      home.clickAndWaitForNewWindow();
      UiObject title = device.findObject(new UiSelector().textContains("Create"));
      UiObject name = device.findObject(new UiSelector().text("Name"));
      UiObject email = device.findObject(new UiSelector().text("Email"));
      UiObject password = device.findObject(new UiSelector().text("Password"));

      //change this after adding title to dropdown
      UiObject roles = device.findObject(new UiSelector().textContains("Select"));

      UiObject registerButton = device.findObject(new UiSelector().textContains("Register"));

      assertTrue(title.exists());
      assertTrue(name.exists());
      assertTrue(email.exists());
      assertTrue(password.exists());
      assertTrue(roles.exists());
      assertTrue(registerButton.exists());
  }
}

