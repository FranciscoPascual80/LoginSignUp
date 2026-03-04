package com.example.loginsignup;

import androidx.fragment.app.FragmentActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import com.example.loginsignup.databinding.ActivityMapsBinding; // Asegúrate de que este import esté presente
import com.example.loginsignup.entidades.Waypoint;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.libraries.places.api.Places;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback, TaskLoadedCallback {

    private GoogleMap mMap;
    private ActivityMapsBinding binding; // Asegúrate de declarar esto
    private List<Waypoint> waypoints;
    private Polyline currentPolyline;
    private TextView destino;
    private static final String TAG = "MapsActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMapsBinding.inflate(getLayoutInflater()); // Infla el binding
        setContentView(binding.getRoot()); // Configura el contenido de la vista con el binding

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            Log.d(TAG, "ES DIFERENTE A NULL");
            mapFragment.getMapAsync(this);
        }

        // Get the waypoints from the intent
        Intent intent = getIntent();
        ArrayList<String> waypointLocations = intent.getStringArrayListExtra("locations");
        waypoints = new ArrayList<>();
        if (waypointLocations != null) {
            for (String loc : waypointLocations) {
                String[] latLng = loc.split(",");
                waypoints.add(new Waypoint(new LatLng(Double.parseDouble(latLng[0]), Double.parseDouble(latLng[1])), "", "", "",""));
            }
        }

        // Initialize the Places API with your API key
        Places.initialize(getApplicationContext(), "AIzaSyDMCF7P1UBqQADzZw-2sMoh9xMKm95iRYg");
    }

//    @Override
//    public void onMapReady(GoogleMap googleMap) {
//        mMap = googleMap;
//
//        if (!waypoints.isEmpty()) {
//            for (Waypoint waypoint : waypoints) {
//                mMap.addMarker(new MarkerOptions().position(waypoint.getLocation()).title("Marker"));
//            }
//
//            // Move the camera to the first waypoint
//            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(waypoints.get(0).getLocation(), 15f));
//
//            // Plot the route
//            if (waypoints.size() >= 2) {
//                String url = getUrl(waypoints);
//                Log.d(TAG, "ENTRAMOS AL PLOT");
//                Log.d(TAG, url);
//                plotRoute(url);
//            }
//        }
//    }


    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        if (!waypoints.isEmpty()) {
            // Add markers for waypoints
            for (Waypoint waypoint : waypoints) {
                mMap.addMarker(new MarkerOptions().position(waypoint.getLocation()).title("Marker"));
            }

            // Move camera to the first waypoint
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(waypoints.get(0).getLocation(), 15f));

            // **Automatically plot the route**
            if (waypoints.size() >= 2) {
                String url = getUrl(waypoints);
                Log.d(TAG, url);
                plotRoute(url);
            }
        }
    }
    private void plotRoute(String url) {
        FetchURL fetchURL = new FetchURL(MapsActivity.this);
        fetchURL.doInBackground(url, new FetchURL.FetchURLCallback() {
            @Override
            public void onSuccess(String result) {
                // Handle successful response
                // For example, parse the result and draw the route on the map
                drawRouteOnMap(result);
            }

            @Override
            public void onError(String error) {
                // Handle error
            }
        });
    }




    private String getUrl(List<Waypoint> waypoints) {
        // Origin of route
        StringBuilder url = new StringBuilder("https://maps.googleapis.com/maps/api/directions/json?");
        url.append("origin=").append(waypoints.get(0).location.latitude).append(",").append(waypoints.get(0).location.longitude);
        Log.d(TAG,"Llega al getUrl");

        // Waypoints (excluding origin and destination)
        if (waypoints.size() > 2) {
            url.append("&waypoints=");
            for (int i = 1; i < waypoints.size() - 1; i++) {
                url.append(waypoints.get(i).location.latitude).append(",").append(waypoints.get(i).location.longitude);
                if (i < waypoints.size() - 2) {
                    url.append("|");
                }
            }
        }

        // Destination of route
        url.append("&destination=").append(waypoints.get(waypoints.size() - 1).location.latitude).append(",").append(waypoints.get(waypoints.size() - 1).location.longitude);
        url.append("&key=").append("${MAPS_API_KEY}");

        Log.d(TAG, "URL: " + url.toString());
        return url.toString();
    }

    @Override
    public void onTaskDone(Object... values) {
        if (currentPolyline != null) {
            currentPolyline.remove();
        }
        currentPolyline = mMap.addPolyline((PolylineOptions) values[0]);
    }

    private void drawRouteOnMap(String result) {
        try {
            // Parse the result to extract route information
            JSONObject jsonObject = new JSONObject(result);
            JSONArray routes = jsonObject.getJSONArray("routes");
            JSONObject route = routes.getJSONObject(0);
            JSONObject overviewPolyline = route.getJSONObject("overview_polyline");
            String polyline = overviewPolyline.getString("points");

            // Decode polyline and add it as a PolylineOptions to the map
            List<LatLng> decodedPolyline = decodePolyline(polyline);
            PolylineOptions polylineOptions = new PolylineOptions()
                    .addAll(decodedPolyline)
                    .color(Color.BLUE)
                    .width(5);
            mMap.addPolyline(polylineOptions);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private List<LatLng> decodePolyline(String encoded) {
        List<LatLng> poly = new ArrayList<>();
        int index = 0, len = encoded.length();
        int lat = 0, lng = 0;

        while (index < len) {
            int b, shift = 0, result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlat = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lat += dlat;

            shift = 0;
            result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlng = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lng += dlng;

            LatLng p = new LatLng((((double) lat / 1E5)), (((double) lng / 1E5)));
            poly.add(p);
        }

        return poly;
    }

}
