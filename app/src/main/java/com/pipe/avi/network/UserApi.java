package com.pipe.avi.network;

import java.util.Map;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface UserApi {

    @PUT("api/perfilaspirante/{id}")
    Call<Void> updateProfile(
        @Path("id") int id,
        @Header("Authorization") String token,
        @Body Map<String, Object> body
    );

    @PATCH("api/aspirantes/{id}")
    Call<Void> updatePhoto(
        @Path("id") int id,
        @Header("Authorization") String token,
        @Body Map<String, String> body
    );
}