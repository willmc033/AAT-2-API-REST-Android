package com.example.agendaapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.agendaapp.R;
import com.example.agendaapp.model.Contacto;
import java.util.List;

public class ContactoAdapter extends RecyclerView.Adapter<ContactoAdapter.ContactoViewHolder> {

    private List<Contacto> listaContactos;
    private OnContactoAccionesListener listener;


    public interface OnContactoAccionesListener {
        void onEliminarClick(Contacto contacto);
        void onActualizarClick(Contacto contacto);
    }


    public ContactoAdapter(List<Contacto> listaContactos, OnContactoAccionesListener listener) {
        this.listaContactos = listaContactos;
        this.listener = listener;
    }


    @NonNull
    @Override
    public ContactoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_contacto, parent, false);
        return new ContactoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactoViewHolder holder, int position) {

        Contacto contacto = listaContactos.get(position);

        holder.tvNombre.setText(contacto.getNombre());
        holder.tvTelefono.setText(contacto.getTelefono());
        holder.tvEmail.setText(contacto.getEmail());

        holder.btnEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onEliminarClick(contacto);
                }
            }
        });

        holder.btnActualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onActualizarClick(contacto);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaContactos.size();
    }

    public void actualizarLista(List<Contacto> nuevaLista) {
        this.listaContactos = nuevaLista;
        notifyDataSetChanged();
    }


    public static class ContactoViewHolder extends RecyclerView.ViewHolder {
        public TextView tvNombre;
        public TextView tvTelefono;
        public TextView tvEmail;
        public Button btnEliminar;
        public Button btnActualizar;

        public ContactoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.textViewNombre);
            tvTelefono = itemView.findViewById(R.id.textViewTelefono);
            tvEmail = itemView.findViewById(R.id.textViewEmail);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
            btnActualizar = itemView.findViewById(R.id.btnActualizar);
        }
    }
}