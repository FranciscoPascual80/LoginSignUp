package com.example.loginsignup;

import static android.content.ContentValues.TAG;

import android.app.TimePickerDialog;
import android.content.Intent;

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

import com.example.loginsignup.databases.DbClientes;
import com.google.android.gms.common.api.Status;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;

import java.util.Arrays;
import java.util.InputMismatchException;
import java.util.List;

public class NuevoClienteActivity extends AppCompatActivity implements TimePickerDialog.OnTimeSetListener {
    EditText nombreCliente, direccionCliente, telefonoCliente;
    String cadenaTexto;
    Button btnGuardar;
    ImageButton buttonExit;
    private TextView textHorario1;
    private TextView textHorario2;
    private boolean isStartTimePicker;
    Button buttonHorario1;
    Button buttonHorario2;
    private int startHour, startMinute, endHour, endMinute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Places.initialize(getApplicationContext(), "AIzaSyAcop9uzgrkWDeWJzbO6qY2Od_HvYULJh8");

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_nuevo_cliente);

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

        direccionCliente.setFocusable(true);
        direccionCliente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                List<Place.Field> fieldList =  Arrays.asList(Place.Field.ADDRESS, Place.Field.LAT_LNG, Place.Field.NAME);
                Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fieldList).build(NuevoClienteActivity.this);
                startActivityForResult(intent, 100);
            }
        });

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

        btnGuardar = findViewById(R.id.btn_guardar);

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Log.d(TAG, "PRIMERO LO INTENTA GUARDAR");

                try {
                    DbClientes dbClientes = new DbClientes(NuevoClienteActivity.this);

                    String clientName = nombreCliente.getText().toString();
                    String clientAddress = direccionCliente.getText().toString();
                    Integer clientPhone = askForInt(telefonoCliente);
                    String horaInicio = textHorario1.getText().toString();
                    String horaFin = textHorario2.getText().toString();

                    Log.d(TAG, horaInicio);
                    Log.d(TAG, horaFin);
                    Log.d(TAG, String.valueOf(startHour));
                    Log.d(TAG, String.valueOf(endHour));

                    if(startHour <= endHour){
                        Log.d(TAG, "LO INTENTA GUARDAR");

                        long id = dbClientes.insertarCliente(cadenaTexto, clientName, clientAddress, clientPhone, horaInicio, horaFin);
                        if (id > 0) {
                            Toast.makeText(NuevoClienteActivity.this, "REGISTRO GUARDADO", Toast.LENGTH_LONG).show();
                            limpiarFormulario();
                        } else {
                            Toast.makeText(NuevoClienteActivity.this, "ERROR AL GUARDAR REGISTRO", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(NuevoClienteActivity.this, "LA HORA DE INICIO DEBE SER ANTES QUE LA FINAL", Toast.LENGTH_LONG).show();
                    }

                }catch (Exception e){
                    e.getMessage();
                    Log.d(TAG, "EXCEPCION");
                    Log.d(TAG, e.getMessage());
                }
            }
        });

        buttonExit = findViewById(R.id.back_button);
        buttonExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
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

    private void limpiarFormulario() {
        nombreCliente.setText("");
        direccionCliente.setText("");
        telefonoCliente.setText("");
        textHorario1.setText("");
        textHorario2.setText("");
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