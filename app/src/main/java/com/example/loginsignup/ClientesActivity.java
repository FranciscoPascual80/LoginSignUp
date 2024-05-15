package com.example.loginsignup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.loginsignup.adaptadores.ListaClientesAdapter;
import com.example.loginsignup.databases.DbClientes;
import com.example.loginsignup.entidades.Clientes;

import java.util.ArrayList;
import java.util.List;

public class ClientesActivity extends AppCompatActivity {

    RecyclerView lista_clientes;

    private ImageButton guardarSeleccionados;
    private ImageButton editarSeleccionado;
    static String userEmail;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_clientes);

        Intent intent = getIntent();
        userEmail = intent.getStringExtra("cadena_texto");
        TextView textView = findViewById(R.id.emailUsuario2);
        textView.setText(userEmail);
        lista_clientes = findViewById(R.id.lista_clientes);




        lista_clientes.setLayoutManager(new LinearLayoutManager(this));

        DbClientes dbClientes = new DbClientes(ClientesActivity.this);



        ListaClientesAdapter adapter = new ListaClientesAdapter(dbClientes.mostrarClientes());

        lista_clientes.setAdapter(adapter);

        guardarSeleccionados = findViewById(R.id.btnGuardarSeleccionados);
        guardarSeleccionados.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                List<Clientes> clientesSeleccionados = ListaClientesAdapter.getClientesSeleccionados();
                if (clientesSeleccionados.size() == 0) {
                    Toast.makeText(ClientesActivity.this, "No ha seleccionado ningún cliente.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ClientesActivity.this, "Ruta guardada con " + clientesSeleccionados.size() + " destinos!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ClientesActivity.this, MapActivity.class);
                    startActivity(intent);
                }

            }
        });
        editarSeleccionado = findViewById(R.id.btnEditarCliente);
        editarSeleccionado.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                List<Clientes> clientesSeleccionados = ListaClientesAdapter.getClientesSeleccionados();



                if (clientesSeleccionados.size() > 1) {
                    Toast.makeText(ClientesActivity.this, "Para editar solo se puede seleccionar un cliente.", Toast.LENGTH_SHORT).show();
                }
                if (!clientesSeleccionados.isEmpty() && clientesSeleccionados.size() == 1) {
                    String nombreCliente = clientesSeleccionados.get(0).getNombre();
                    Toast.makeText(ClientesActivity.this, "Se va a editar al cliente " + nombreCliente, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ClientesActivity.this, EditClientesActivity.class);
                    intent.putExtra("cadena_texto", userEmail);
                    startActivity(intent);

                }
                else {
                    Toast.makeText(ClientesActivity.this, "No ha seleccionado ningún cliente.", Toast.LENGTH_SHORT).show();
                }

            }
        });

    }

    public static String getuserEmail() {
        return userEmail;
    }

    public void startMenu(View view) {
        finish();
    }
}