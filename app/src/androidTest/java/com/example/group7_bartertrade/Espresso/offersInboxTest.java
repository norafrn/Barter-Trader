package com.example.group7_bartertrade.Espresso;

import static android.content.ContentValues.TAG;



import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;




import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;


import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;


import androidx.annotation.NonNull;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;


import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.ui.ProviderInboxActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.junit.Before;
import org.junit.Test;

public class offersInboxTest {

  private FirebaseAuth mAuth;


  /**
   *
   * user: Is a user only for Testing purposes
   * email: peter@dal.ca
   * password: password
   * role: Provider
   * Assuming user has posted a product, receiver sent an offer
   * and Peter has accepted the offer
   */

  @Before
  public void setup() throws InterruptedException {
    mAuth = FirebaseAuth.getInstance();

    mAuth.signInWithEmailAndPassword("peter@dal.ca", "password")
            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
              @Override
              public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {
                  Log.d(TAG, "signInWithEmail:success");
                  FirebaseUser user = mAuth.getCurrentUser();
                  if (user != null) {
                    Context context = ApplicationProvider.getApplicationContext();
                    SharedPreferences sharedPreferences = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean("isLoggedIn", true);
                    editor.putString("userId", user.getUid());
                    editor.apply();
                  }

                  Log.w(TAG, "signInWithEmail:failure", task.getException());
                }
              }
            });

    Thread.sleep(5000);
    ActivityScenario.launch(ProviderInboxActivity.class);
  }

  @Test
  public void testChatIconVisibleIfStatusAccepted() {
    onView(withId(R.id.statusMSG)).check(matches(isDisplayed()));
  }


}