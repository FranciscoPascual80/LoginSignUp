package com.example.loginsignup;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.loginsignup.databases.DbClientes;

public class MainActivity extends AppCompatActivity {
    private String cadenaTexto;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Intent intent = getIntent();
        cadenaTexto = intent.getStringExtra("cadena_texto");
        TextView textViewid = findViewById(R.id.emailUsuario);
        textViewid.setText(cadenaTexto);



    }
    public void startLoginActivity(View view) {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
    }

    public void startRecuperarActivity(View view) {
        Intent intent = new Intent(this, RecuperarActivity.class);
        startActivity(intent);
    }

    public void startNuevoCliente(View view) {
        Intent intent = new Intent(this, NuevoClienteActivity.class);
        intent.putExtra("cadena_texto", cadenaTexto);
        startActivity(intent);
    }

    public void startClientes(View view) {
        Intent intent = new Intent(this, ClientesActivity.class);
        intent.putExtra("cadena_texto", cadenaTexto);
        startActivity(intent);
    }

    public void starDbClientes(View view) {
        Intent intent = new Intent(this, DbClientes.class);
        intent.putExtra("cadena_texto", cadenaTexto);
        startActivity(intent);
    }

    public void startChangePassword(View view) {
        Intent intent = new Intent(this, CambiarPasswordActivity.class);
        intent.putExtra("cadena_texto", cadenaTexto);
        startActivity(intent);
    }
    public void googleMaps(View view) {
        Intent intent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("geo:39.45261,-0.4611553"));
        startActivity(intent);
    }

}



