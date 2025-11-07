package com.example.agendaapp.network;

import com.example.agendaapp.model.Contacto;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.DELETE;
import retrofit2.http.Path;
import retrofit2.http.PUT;

public interface ApiService {
    @POST("api/contactos")
    Call<Contacto> crearContacto(@Body Contacto contacto);
    @GET("api/contactos")
    Call<List<Contacto>> obtenerContactos();
    @DELETE("api/contactos/{id}")
    Call<Void> eliminarContacto(@Path("id") Long id);
    @PUT("api/contactos/{id}")
    Call<Contacto> actualizarContacto(
            @Path("id") Long id,
            @Body Contacto contacto
    );
}