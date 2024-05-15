package com.example.loginsignup;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.loginsignup.adaptadores.ListaClientesAdapter;
import com.example.loginsignup.databases.DbClientes;
import com.example.loginsignup.entidades.Clientes;
import com.example.loginsignup.databases.DbHelper;

import java.util.InputMismatchException;
import java.util.List;

public class EditClientesActivity extends AppCompatActivity {

    List<Clientes> clienteSeleccionado = ListaClientesAdapter.getClientesSeleccionados();
    Clientes editClient = clienteSeleccionado.get(0);
    EditText nombreCliente, direccionCliente, poblacionCliente,
            codigoPostalCliente, telefonoCliente;
    TimePicker horario1, horario2;
    String cadenaTexto;
    Button updateButton;
    ImageButton homeButton;
    long id = 0;

    DbClientes dbClientes = new DbClientes(this);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_clientes);

        Intent intent = getIntent();
        cadenaTexto = intent.getStringExtra("cadena_texto");
        TextView textView = findViewById(R.id.emailUsuario1);
        textView.setText(cadenaTexto);

        nombreCliente = findViewById(R.id.nombre_cliente);
        direccionCliente = findViewById(R.id.direccion_cliente);
        poblacionCliente = findViewById(R.id.poblacion_cliente);
        codigoPostalCliente = findViewById(R.id.codigo_postal_cliente);
        telefonoCliente = findViewById(R.id.telefono_cliente);
        horario1 = findViewById(R.id.horario1);
        horario2 = findViewById(R.id.horario2);

        String nombre = editClient.getNombre();
        String direccion = editClient.getDireccion();
        String poblacion = editClient.getPoblacion();
        Cursor cursor = dbClientes.getClientByData(nombre, direccion, poblacion);


        String clienteNombre = "";
        String clienteDireccion = "";
        String clientePoblacion = "";
        Integer clienteCodigoPostal = 0;
        Integer clienteTelefono = 0;
        Integer clienteInicioDescarga = 0;
        Integer clienteFinDescarga = 0;

        if (cursor != null && cursor.moveToFirst()) {
            do {
                id = cursor.getLong(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_ID));
                clienteNombre = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_NAME));
                clienteDireccion = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_ADDRESS));
                clientePoblacion = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_CITY));
                clienteCodigoPostal = cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_POSTAL_CODE));
                clienteTelefono = cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_PHONE));
                clienteInicioDescarga = cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_DELIVERY_START));
                clienteFinDescarga = cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_DELIVERY_END));
            } while (cursor.moveToNext());
            cursor.close();
        }

        nombreCliente.setText(clienteNombre);
        direccionCliente.setText(clienteDireccion);
        poblacionCliente.setText(clientePoblacion);

        if (clienteCodigoPostal == null){
            clienteCodigoPostal = 0;
        }
        codigoPostalCliente.setText(String.valueOf(clienteCodigoPostal));

        if (clienteTelefono == null){
            clienteTelefono = 0;
        }
        telefonoCliente.setText(String.valueOf(clienteTelefono));



        Integer horasHorario1 = 0;
        Integer minutosHorario1 = 0;
        if (clienteInicioDescarga == null){
            clienteInicioDescarga = 0;
        }else {
            horasHorario1 = clienteInicioDescarga / 60;
            minutosHorario1 = clienteInicioDescarga - (horasHorario1 * 60);
        }

        Integer horasHorario2 = 0;
        Integer minutosHorario2 = 0;
        if (clienteFinDescarga == null){
            clienteFinDescarga = 0;
        }else {
            horasHorario2 = clienteFinDescarga / 60;
            minutosHorario2 = clienteFinDescarga - (horasHorario2 * 60);
        }

        horario1.setHour(horasHorario1);
        horario1.setMinute(minutosHorario1);
        horario2.setHour(horasHorario2);
        horario2.setMinute(minutosHorario2);
        horario1.setIs24HourView(true);
        horario2.setIs24HourView(true);


        updateButton = findViewById(R.id.btn_guardar);
        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                try {
                    DbClientes dbClientes = new DbClientes(EditClientesActivity.this);

                    String clientName = nombreCliente.getText().toString();
                    String clientAddress = direccionCliente.getText().toString();
                    String clientCity = poblacionCliente.getText().toString();
                    Integer clientPostalCode = askForInt(codigoPostalCliente);
                    Integer clientPhone = askForInt(telefonoCliente);

                    int hour = horario1.getHour();
                    int minut =horario1.getMinute();
                    int setHorario1 = hour * 60 + minut;

                    int hour2 = horario2.getHour();
                    int minut2 = horario2.getMinute();
                    int setHorario2 = hour2 * 60 + minut2;
                    long idClientToUpdate = id;

                    dbClientes.modificarCliente(idClientToUpdate, clientName, clientAddress, clientCity,
                                clientPostalCode, clientPhone, setHorario1, setHorario2);
                    if (hour <= hour2) {
                        Toast.makeText(EditClientesActivity.this, "REGISTRO MODIFICADO", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(EditClientesActivity.this, "LA HORA DE INICIO DE ENTREGA DEBE SER MENOR QUE LA FINAL ", Toast.LENGTH_LONG).show();
                    }
                    }catch (Exception e){
                        e.printStackTrace();
                            Toast.makeText(EditClientesActivity.this, "ERROR AL MODIFICAR REGISTRO", Toast.LENGTH_LONG).show();
                        }
                }

        });

        homeButton = findViewById(R.id.home_btn);
        homeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(EditClientesActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });


    }



    private Integer askForInt(EditText field) {
        boolean cpCorrect = false;
        Integer number = 0;
        while(!cpCorrect){
            try{
                number = Integer.valueOf(field.getText().toString());
                cpCorrect = true;

            }catch (InputMismatchException e){
                e.toString();
                Toast.makeText(EditClientesActivity.this, "En este campo se debe introducir un número", Toast.LENGTH_LONG).show();
            }
        }
        return number;
    }


    public void startMenu(View view) {

        finish();
    }



}
