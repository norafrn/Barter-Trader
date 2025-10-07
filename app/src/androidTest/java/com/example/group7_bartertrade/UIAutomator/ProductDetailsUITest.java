package com.example.group7_bartertrade.UIAutomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;

public class ProductDetailsUITest {



  private static final String launcherPackage = "com.example.group7_bartertrade";
  private static final int LAUNCH_TIMEOUT = 5000;
  private UiDevice device;

  @Before
  public void setup() {
    device = UiDevice.getInstance(getInstrumentation());
    Context context = ApplicationProvider.getApplicationContext();//?
    Intent searchProduchIntent = new Intent();
    searchProduchIntent.setClassName(launcherPackage, "com.example.group7_bartertrade.ui.SearchProductActivity");

    searchProduchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
    context.startActivity(searchProduchIntent);
    device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

  }

  @Test
  public void nameAddedd() {
    device.wait(Until.hasObject(By.text("RED CAR")), 10000);

  }


}
