package sv.elfierraso.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import sv.elfierraso.model.Proveedores;

import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.*;
import java.util.List;

public class ProveedorService {

    private final String BASE_URL = "http://localhost:5205/api/Proveedores";
    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();


    public List<Proveedores> getAll() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        Type listType = new TypeToken<List<Proveedores>>(){}.getType();
        return gson.fromJson(response.body(), listType);
    }

    public void create(Proveedores proveedor) throws Exception {
        String json = gson.toJson(proveedor);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    public void delete(int id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .DELETE()
                .build();

        client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
