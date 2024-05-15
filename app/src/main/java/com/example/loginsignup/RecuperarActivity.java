package com.example.loginsignup;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.se.omapi.Session;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import javax.mail.PasswordAuthentication;
import java.util.Properties;

import javax.mail.Message;
import javax.mail.internet.MimeMessage;

import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.mail.Transport;
import javax.mail.MessagingException;

import java.util.Random;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.loginsignup.databases.DbHelper;

public class RecuperarActivity extends AppCompatActivity {

    private EditText emailToRecover;
    private Button recoverButton;
    private ProgressDialog progress;
    private DbHelper dbHelper;
    String recipientEmail = "";


    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_recuperar);

        emailToRecover = findViewById(R.id.direccion_correo);
        recoverButton = findViewById(R.id.recuperar);

        recoverButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                recipientEmail = RecuperarActivity.this.emailToRecover.getText().toString().trim();
                if (!recipientEmail.isEmpty()) {

                    if (recipientEmail.indexOf("@") == -1 || recipientEmail.indexOf(".") == -1) {
                        Toast.makeText(RecuperarActivity.this, "An email address must be introduced.", Toast.LENGTH_LONG).show();

                    }
                    if (recipientEmail.indexOf("@") != -1 && recipientEmail.indexOf(".") != -1) {
                        initiatePasswordRecovery(recipientEmail);
                    }
                } else {
                    Toast.makeText(RecuperarActivity.this, "The field of email can not be empty.", Toast.LENGTH_LONG).show();
                }
            }
        });


    }


    // This method would use a backend service to send a password recovery email
    private void initiatePasswordRecovery(String email) {
        DbHelper dbHelper = new DbHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columns = {DbHelper.COLUMN_EMAIL};
        String selection = DbHelper.COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = null;
        try {
            cursor = db.query(DbHelper.TABLE_USERS, columns, selection, selectionArgs, null, null, null);

            if (cursor.moveToFirst()) {
                String newPassword = generateRandomPassword();
                sendEmail(recipientEmail, newPassword);
                dbHelper.updatePassword(recipientEmail, newPassword);

                // Implement backend service logic to send email with newPassword

                Toast.makeText(RecuperarActivity.this, newPassword + "Se ha iniciado el proceso de recuperación . Revisa tu correo electrónico para obtener la contraseña temporal.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(RecuperarActivity.this, "Correo electrónico no encontrado", Toast.LENGTH_LONG).show();
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }

    private String generateRandomPassword() {
        Random rnd = new Random();
        int numberToConvert = (int) (rnd.nextDouble() * 1000000) + 0;
        String newPassword = String.valueOf(numberToConvert);
        return newPassword;
    }


    private void sendEmail(String recipientEmail, String newPassword) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                // Datos de la cuenta de correo electrónico desde la que enviarás el correo electrónico
                final String username = "francis_zora@live.com";
                final String password = "Turbo123";

                // Configuración de las propiedades del servidor SMTP de Outlook
                Properties props = new Properties();
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.host", "smtp.live.com");
                props.put("mail.smtp.port", "587");

                // Crear una sesión de correo electrónico con la autenticación
                javax.mail.Session session = javax.mail.Session.getInstance(props,
                        new javax.mail.Authenticator() {
                            protected javax.mail.PasswordAuthentication getPasswordAuthentication() {
                                return new PasswordAuthentication(username, password);
                            }
                        });

                try {
                    // Crear un mensaje MIME
                    Message message = new MimeMessage(session);
                    message.setFrom(new InternetAddress(username));
                    message.setRecipients(Message.RecipientType.TO,
                            InternetAddress.parse(recipientEmail));
                    message.setSubject("Recuperación de contraseña");
                    message.setText("Tu nueva contraseña temporal es: " + newPassword);

                    // Enviar el mensaje
                    Transport.send(message);

                    // Mostrar mensaje de éxito (esto debe hacerse en el hilo principal)
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(RecuperarActivity.this, "Se ha enviado un correo electrónico con la nueva contraseña.", Toast.LENGTH_LONG).show();
                        }
                    });
                } catch (MessagingException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }



//    private void sendEmail(String recipientEmail, String newPassword) {
//        // Datos de la cuenta de Gmail desde la que enviarás el correo electrónico
//        final String username = "francis_zora@live.com";
//        final String password = "Turbo123";
//
//        // Configuración de las propiedades del servidor SMTP de Gmail
//        Properties props = new Properties();
//        props.put("mail.smtp.auth", "true");
//        props.put("mail.smtp.starttls.enable", "true");
//        props.put("mail.smtp.host", "smtp.live.com");
//        props.put("mail.smtp.port", "587");
//
//        // Crear una sesión de correo electrónico con la autenticación
//        javax.mail.Session session = javax.mail.Session.getInstance(props,
//                new javax.mail.Authenticator() {
//                    protected javax.mail.PasswordAuthentication getPasswordAuthentication() {
//                        return new PasswordAuthentication(username, password);
//                    }
//                });
//
//        try {
//            // Crear un mensaje MIME
//            Message message = new MimeMessage(session);
//            message.setFrom(new InternetAddress(username));
//            message.setRecipients(Message.RecipientType.TO,
//                    InternetAddress.parse(recipientEmail));
//            message.setSubject("Recuperación de contraseña");
//            message.setText("Tu nueva contraseña temporal es: " + newPassword);
//
//            // Enviar el mensaje
//            Transport.send(message);
//
//            // Mostrar mensaje de éxito
//            Toast.makeText(RecuperarActivity.this, "Se ha enviado un correo electrónico con la nueva contraseña.", Toast.LENGTH_LONG).show();
//        } catch (MessagingException e) {
//            throw new RuntimeException(e);
//        }
//    }

}