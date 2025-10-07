package com.example.group7_bartertrade.UIAutomator;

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

@RunWith(AndroidJUnit4.class)
public class SettingsUITest {

    private static final String launcherPackage = "com.example.group7_bartertrade";
    private static final int LAUNCH_TIMEOUT = 5000;
    private UiDevice device;

    @Before
    public void setup() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();//?
        Intent loginIntent = new Intent();
        loginIntent.setClassName(launcherPackage,"com.example.group7_bartertrade.ui.LoginActivity");

        loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(loginIntent);
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

        try{
        UiObject enteredEmail = device.findObject(new UiSelector().text("Email"));
        enteredEmail.setText("role@dal.ca");
        UiObject enteredPassword = device.findObject(new UiSelector().text("Password"));
        enteredPassword.setText("password");


        UiObject loginButton = device.findObject(new UiSelector().className("android.widget.Button").text("Login"));
        loginButton.clickAndWaitForNewWindow();

        device.waitForIdle(2000);
        } catch (UiObjectNotFoundException e) {
            e.printStackTrace();
          fail("Login UI element not found");
        } catch (Exception e) {
            e.printStackTrace();
          fail("An unexpected error occurred during login");
        }
    }

    @Test
    public void testRoleSelectionProviderAndNavigation() throws UiObjectNotFoundException {
        // navigate to settings
        UiObject settingsButton = device.findObject(new UiSelector().text("User Settings"));
        settingsButton.clickAndWaitForNewWindow();

        // check we made it there
        UiObject title = device.findObject(new UiSelector().text("User Settings"));
        assertTrue(title.exists());

        // select the spinner
        UiObject roleSpinner = device.findObject(new UiSelector().resourceId("com.example.group7_bartertrade:id/settingsRoleSelect"));
        roleSpinner.clickAndWaitForNewWindow();

        // choose provider
        UiObject providerRole = device.findObject(new UiSelector().text("Provider"));
        providerRole.clickAndWaitForNewWindow();

        // click confirm
        UiObject confirmButton = device.findObject(new UiSelector().resourceId("com.example.group7_bartertrade:id/settingsConfirmBtn"));
        confirmButton.clickAndWaitForNewWindow();

        // we are at dashboard for provider
        UiObject dashboardTitle = device.findObject(new UiSelector().textContains("Provider Dashboard"));
        assertTrue(dashboardTitle.exists());
    }
    @Test
    public void testRoleSelectionReceiverAndNavigation() throws UiObjectNotFoundException {
        // navigate to settings
        UiObject settingsButton = device.findObject(new UiSelector().text("User Settings"));
        settingsButton.clickAndWaitForNewWindow();

        // check we made it there
        UiObject title = device.findObject(new UiSelector().text("User Settings"));
        assertTrue(title.exists());

        // select the spinner
        UiObject roleSpinner = device.findObject(new UiSelector().resourceId("com.example.group7_bartertrade:id/settingsRoleSelect"));
        roleSpinner.clickAndWaitForNewWindow();

        // choose receiver
        UiObject receiverRole = device.findObject(new UiSelector().text("Receiver"));
        receiverRole.clickAndWaitForNewWindow();

        // click confirm
        UiObject confirmButton = device.findObject(new UiSelector().resourceId("com.example.group7_bartertrade:id/settingsConfirmBtn"));
        confirmButton.clickAndWaitForNewWindow();

        // we are at dashboard for receiver
        UiObject dashboardTitle = device.findObject(new UiSelector().textContains("Receiver Dashboard"));
        assertTrue(dashboardTitle.exists());
    }
    @Test
    public void testRoleSelectionInvalidAndNavigation() throws UiObjectNotFoundException {
        // navigate to settings
        UiObject settingsButton = device.findObject(new UiSelector().text("User Settings"));
        settingsButton.clickAndWaitForNewWindow();

        // check we made it there
        UiObject title = device.findObject(new UiSelector().text("User Settings"));
        assertTrue(title.exists());

        // select the spinner
        UiObject roleSpinner = device.findObject(new UiSelector().resourceId("com.example.group7_bartertrade:id/settingsRoleSelect"));
        roleSpinner.clickAndWaitForNewWindow();

        // choose receiver
        UiObject providerRole = device.findObject(new UiSelector().text("Select your role"));
        providerRole.clickAndWaitForNewWindow();

        // click back
        UiObject backButton = device.findObject(new UiSelector().resourceId("com.example.group7_bartertrade:id/settingsBackBtn"));
        backButton.clickAndWaitForNewWindow();

        // we are at dashboard
        UiObject dashboardTitle = device.findObject(new UiSelector().textContains("Dashboard"));
        assertTrue(dashboardTitle.exists());
    }

    /**
     * Testing that if a user signs out from the settings page, they are taken back to the login
     * page.
     * @throws UiObjectNotFoundException
     */
    @Test
    public void testLogoutButtonNavigation() throws UiObjectNotFoundException {

        UiObject settingsButton = device.findObject(new UiSelector().text("User Settings"));
        settingsButton.clickAndWaitForNewWindow();

        UiObject logoutBtn = device.findObject(new UiSelector().textContains("Logout"));
        logoutBtn.clickAndWaitForNewWindow();

        UiObject loginPageTitle = device.findObject(new UiSelector().textContains("Login"));
        assertTrue(loginPageTitle.exists());
    }

    /**
     *  Test to check that once a user has logged out and is back to the login page, that they
     *  are not still signed in Firebase.
     * @throws UiObjectNotFoundException throws exception if settings, and login page fail to load
     * or don't exist.
     */
    @Test
    public void testUserIsSignedOut() throws UiObjectNotFoundException {

        UiObject settingsButton = device.findObject(new UiSelector().text("User Settings"));
        settingsButton.clickAndWaitForNewWindow();

        UiObject logoutBtn = device.findObject(new UiSelector().textContains("Logout"));
        logoutBtn.clickAndWaitForNewWindow();

        FirebaseCRUD firebaseCRUD = new FirebaseCRUD();
        assertNull(firebaseCRUD.getmAuth().getCurrentUser());
    }

}
