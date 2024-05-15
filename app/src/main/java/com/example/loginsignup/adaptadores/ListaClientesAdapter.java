package com.example.loginsignup.adaptadores;


//import static androidx.appcompat.graphics.drawable.DrawableContainerCompat.Api21Impl.getResources;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.example.loginsignup.R;
import com.example.loginsignup.entidades.Clientes;

import java.util.ArrayList;
import java.util.List;

public class ListaClientesAdapter extends RecyclerView.Adapter<ListaClientesAdapter.ClienteViewHolder> {

    private ArrayList<Clientes> listaClientes;

    public static List<Clientes> clientesSeleccionados = new ArrayList<>();


    public ListaClientesAdapter(ArrayList<Clientes> listaClientes) {
        this.listaClientes = listaClientes;
    }

    @NonNull
    @Override
    public ClienteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.lista_item_cliente, parent, false);
        return new ClienteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClienteViewHolder holder, int position) {
        Clientes cliente = listaClientes.get(position);

        holder.viewNombre.setText(cliente.getNombre());
        holder.viewDireccion.setText(cliente.getDireccion());
        holder.viewPoblacion.setText(cliente.getPoblacion());

        holder.itemView.setBackgroundColor(holder.isSelected ? Color.rgb(52,247,180) : Color.rgb(37,33,33));
    }

    @Override
    public int getItemCount() {
        return listaClientes.size();
    }
    
    public class ClienteViewHolder extends RecyclerView.ViewHolder {

        private TextView viewNombre, viewDireccion, viewPoblacion;
        private boolean isSelected = false;

        public ClienteViewHolder(@NonNull View itemView) {
            super(itemView);

            viewNombre = itemView.findViewById(R.id.viewNombre);
            viewDireccion = itemView.findViewById(R.id.viewDireccion);
            viewPoblacion = itemView.findViewById(R.id.viewPoblacion);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    isSelected = !isSelected;
                    if(isSelected) {
                        clientesSeleccionados.add(listaClientes.get(getBindingAdapterPosition()));
                    } else {
                        clientesSeleccionados.remove(listaClientes.get(getBindingAdapterPosition()));
                    }
                    notifyItemChanged(getBindingAdapterPosition());


                }
            });

        }

    }
    public static List<Clientes> getClientesSeleccionados() {
        return clientesSeleccionados;
    }
}



