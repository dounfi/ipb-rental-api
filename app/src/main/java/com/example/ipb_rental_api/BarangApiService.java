package com.example.ipb_rental_api;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface BarangApiService {
    @GET("api/barang")
    Call<List<BarangModel>> getAllBarang();

    @POST("api/barang")
    Call<BarangModel> createBarang(@Body BarangModel barang);

    @PUT("api/barang/{id}")
    Call<BarangModel> updateBarang(@Path("id") String id, @Body BarangModel barang);

    @DELETE("api/barang/{id}")
    Call<Void> deleteBarang(@Path("id") String id);
}
