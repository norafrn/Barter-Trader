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
public class DashboardUITest {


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

  // Helper method for testing the Dashboard; depends on John Smith already being registered.
  private void showsDashboard(String role) throws UiObjectNotFoundException {
    // Navigate from Home to Login

    UiObject signInButton = device.findObject(new UiSelector().textContains("Sign"));
    signInButton.clickAndWaitForNewWindow();

    // Log in
    UiObject loginEmail = device.findObject(new UiSelector().text("Email"));
    UiObject loginPassword = device.findObject(new UiSelector().text("Password"));
    UiObject loginButton = device.findObject(new UiSelector().textContains("Login").instance(1));

    loginEmail.setText("johnSmith@example.com");
    loginPassword.setText("PASSWORD9902");
    loginButton.clickAndWaitForNewWindow();

    device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

    // Check for "receiver" in the title
    assertTrue(device.findObject(new UiSelector().textContains(role)).exists());
  }

  @Test
  public void showsReceiverDashboard() throws UiObjectNotFoundException {
    // Navigate from Home to Login
    UiObject signInButton = device.findObject(new UiSelector().textContains("Sign"));
    signInButton.clickAndWaitForNewWindow();

    // Log in
    UiObject loginEmail = device.findObject(new UiSelector().text("Email"));
    UiObject loginPassword = device.findObject(new UiSelector().text("Password"));
    UiObject loginButton = device.findObject(new UiSelector().textContains("Login").instance(1));

    loginEmail.setText("receiver@dal.ca");
    loginPassword.setText("password");
    loginButton.clickAndWaitForNewWindow();

    device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

    // Check for "receiver" in the title
    assertTrue(device.findObject(new UiSelector().textContains("Receiver")).exists());
  }

  @Test
  public void showsProviderDashboard() throws UiObjectNotFoundException {
    // Navigate from Home to Login
    UiObject signInButton = device.findObject(new UiSelector().textContains("Sign"));
    signInButton.clickAndWaitForNewWindow();

    // Log in
    UiObject loginEmail = device.findObject(new UiSelector().text("Email"));
    UiObject loginPassword = device.findObject(new UiSelector().text("Password"));
    UiObject loginButton = device.findObject(new UiSelector().textContains("Login").instance(1));

    loginEmail.setText("provider3@dal.ca");
    loginPassword.setText("password");
    loginButton.clickAndWaitForNewWindow();

    device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

    // Check for "provider" in the title
    assertTrue(device.findObject(new UiSelector().textContains("Provider")).exists());
  }

@Test
public void checkIfMovedToPostProductActivity() throws UiObjectNotFoundException{
  // Navigate from Home to Login
  UiObject signInButton = device.findObject(new UiSelector().textContains("Sign"));
  signInButton.clickAndWaitForNewWindow();

  // Log in
  UiObject loginEmail = device.findObject(new UiSelector().text("Email"));
  UiObject loginPassword = device.findObject(new UiSelector().text("Password"));
  UiObject loginButton = device.findObject(new UiSelector().textContains("Login").instance(1));

  loginEmail.setText("provider3@dal.ca");
  loginPassword.setText("password");
  loginButton.clickAndWaitForNewWindow();
  UiObject postProductBtn = device.findObject(new UiSelector().textContains("Post Product"));
  postProductBtn.clickAndWaitForNewWindow();
  device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

  // Check for "name" in the title
  assertTrue(device.findObject(new UiSelector().textContains("Name")).exists());

}

  @Test
  public void checkIfMovedToResetPassword() throws UiObjectNotFoundException {

    UiObject signInButton = device.findObject(new UiSelector().textContains("Sign"));
    signInButton.clickAndWaitForNewWindow();

    UiObject loginEmail = device.findObject(new UiSelector().text("Email"));
    UiObject loginPassword = device.findObject(new UiSelector().text("Password"));
    UiObject loginButton = device.findObject(new UiSelector().textContains("Login").instance(1));

    loginEmail.setText("role@dal.ca");
    loginPassword.setText("password");//PLS insure that the password is correct same email is used for most valid password test
    loginButton.clickAndWaitForNewWindow();


    UiObject resetButton = device.findObject(new UiSelector().text("Change Password"));
    resetButton.clickAndWaitForNewWindow();
    UiObject resetTitle = device.findObject(new UiSelector().textContains("Reset Password"));
    assertTrue(resetTitle.exists());
    //Rember to update the password after checking or else this will fail
  }

  @Test
  public void checkIfMovedToSearch() throws UiObjectNotFoundException{
    UiObject signInButton = device.findObject(new UiSelector().textContains("Sign"));
    signInButton.clickAndWaitForNewWindow();

    UiObject loginEmail = device.findObject(new UiSelector().text("Email"));
    UiObject loginPassword = device.findObject(new UiSelector().text("Password"));
    UiObject loginButton = device.findObject(new UiSelector().textContains("Login").instance(1));

    loginEmail.setText("search@dal.ca");
    loginPassword.setText("password");
    loginButton.clickAndWaitForNewWindow();

    UiObject findbtn = device.findObject(new UiSelector().textContains("Find products"));
    findbtn.clickAndWaitForNewWindow();
    UiObject searchTitle = device.findObject(new UiSelector().textContains("Search"));
    assertTrue(searchTitle.exists());

  }

  @Test
  public void checkIfMovedToChatsPage() throws UiObjectNotFoundException{
    UiObject signInButton = device.findObject(new UiSelector().textContains("Sign"));
    signInButton.clickAndWaitForNewWindow();

    UiObject loginEmail = device.findObject(new UiSelector().text("Email"));
    UiObject loginPassword = device.findObject(new UiSelector().text("Password"));
    UiObject loginButton = device.findObject(new UiSelector().textContains("Login").instance(1));

    loginEmail.setText("peter@dal.ca");
    loginPassword.setText("password");
    loginButton.clickAndWaitForNewWindow();

    UiObject chatsIcon = device.findObject(new UiSelector().textContains("Chats"));
    chatsIcon.clickAndWaitForNewWindow();

  }


}

