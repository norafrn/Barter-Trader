package com.example.group7_bartertrade.UIAutomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;

public class ResetUITest {
    private static final String launcherPackage = "com.example.group7_bartertrade";
    private static final int LAUNCH_TIMEOUT = 5000;
    private UiDevice device;

    @Before
    public void setup() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();//?
        Intent loginIntent = new Intent();
        loginIntent.setClassName(launcherPackage,"com.example.group7_bartertrade.ui.ResetPasswordActivity");

        loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(loginIntent);
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

    }


    @Test
    public void checkIfMovedToRegistrationPage() throws UiObjectNotFoundException {
        UiObject enteredEmail = device.findObject(new UiSelector().text("Email"));
        enteredEmail.setText("neverMake@email.com");
        UiObject verifyBtn = device.findObject(new UiSelector().className("android.widget.Button").text("Verify Email"));
        verifyBtn.click();
        device.waitForIdle(2000);
        UiObject createAccountButton = device.findObject(new UiSelector().className("android.widget.Button").text("Create Account"));
        createAccountButton.clickAndWaitForNewWindow();
        UiObject regTitle = device.findObject(new UiSelector().text("Create Your Account"));
        assertTrue(regTitle.exists());

    }

    @Test
    public void checkIfMovedToResetPassword() throws UiObjectNotFoundException {
        UiObject enteredEmail = device.findObject(new UiSelector().text("Email"));
        enteredEmail.setText("provider3@dal.ca");
        UiObject verifyBtn = device.findObject(new UiSelector().className("android.widget.Button").text("Verify Email"));
        verifyBtn.click();
        device.waitForIdle(2000);
        UiObject resetButton = device.findObject(new UiSelector().className("android.widget.Button").text("Reset Password"));
        resetButton.clickAndWaitForNewWindow();
        UiObject resetTitle = device.findObject(new UiSelector().text("Enter Your New Password"));
        assertTrue(resetTitle.exists());

    }

}
