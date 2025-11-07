package com.example.agendaapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.agendaapp.adapter.ContactoAdapter;
import com.example.agendaapp.model.Contacto;
import com.example.agendaapp.network.ApiService;
import com.example.agendaapp.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements ContactoAdapter.OnContactoAccionesListener {

    private EditText editTextNombre, editTextTelefono, editTextEmail;
    private Button btnGuardar;

    private ApiService apiService;
    private static final String TAG = "MainActivity";

    private RecyclerView recyclerViewContactos;
    private ContactoAdapter contactoAdapter;


    private Contacto contactoParaActualizar = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextNombre = findViewById(R.id.editTextNombre);
        editTextTelefono = findViewById(R.id.editTextTelefono);
        editTextEmail = findViewById(R.id.editTextEmail);
        btnGuardar = findViewById(R.id.btnGuardar);
        apiService = RetrofitClient.getApiService();

        recyclerViewContactos = findViewById(R.id.recyclerViewContactos);
        recyclerViewContactos.setLayoutManager(new LinearLayoutManager(this));
        contactoAdapter = new ContactoAdapter(new ArrayList<>(), this);
        recyclerViewContactos.setAdapter(contactoAdapter);

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (contactoParaActualizar != null) {
                    llamarApiParaActualizar();
                } else {
                    crearNuevoContacto();
                }
            }
        });

        cargarContactos();
    }

    private void limpiarFormulario() {
        editTextNombre.setText("");
        editTextTelefono.setText("");
        editTextEmail.setText("");
        btnGuardar.setText("Guardar Contacto");
        contactoParaActualizar = null;
        editTextNombre.requestFocus();
    }

    private void cargarContactos() {
        Call<List<Contacto>> call = apiService.obtenerContactos();
        call.enqueue(new Callback<List<Contacto>>() {
            @Override
            public void onResponse(Call<List<Contacto>> call, Response<List<Contacto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    contactoAdapter.actualizarLista(response.body());
                    Log.d(TAG, "Contactos cargados: " + response.body().size());
                } else {
                }
            }
            @Override
            public void onFailure(Call<List<Contacto>> call, Throwable t) {

            }
        });
    }


    private void crearNuevoContacto() {
        String nombre = editTextNombre.getText().toString().trim();
        String telefono = editTextTelefono.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();

        if (nombre.isEmpty()) {
            Toast.makeText(this, "El nombre es obligatorio", Toast.LENGTH_SHORT).show();
            return;
        }

        Contacto nuevoContacto = new Contacto(nombre, telefono, email);
        Call<Contacto> call = apiService.crearContacto(nuevoContacto);
        call.enqueue(new Callback<Contacto>() {
            @Override
            public void onResponse(Call<Contacto> call, Response<Contacto> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "¡Contacto guardado!", Toast.LENGTH_SHORT).show();
                    limpiarFormulario();
                    cargarContactos();
                } else {
                }
            }
            @Override
            public void onFailure(Call<Contacto> call, Throwable t) {

            }
        });
    }


    @Override
    public void onActualizarClick(Contacto contacto) {
        contactoParaActualizar = contacto;

        editTextNombre.setText(contacto.getNombre());
        editTextTelefono.setText(contacto.getTelefono());
        editTextEmail.setText(contacto.getEmail());

        btnGuardar.setText("Guardar Cambios");

        editTextNombre.requestFocus();
    }

    private void llamarApiParaActualizar() {
        String nombre = editTextNombre.getText().toString().trim();
        String telefono = editTextTelefono.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();

        if (nombre.isEmpty()) {
            Toast.makeText(this, "El nombre es obligatorio", Toast.LENGTH_SHORT).show();
            return;
        }

        Contacto contactoActualizado = new Contacto(nombre, telefono, email);

        Call<Contacto> call = apiService.actualizarContacto(
                contactoParaActualizar.getId(),
                contactoActualizado
        );

        call.enqueue(new Callback<Contacto>() {
            @Override
            public void onResponse(Call<Contacto> call, Response<Contacto> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "¡Contacto actualizado!", Toast.LENGTH_SHORT).show();
                    limpiarFormulario();
                    cargarContactos();
                } else {
                    Toast.makeText(MainActivity.this, "Error al actualizar: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Contacto> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error de red al actualizar", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEliminarClick(Contacto contacto) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar Eliminación")
                .setMessage("¿Estás seguro de que quieres eliminar a " + contacto.getNombre() + "?")
                .setPositiveButton("Sí, Eliminar", (dialog, which) -> {
                    llamarApiParaEliminar(contacto);
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void llamarApiParaEliminar(Contacto contacto) {
        Call<Void> call = apiService.eliminarContacto(contacto.getId());
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Contacto eliminado", Toast.LENGTH_SHORT).show();
                    cargarContactos();
                } else {
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
            }
        });
    }
}