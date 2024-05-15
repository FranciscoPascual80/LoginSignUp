package com.example.loginsignup.databases;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.Nullable;

import com.example.loginsignup.ClientesActivity;
import com.example.loginsignup.entidades.Clientes;

import java.util.ArrayList;
import java.util.Collections;

public class DbClientes extends DbHelper {

    Context context;
    long id;


    public DbClientes(@Nullable Context context) {
        super(context);
        this.context = context;

    }

    public long insertarCliente(String email, String nombre, String direccion, String poblacion, Integer codigo_postal,
                                Integer telefono, Integer inicio_descarga, Integer fin_descarga) {


        try {
            DbHelper dbHelper = new DbHelper(context);
            SQLiteDatabase db = dbHelper.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put(COLUMN_NAME, nombre);
            values.put(COLUMN_ADDRESS, direccion);
            values.put(COLUMN_CITY, poblacion);
            values.put(COLUMN_POSTAL_CODE, codigo_postal);
            values.put(COLUMN_PHONE, telefono);
            values.put(COLUMN_DELIVERY_START, inicio_descarga);
            values.put(COLUMN_DELIVERY_END, fin_descarga);

            id = db.insert(TABLE_CLIENTS, null, values);

            //aqui llamamos al metodo para rellenar la tabla Relacion
            String userEmail = getNewUserEmail();
            insertRelation(userEmail, id);



            db.close();
        } catch (Exception e) {
            e.toString();
        }
        return id;
    }

    public long getUltimoIdCliente(){
        return id;
    }



    public ArrayList <Clientes> mostrarClientes() {
        DbHelper dbHelper = new DbHelper(context);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ArrayList<Clientes> listaClientes = new ArrayList<>();
        Clientes cliente  = null;
        Cursor cursorClientes = null;

        String userEmail = ClientesActivity.getuserEmail();

        cursorClientes = db.rawQuery("SELECT clients.nombre, clients.direccion, clients.poblacion, " +
                "clients.codigo_postal, " + "clients.telefono, " + "clients.inicio_descarga, " + "clients.fin_descarga " +
                " FROM " + TABLE_RELATION1 +
                " JOIN " + TABLE_CLIENTS + " ON " + TABLE_RELATION1 + "." + COLUMN_USER_ID + " = clients.id " +
                " WHERE " + TABLE_RELATION1 + "." + COLUMN_EMAIL + " = ?", new String[]{userEmail});


        if(cursorClientes.moveToFirst()) {
            do {
                cliente = new Clientes();
                cliente.setId((int)getUltimoIdCliente());
                cliente.setNombre(cursorClientes.getString(0));
                cliente.setDireccion(cursorClientes.getString(1));
                cliente.setPoblacion(cursorClientes.getString(2));
//                cliente.set(cursorClientes.getString(2));
//                cliente.setPoblacion(cursorClientes.getString(2));
//                cliente.setPoblacion(cursorClientes.getString(2));
//                cliente.setPoblacion(cursorClientes.getString(2));


                listaClientes.add(cliente);
            }while(cursorClientes.moveToNext());

            cursorClientes.close();

        }

        Collections.sort(listaClientes,(o1, o2) -> o1.getNombre().compareTo(o2.getNombre()));

        return listaClientes;
    }


    public Cursor getClientByData(String nombre, String direccion, String poblacion) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID, COLUMN_NAME, COLUMN_ADDRESS, COLUMN_CITY, COLUMN_POSTAL_CODE, COLUMN_PHONE, COLUMN_DELIVERY_START, COLUMN_DELIVERY_END};
        String selection = COLUMN_NAME + "=? AND " + COLUMN_ADDRESS + "=? AND " + COLUMN_CITY + "=?";
        String[] selectionArgs = {nombre, direccion, poblacion};
        return db.query(TABLE_CLIENTS, columns, selection, selectionArgs, null, null, null);
    }


    public void modificarCliente(long idCliente, String nuevoNombre, String nuevaDireccion, String nuevaPoblacion,
                                 Integer nuevoCodigoPostal, Integer nuevoTelefono, Integer nuevoInicioDescarga,
                                 Integer nuevoFinDescarga) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put(COLUMN_NAME, nuevoNombre);
            values.put(COLUMN_ADDRESS, nuevaDireccion);
            values.put(COLUMN_CITY, nuevaPoblacion);
            values.put(COLUMN_POSTAL_CODE, nuevoCodigoPostal);
            values.put(COLUMN_PHONE, nuevoTelefono);
            values.put(COLUMN_DELIVERY_START, nuevoInicioDescarga);
            values.put(COLUMN_DELIVERY_END, nuevoFinDescarga);

            int filasActualizadas = db.update(TABLE_CLIENTS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(idCliente)});
            db.close();

            if (filasActualizadas > 0) {
                // Éxito al modificar el cliente
            } else {
                // No se pudo modificar el cliente
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }




}

