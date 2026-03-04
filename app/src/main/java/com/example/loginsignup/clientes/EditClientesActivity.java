package com.example.loginsignup;

import static android.content.ContentValues.TAG;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;

import com.example.loginsignup.adaptadores.ListaClientesAdapter;
import com.example.loginsignup.databases.DbClientes;
import com.example.loginsignup.entidades.Clientes;
import com.example.loginsignup.databases.DbHelper;
import com.google.android.gms.common.api.Status;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;

import java.util.Arrays;
import java.util.InputMismatchException;
import java.util.List;

public class EditClientesActivity extends AppCompatActivity implements TimePickerDialog.OnTimeSetListener{
    List<Clientes> clienteSeleccionado = ListaClientesAdapter.getClientesSeleccionados();
    Clientes editClient = clienteSeleccionado.get(0);
    EditText nombreCliente, direccionCliente, telefonoCliente;
    String cadenaTexto;
    Button updateButton;
    ImageButton homeButton;
    private TextView textHorario1;
    private TextView textHorario2;
    private boolean isStartTimePicker;
    Button buttonHorario1;
    Button buttonHorario2;
    private int startHour, startMinute, endHour, endMinute;
    long id = 0;

    DbClientes dbClientes = new DbClientes(this);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Places.initialize(getApplicationContext(), "AIzaSyAcop9uzgrkWDeWJzbO6qY2Od_HvYULJh8");

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_clientes);

        Intent intent = getIntent();
        cadenaTexto = intent.getStringExtra("cadena_texto");
        TextView textView = findViewById(R.id.emailUsuario1);
        textView.setText(cadenaTexto);

        nombreCliente = findViewById(R.id.nombre_cliente);
        direccionCliente = findViewById(R.id.direccion_cliente);
        telefonoCliente = findViewById(R.id.telefono_cliente);

        textHorario1 = findViewById(R.id.text_horario1);
        textHorario2 = findViewById(R.id.text_horario2);
        buttonHorario1 = findViewById(R.id.button_horario1);
        buttonHorario2 = findViewById(R.id.button_horario2);

        String nombre = editClient.getNombre();
        String direccion = editClient.getDireccion();
        Cursor cursor = dbClientes.getClientByAddress(direccion);

        direccionCliente.setFocusable(true);
        direccionCliente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                List<Place.Field> fieldList =  Arrays.asList(Place.Field.ADDRESS, Place.Field.LAT_LNG, Place.Field.NAME);
                Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fieldList).build(EditClientesActivity.this);
                startActivityForResult(intent, 100);
            }
        });

        String clienteNombre = "";
        String clienteDireccion = "";
        Integer clienteTelefono = 0;
        String clienteInicioDescarga = "";
        String clienteFinDescarga = "";

        if (cursor != null && cursor.moveToFirst()) {
            do {
                id = cursor.getLong(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_ID));
                clienteNombre = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_NAME));
                clienteDireccion = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_ADDRESS));
                clienteTelefono = cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_PHONE));
                clienteInicioDescarga = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_DELIVERY_START));
                clienteFinDescarga = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_DELIVERY_END));
            } while (cursor.moveToNext());
            cursor.close();
        }

        nombreCliente.setText(clienteNombre);
        direccionCliente.setText(clienteDireccion);

        if (clienteTelefono == null){
            clienteTelefono = 0;
        }
        telefonoCliente.setText(String.valueOf(clienteTelefono));

        textHorario1.setText(clienteInicioDescarga);
        textHorario2.setText(clienteFinDescarga);



        buttonHorario1.setOnClickListener(v -> {
            isStartTimePicker = true;
            DialogFragment timePicker = new TimePickerFragment();
            timePicker.show(getSupportFragmentManager(), "timePicker");
        });

        buttonHorario2.setOnClickListener(v -> {
            isStartTimePicker = false;
            DialogFragment timePicker = new TimePickerFragment();
            timePicker.show(getSupportFragmentManager(), "timePicker");
        });

        updateButton = findViewById(R.id.btn_guardar);
        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                clienteSeleccionado.clear();
                try {
                    DbClientes dbClientes = new DbClientes(EditClientesActivity.this);

                    String clientName = nombreCliente.getText().toString();
                    String clientAddress = direccionCliente.getText().toString();
                    Integer clientPhone = askForInt(telefonoCliente);

                    String horaInicio = textHorario1.getText().toString();
                    String horaFin = textHorario2.getText().toString();

                    long idClientToUpdate = id;

                    dbClientes.modificarCliente(idClientToUpdate, clientName, clientAddress,
                                clientPhone, horaInicio, horaFin);
                    if (startHour <= endHour) {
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
                clienteSeleccionado.clear();
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == 100 && resultCode == RESULT_OK) {
            //si tiene exito, inicializa place
            Place place = Autocomplete.getPlaceFromIntent(data);
            direccionCliente.setText((place.getAddress()));
            Log.d(TAG, "GUARDA LA DIRECCION");


        }else if (resultCode == AutocompleteActivity.RESULT_ERROR) {
            Status status = Autocomplete.getStatusFromIntent(data);
            Toast.makeText(getApplicationContext(), status.getStatusMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
        String selectedTime = String.format("%02d:%02d", hourOfDay, minute);
        if (isStartTimePicker) {
            startHour = hourOfDay;
            startMinute = minute;
            textHorario1.setText(selectedTime);
            Log.d(TAG, selectedTime.toString());
        } else {
            endHour = hourOfDay;
            endMinute = minute;
            textHorario2.setText(selectedTime);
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
                Toast.makeText(EditClientesActivity.this, "En este campo se debe introducir un número", Toast.LENGTH_LONG).show();
            }
        }
        return number;
    }

    public void startMenu(View view) {

        finish();
    }
}
