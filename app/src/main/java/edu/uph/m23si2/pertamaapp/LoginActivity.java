package edu.uph.m23si2.pertamaapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import edu.uph.m23si2.pertamaapp.api.ApiResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Path;

public class LoginActivity extends AppCompatActivity {

    private Spinner spinnerProvinsi, spinnerKota;
    private EditText edtNama, edtPassword;
    private Button btnLogin;

    private ApiService apiService;
    private List<ApiResponse> provinsiList = new ArrayList<>();
    private List<ApiResponse> kotaList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtNama = findViewById(R.id.edtNama);
        edtPassword = findViewById(R.id.edtPassword);
        spinnerProvinsi = findViewById(R.id.spinnerProvinsi);
        spinnerKota = findViewById(R.id.spinnerKota);
        btnLogin = findViewById(R.id.btnLogin);

        // Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://www.emsifa.com/api-wilayah-indonesia/api/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        loadProvinsi();

        spinnerProvinsi.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (!provinsiList.isEmpty()) {
                    String provinsiId = provinsiList.get(position).getId();
                    loadKota(provinsiId);
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });

        btnLogin.setOnClickListener(v -> {
            String nama = edtNama.getText().toString();
            String password = edtPassword.getText().toString();
            String provinsi = spinnerProvinsi.getSelectedItem().toString();
            String kota = spinnerKota.getSelectedItem().toString();

            Toast.makeText(LoginActivity.this,
                    "Login sebagai: " + nama + "\nProvinsi: " + provinsi + "\nKota: " + kota,
                    Toast.LENGTH_LONG).show();
        });
    }

    private void loadProvinsi() {
        apiService.getProvinsi().enqueue(new Callback<List<ApiResponse>>() {
            @Override
            public void onResponse(Call<List<ApiResponse>> call, Response<List<ApiResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    provinsiList = response.body();
                    List<String> names = new ArrayList<>();
                    for (ApiResponse prov : provinsiList) {
                        names.add(prov.getName());
                    }
                    spinnerProvinsi.setAdapter(new ArrayAdapter<>(LoginActivity.this,
                            android.R.layout.simple_spinner_dropdown_item, names));
                }
            }

            @Override
            public void onFailure(Call<List<ApiResponse>> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Gagal load provinsi", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadKota(String provinsiId) {
        apiService.getKota(provinsiId).enqueue(new Callback<List<ApiResponse>>() {
            @Override
            public void onResponse(Call<List<ApiResponse>> call, Response<List<ApiResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    kotaList = response.body();
                    List<String> names = new ArrayList<>();
                    for (ApiResponse kota : kotaList) {
                        names.add(kota.getName());
                    }
                    spinnerKota.setAdapter(new ArrayAdapter<>(LoginActivity.this,
                            android.R.layout.simple_spinner_dropdown_item, names));
                }
            }

            @Override
            public void onFailure(Call<List<ApiResponse>> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Gagal load kota", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Retrofit API
    interface ApiService {
        @GET("provinces.json")
        Call<List<ApiResponse>> getProvinsi();

        @GET("regencies/{id}.json")
        Call<List<ApiResponse>> getKota(@Path("id") String provinsiId);
    }
}
