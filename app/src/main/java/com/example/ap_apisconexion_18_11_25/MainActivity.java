package com.example.ap_apisconexion_18_11_25;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ap_apisconexion_18_11_25.api.ApiClient;
import com.example.ap_apisconexion_18_11_25.api.ApiService;
import com.example.ap_apisconexion_18_11_25.models.PlatoDto;
import com.example.ap_apisconexion_18_11_25.models.PlatoResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private EditText etNombre, etDescripcion, etPrecio;
    private Button btnAgregar;
    private ListView listViewProductos;
    private ProductoAdapter adapter;
    private List<Producto> listaProductos;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        apiService = ApiClient.getApiService();

        etNombre = findViewById(R.id.etNombre);
        etDescripcion = findViewById(R.id.etDescripcion);
        etPrecio = findViewById(R.id.etPrecio);
        btnAgregar = findViewById(R.id.btnAgregar);
        listViewProductos = findViewById(R.id.listViewProductos);

        listaProductos = new ArrayList<>();
        adapter = new ProductoAdapter(this);
        adapter.setProductos(listaProductos);
        listViewProductos.setAdapter(adapter);

        cargarProductos();
        btnAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                agregarProducto();
            }
        });
    }

    private void cargarProductos() {
        Call<List<PlatoResponse>> call = apiService.getPlatos();
        call.enqueue(new Callback<List<PlatoResponse>>() {
            @Override
            public void onResponse(Call<List<PlatoResponse>> call, Response<List<PlatoResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaProductos.clear();
                    for (PlatoResponse plato : response.body()) {
                        Producto producto = new Producto(
                                plato.getId(),
                                plato.getNombre(),
                                plato.getDescripcion() != null ? plato.getDescripcion() : "",
                                plato.getPrecio()
                        );
                        listaProductos.add(producto);
                    }
                    adapter.notifyDataSetChanged();
                    Toast.makeText(MainActivity.this, "Productos cargados: " + listaProductos.size(), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Error al cargar: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<PlatoResponse>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void agregarProducto() {
        String nombre = etNombre.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String precioStr = etPrecio.getText().toString().trim();

        if (nombre.isEmpty()) {
            etNombre.setError("El nombre es requerido");
            etNombre.requestFocus();
            return;
        }

        if (precioStr.isEmpty()) {
            etPrecio.setError("El precio es requerido");
            etPrecio.requestFocus();
            return;
        }

        try {
            double precio = Double.parseDouble(precioStr);
            if (precio < 0) {
                etPrecio.setError("El precio debe ser mayor a 0");
                etPrecio.requestFocus();
                return;
            }

            PlatoDto platoDto = new PlatoDto(nombre, descripcion, precio, true, 1);

            btnAgregar.setEnabled(false);

            Call<PlatoResponse> call = apiService.createPlato(platoDto);
            call.enqueue(new Callback<PlatoResponse>() {
                @Override
                public void onResponse(Call<PlatoResponse> call, Response<PlatoResponse> response) {
                    btnAgregar.setEnabled(true);
                    if (response.isSuccessful() && response.body() != null) {
                        etNombre.setText("");
                        etDescripcion.setText("");
                        etPrecio.setText("");

                        Toast.makeText(MainActivity.this, "Producto agregado exitosamente", Toast.LENGTH_SHORT).show();
                        
                        cargarProductos();
                    } else {
                        Toast.makeText(MainActivity.this, "Error al agregar: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<PlatoResponse> call, Throwable t) {
                    btnAgregar.setEnabled(true);
                    Toast.makeText(MainActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });

        } catch (NumberFormatException e) {
            etPrecio.setError("Ingrese un precio válido");
            etPrecio.requestFocus();
        }
    }
}