//package com.example.loginsignup;
//
//import android.location.Geocoder;
//import android.text.Layout;
//
//import com.example.loginsignup.adaptadores.ListaClientesAdapter;
//import com.example.loginsignup.entidades.Clientes;
//import com.google.android.gms.maps.model.LatLng;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class RutaManager {
//    // Obtener direcciones de los destinos
//
//    ArrayList<String> destinations = conseguirDirecciones();
//    List<LatLng> waypoints = new ArrayList<>();
//
//    for (String destination : destinations) {
//        LatLng latLng = getLatLngFromAddress(destination);
//        if (latLng != null) {
//            waypoints.add(latLng);
//        }
//    }
//
//    // Crear DirectionsClient
//    DirectionsClient directionsClient = DirectionsClient.getInstance(this);
//
//    // Crear solicitud de Directions
//    DirectionsRequest directionsRequest = new DirectionsRequest()
//            .setOrigin(waypoints.get(0))
//            .setWaypoints(waypoints.subList(1, waypoints.size() - 1))
//            .setDestination(waypoints.get(waypoints.size() - 1))
//            .setTransportMode(TransportMode.DRIVING);
//
//// Ejecutar solicitud de Directions
//directionsClient.getDirections(directionsRequest, new DirectionsCallback() {
//        @Override
//        public void onDirectionsResult(@NonNull DirectionsResult directionsResult) {
//            if (directionsResult.getDirections() != null) {
//                displayRouteOnMap(directionsResult.getDirections());
//            } else {
//                // Manejar error
//            }
//        }
//    });
//
//    // Mostrar ruta en el mapa
//    private void displayRouteOnMap(Layout.Directions directions) {
//        for (DirectionStep step : directions.getSteps()) {
//            Polyline polyline = mMap.addPolyline(new PolylineOptions()
//                    .setGeodesic(true)
//                    .setColor(Color.RED)
//                    .setPoints(step.getPolyline().getPoints()));
//        }
//    }
//
//    // Obtener LatLng de la dirección (ejemplo)
//    private LatLng getLatLngFromAddress(String address) {
//        Geocoder geocoder = new Geocoder(this);
//        try {
//            List<Geocoder.Result> results = geocoder.getFromLocationName(address, 1);
//            if (results != null && !results.isEmpty()) {
//                return results.get(0).getGeometry().getLocation();
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//        return null;
//    }
//
//    private ArrayList<String> conseguirDirecciones() {
//        List<Clientes>clientesSeleccionados = ListaClientesAdapter.getClientesSeleccionados();
//        ArrayList<String> listaDirrecciones = new ArrayList<>();
//        StringBuilder constructorDireccion;
//        for(Clientes cliente : clientesSeleccionados) {
//            constructorDireccion = new StringBuilder(cliente.getDireccion() + ", " + cliente.getPoblacion() + ", " + cliente.getCodigoPostal());
//            String direccion = constructorDireccion.toString();
//            listaDirrecciones.add(direccion);
//        }
//        return listaDirrecciones;
//    }
//
//}
