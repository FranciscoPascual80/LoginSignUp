package com.example.loginsignup;

import static com.example.loginsignup.adaptadores.ListaClientesAdapter.CLIENTES_SELECCIONADOS;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.loginsignup.adaptadores.ListaClientesAdapter;
import com.example.loginsignup.databases.DbClientes;
import com.example.loginsignup.entidades.Clientes;
import com.example.loginsignup.entidades.Waypoint;
import com.example.loginsignup.mapas.GeocodeTask;
import com.example.loginsignup.mapas.MapsActivity;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.ArrayList;
import java.util.List;

public class ClientesActivity extends AppCompatActivity implements GeocodeTask.GeocodeListener {

    private static final String TAG = "ClientesActivity";

    RecyclerView lista_clientes;
    private ImageButton guardarSeleccionados;
    private ImageButton editarSeleccionado;
    private ImageButton backButton;
    private FusedLocationProviderClient fusedLocationClient;
    static String userEmail;
    private List<Waypoint> waypoints;
    private int geocodedClients = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_clientes);


        // Inicializar FusedLocationProviderClient
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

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
                    Toast.makeText(ClientesActivity.this, "Calculando la ruta de " + clientesSeleccionados.size() + " destinos.", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Entra aqui");
                    obtenerUbicacionActual(clientesSeleccionados);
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
                } else if (!clientesSeleccionados.isEmpty() && clientesSeleccionados.size() == 1) {
                    String nombreCliente = clientesSeleccionados.get(0).getNombre();
                    Toast.makeText(ClientesActivity.this, "Se va a editar al cliente " + nombreCliente, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ClientesActivity.this, EditClientesActivity.class);
                    intent.putExtra("cadena_texto", userEmail);
                    startActivity(intent);
                } else {
                    Toast.makeText(ClientesActivity.this, "No ha seleccionado ningún cliente.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CLIENTES_SELECCIONADOS.clear();
                finish();
            }
        });
    }


    private void obtenerUbicacionActual(List<Clientes> clientesSeleccionados) {
        // Verificar si se tiene permiso para acceder a la ubicación
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Solicitar permiso de ubicación si no se ha concedido
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
        } else {
            // Si el permiso ha sido concedido, obtener la ubicación actual
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            if (location != null) {
                                // Se ha obtenido la ubicación actual con éxito
                                LatLng ubicacionActual = new LatLng(location.getLatitude(), location.getLongitude());

                                // Crear la lista de puntos de interés (waypoints)
                                waypoints = new ArrayList<>();

                                // Agregar la ubicación actual como el primer punto de interés (waypoint)
                                waypoints.add(new Waypoint(ubicacionActual, "Ubicación Actual", "", "", ""));

                                // Procesar las direcciones de los clientes seleccionados de manera asíncrona
                                processSelectedClientAddresses(clientesSeleccionados);
                            } else {
                                // No se pudo obtener la ubicación actual
                                Log.e(TAG, "No se pudo obtener la ubicación actual.");
                                Toast.makeText(ClientesActivity.this, "No se pudo obtener la ubicación actual.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        }
    }


    private void processSelectedClientAddresses(List<Clientes> clientesSeleccionados) {
        // Initialize geocoded clients counter
        geocodedClients = 0;

        // Iterate through selected clients
        for (Clientes cliente : clientesSeleccionados) {
            // Construct address from cliente's data
            String address = cliente.getDireccion();

            geocodedClients ++;
            Log.d(TAG, "Sumando " + geocodedClients);

            // Geocode the address asynchronously
            new GeocodeTask(ClientesActivity.this).execute(address);
        }
    }


    @Override
    public void onGeocodeResult(LatLng latLng) {
        if (latLng != null) {
            // Add the geocoded LatLng to the waypoints list
            Clientes cliente = CLIENTES_SELECCIONADOS.get(geocodedClients - 1); // Get the corresponding client
            Log.d(TAG, cliente.getNombre() + "," +cliente.getTelefono() + "," + cliente.getHoraFin() + "," + cliente.getHoraFin());
            waypoints.add(new Waypoint(latLng, cliente.getNombre(), cliente.getTelefono().toString(),"", ""));
            Log.d(TAG, "Geocodificación exitosa: " + latLng);

            geocodedClients--;
            Log.d(TAG, "Restando " + geocodedClients);

            // If all clients are geocoded, start MapsActivity
            if (geocodedClients == 0) {
                startMapsActivity();
                Log.d(TAG, "Llega al geocodedClients");
            }
        } else {
            Log.e(TAG, "Geocodificación fallida");
            Toast.makeText(this, "No se pudo obtener la ubicación.", Toast.LENGTH_LONG).show();
        }
    }

    private void startMapsActivity() {
        ArrayList<String> waypointLocations = new ArrayList<>();
        ArrayList<String> waypointData = new ArrayList<>();
        for (Waypoint waypoint : waypoints) {
            Log.d(TAG, "Destinos:");
            Log.d(TAG, waypoint.getLocation().toString());
            waypointLocations.add(waypoint.getLocation().latitude + "," + waypoint.getLocation().longitude);
            waypointData.add(waypoint.getLocation().latitude + "," + waypoint.getLocation().latitude + "," + waypoint.getNombre()
            + "," + waypoint.getTelefono() + "," + waypoint.getHorarioInicio() + "," + waypoint.getHorarioFin());
        }

        Log.d(TAG, "LLEGA AL INTENT CON LISTA");
        Intent intent = new Intent(ClientesActivity.this, MapsActivity.class);
        intent.putStringArrayListExtra("locations", waypointLocations);
        intent.putStringArrayListExtra("waypoint_data", waypointData);
        startActivity(intent);
    }

    public static String getuserEmail() {
        return userEmail;
    }


}
