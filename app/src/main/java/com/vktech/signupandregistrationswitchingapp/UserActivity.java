package com.vktech.signupandregistrationswitchingapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;

public class UserActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        TextView textViewWelcome = findViewById(R.id.textViewWelcome);
        String username = getIntent().getStringExtra("username");
        textViewWelcome.setText("Hello " + username);
    }
}
