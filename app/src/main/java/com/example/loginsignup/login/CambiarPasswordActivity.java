package com.example.loginsignup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.loginsignup.databases.DbHelper;

public class CambiarPasswordActivity extends AppCompatActivity {

    private EditText editTextPassword;
    private EditText editTextNewPassword;
    private EditText editTextConfirmPassword;
    private Button buttonChangePassword;
    private ImageButton buttonExit;
    private String userEmail;
    String password = " ";
    String newPassword = " ";
    String confirmPassword = " ";
    String existingPassword = " ";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        DbHelper dbHelper = new DbHelper(this);
        setContentView(R.layout.activity_cambiar_password);

        Intent intent = getIntent();
        if (intent != null) {
            userEmail = intent.getStringExtra("cadena_texto");
            TextView textView = findViewById(R.id.emailUsuario);
            if (textView != null && userEmail != null) {
                textView.setText(userEmail);
            } else {
                Toast.makeText(CambiarPasswordActivity.this, "Las nuevas contraseñas no coinciden", Toast.LENGTH_LONG).show();
                // Log an error or show a message to the user
            }
        } else {
            Toast.makeText(CambiarPasswordActivity.this, "Las nuevas contraseñas no coinciden", Toast.LENGTH_LONG).show();
            // Log an error or show a message to the user
        }

        editTextPassword = findViewById(R.id.password);
        editTextNewPassword = findViewById(R.id.new_password);
        editTextConfirmPassword = findViewById(R.id.confirm_password);
        buttonChangePassword = findViewById(R.id.change_password);
        buttonExit = findViewById(R.id.exit_button);

        buttonChangePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                password = editTextPassword.getText().toString();
                newPassword = editTextNewPassword.getText().toString();
                confirmPassword = editTextConfirmPassword.getText().toString();
                existingPassword = dbHelper.getPasswordByEmail(userEmail);

                if (checkIfPasswordsAreFilled(password, newPassword, confirmPassword)) {
                    if (matchPasswords(password, existingPassword)) {
                        if (matchPasswords(newPassword, confirmPassword)) {
                            dbHelper.updatePassword(userEmail, newPassword);
                            Toast.makeText(CambiarPasswordActivity.this, "La contraseña ha sido cambiada correctamente", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(CambiarPasswordActivity.this, "Las nuevas contraseñas no coinciden", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(CambiarPasswordActivity.this, "La contraseña actual no es correcta", Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(CambiarPasswordActivity.this, "Todos los campos deben estar rellenados", Toast.LENGTH_LONG).show();
                }
            }
        });

        buttonExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });


    }

    private boolean matchPasswords(String password, String currentPassword) {
        return password.equals(currentPassword);
    }

    private boolean checkIfPasswordsAreFilled(String password, String newPassword, String confirmPassword) {
        return !password.isEmpty()
                && !newPassword.isEmpty()
                && !confirmPassword.isEmpty();
    }
}