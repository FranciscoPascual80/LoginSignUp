package com.example.loginsignup;

import static com.example.loginsignup.databases.DbHelper.COLUMN_EMAIL;
import static com.example.loginsignup.databases.DbHelper.COLUMN_ID;
import static com.example.loginsignup.databases.DbHelper.COLUMN_USER_ID;
import static com.example.loginsignup.databases.DbHelper.TABLE_RELATION1;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;


import com.example.loginsignup.databases.DbClientes;
import com.example.loginsignup.databases.DbHelper;

import java.util.InputMismatchException;

public class NuevoClienteActivity extends AppCompatActivity {

    EditText nombreCliente, direccionCliente, poblacionCliente,
             codigoPostalCliente, telefonoCliente;

    TimePicker horario1, horario2;

    String cadenaTexto;
    Button btnGuardar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_nuevo_cliente);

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
        horario1.setIs24HourView(true);
        horario2.setIs24HourView(true);
        horario1.setHour(0);
        horario1.setMinute(0);
        horario2.setHour(0);
        horario2.setMinute(0);



        btnGuardar = findViewById(R.id.btn_guardar);

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                try {
                    DbClientes dbClientes = new DbClientes(NuevoClienteActivity.this);
                    //las variables de tipo Integer tenemos que convertirlas de String a Integer
                    String clientName = nombreCliente.getText().toString();
                    String clientAddress = direccionCliente.getText().toString();
                    String clientCity = transformarCamposStringNullable(poblacionCliente);
                    Integer clientPostalCode = askForInt(codigoPostalCliente);
                    Integer clientPhone = askForInt(telefonoCliente);
                    int hour = horario1.getHour();
                    int minut =horario1.getMinute();

                    int setHorario1 = hour * 60 + minut;
                    int hour2 = horario2.getHour();
                    int minut2 = horario2.getMinute();
                    int setHorario2 = hour2 * 60 + minut2;



                    if(hour <= hour2){
                        long id = dbClientes.insertarCliente(cadenaTexto, clientName, clientAddress, clientCity, clientPostalCode, clientPhone, setHorario1, setHorario2);
                        if (id > 0) {
                            Toast.makeText(NuevoClienteActivity.this, "REGISTRO GUARDADO", Toast.LENGTH_LONG).show();
                            limpiarFormulario();
                        } else {
                            Toast.makeText(NuevoClienteActivity.this, "ERROR AL GUARDAR REGISTRO", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(NuevoClienteActivity.this, "THE DELIVERY HOUR SHOULD BE SOONER THAN DELIVERY HOUR", Toast.LENGTH_LONG).show();
                    }

                }catch (Exception e){
                    e.toString();
                }
            }
        });

    }
    // Suponiendo que userId es el ID del cliente y email es el correo electrónico del usuario



    private void limpiarFormulario() {
        nombreCliente.setText("");
        direccionCliente.setText("");
        poblacionCliente.setText("");
        codigoPostalCliente.setText("");
        telefonoCliente.setText("");

    }

    private String transformarCamposStringNullable(EditText field) {
        String info = field.getText().toString();
        if (info.equals("")) {
            return null;
        }else {
            return info;
        }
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
                Toast.makeText(NuevoClienteActivity.this, "En este campo se debe introducir un número", Toast.LENGTH_LONG).show();
            }
        }
        return number;
    }

    public void startMenu(View view) {
        finish();
    }

}