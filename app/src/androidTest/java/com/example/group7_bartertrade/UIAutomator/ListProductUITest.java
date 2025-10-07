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
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ListProductUITest {


  private static final String launcherPackage = "com.example.group7_bartertrade";
  private static final int LAUNCH_TIMEOUT = 5000;
  private UiDevice device;

  @Before
  public void setup() {
    device = UiDevice.getInstance(getInstrumentation());
    Context context = ApplicationProvider.getApplicationContext();//?
    Intent lisProductIntent = new Intent();
    lisProductIntent.setClassName(launcherPackage, "com.example.group7_bartertrade.ui.ListProductActivity");

    lisProductIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
    context.startActivity(lisProductIntent);
    device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

  }

  @Test
  // Helper method for testing the Dashboard; depends on John Smith already being registered.
  public void listProductPageIsVisible() {
    // locate UI fields
    UiObject title = device.findObject(new UiSelector().textContains("Post"));
    UiObject productName = device.findObject(new UiSelector().text("Name"));
    UiObject productCategory = device.findObject(new UiSelector().textContains("Category"));
    UiObject productCondition = device.findObject(new UiSelector().textContains("Condition"));
    UiObject productDescription = device.findObject(new UiSelector().textContains("Description"));
    UiObject submitButton = device.findObject(new UiSelector().textContains("Submit"));

    // Check for "receiver" in the title
    assertTrue(title.exists());
    assertTrue(productName.exists());
    assertTrue(productCategory.exists());
    assertTrue(productCondition.exists());
    assertTrue(productDescription.exists());
    assertTrue(submitButton.exists());
  }

}