package com.example.loginsignup.mapas;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.os.AsyncTask;
import com.google.android.gms.maps.model.LatLng;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class GeocodeTask extends AsyncTask<String, Void, LatLng> {

    private Context context;
    private GeocodeListener listener;

    public GeocodeTask(Context context) {
        this.context = context;
        if (context instanceof GeocodeListener) {
            this.listener = (GeocodeListener) context;
        } else {
            throw new RuntimeException(context.toString() + " must implement GeocodeListener");
        }
    }

    @Override
    protected LatLng doInBackground(String... addresses) {
        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        List<Address> results;
        try {
            results = geocoder.getFromLocationName(addresses[0], 1);
            if (results != null && !results.isEmpty()) {
                Address address = results.get(0);
                return new LatLng(address.getLatitude(), address.getLongitude());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    protected void onPostExecute(LatLng latLng) {
        if (listener != null) {
            listener.onGeocodeResult(latLng);
        }
    }

    public interface GeocodeListener {
        void onGeocodeResult(LatLng latLng);
    }
}
