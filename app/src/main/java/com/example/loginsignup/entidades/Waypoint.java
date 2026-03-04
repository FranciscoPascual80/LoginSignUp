package com.example.loginsignup.entidades;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

import com.google.android.gms.maps.model.LatLng;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class Waypoint {
    public LatLng location;
    public String nombre;
    public String telefono;
    public String horarioInicio;
    public String horarioFin;
}
