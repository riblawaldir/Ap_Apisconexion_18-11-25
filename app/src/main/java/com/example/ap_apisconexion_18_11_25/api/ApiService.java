package com.example.ap_apisconexion_18_11_25.api;

import com.example.ap_apisconexion_18_11_25.models.PlatoDto;
import com.example.ap_apisconexion_18_11_25.models.PlatoResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {
    
    @GET("api/v1/Plato")
    Call<List<PlatoResponse>> getPlatos();

    @POST("api/v1/Plato")
    Call<PlatoResponse> createPlato(@Body PlatoDto platoDto);
}

