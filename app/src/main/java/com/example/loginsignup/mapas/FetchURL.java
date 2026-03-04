//package com.example.loginsignup.mapas;
//
//import android.content.Context;
//import android.util.Log;
//import com.android.volley.Request;
//import com.android.volley.RequestQueue;
//import com.android.volley.Response;
//import com.android.volley.VolleyError;
//import com.android.volley.toolbox.StringRequest;
//import com.android.volley.toolbox.Volley;
//
//public class FetchURL {
//
//    private static final String TAG = "FetchURL";
//    private final Context mContext;
//
//    public FetchURL(Context context) {
//        mContext = context;
//    }
//
//    public void doInBackground(String url, final FetchURLCallback callback) {
//        RequestQueue queue = Volley.newRequestQueue(mContext);
//
//        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
//                new Response.Listener<String>() {
//                    @Override
//                    public void onResponse(String response) {
//                        callback.onSuccess(response);
//                    }
//                }, new Response.ErrorListener() {
//            @Override
//            public void onErrorResponse(VolleyError error) {
//                callback.onError(error.toString());
//            }
//        });
//
//        queue.add(stringRequest);
//    }
//
//    public interface FetchURLCallback {
//        void onSuccess(String result);
//        void onError(String error);
//    }
//}



package com.example.loginsignup.mapas;

import android.content.Context;
import android.util.Log;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

public class FetchURL {

    private static final String TAG = "FetchURL";
    private final Context mContext;

    public FetchURL(Context context) {
        mContext = context;
    }

    public void doInBackground(String url, final FetchURLCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(mContext);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        callback.onSuccess(response);
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                callback.onError(error.toString());
            }
        });

        queue.add(stringRequest);
    }

    public interface FetchURLCallback {
        void onSuccess(String result);
        void onError(String error);
    }
}
