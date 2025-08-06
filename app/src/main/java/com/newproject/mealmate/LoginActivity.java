package com.newproject.mealmate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {

    EditText edtUsername, edtPassword;
    Button btnLogin;
    TextView goToSignUp;
    DatabaseHelper db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        goToSignUp = findViewById(R.id.goToSignUp);
        db = new DatabaseHelper(this);

        goToSignUp.setOnClickListener(v ->{startActivity(new Intent(this, SignUpActivity.class));});
        btnLogin.setOnClickListener(v ->{
            String user = edtUsername.getText().toString();
            String pass = edtPassword.getText().toString();
            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                long userId = db.loginUser(user, pass); // Using loginUser method to check if input username and password match exists in the database
                // If loginUser returns a valid userId which means the user exists, store the valid userId in SharedPreferences to be used later for displaying user-specific information
                if (userId != -1) {
                    SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE); // Getting access to SharedPreferences
                    SharedPreferences.Editor editor = sharedPref.edit();
                    editor.putLong("loggedInUserId", userId); // Storing userId in SharedPreferences
                    editor.apply();

                    Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, HomeScreenActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Invalid credentials. Please Try Again!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}