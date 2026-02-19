package sv.elfierraso.service;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import sv.elfierraso.model.Ventas;

import java.io.*;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

public class VentaService {

    // AJUSTA ESTO a tu API real:
    private final String baseUrl = "http://localhost:5205/api/Ventas";

    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .create();

    private static final Type LIST_VENTAS = new TypeToken<List<Ventas>>() {}.getType();

    /* ---------- GET ALL ---------- */
    public List<Ventas> getAll() throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(baseUrl).openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(12000);

        int code = conn.getResponseCode();

        String body = readAll(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());

        if (code < 200 || code >= 300) {
            throw new RuntimeException("HTTP " + code + " -> " + body);
        }

        // Soporta: [ ... ]  ó  { data: [ ... ] } / { items: [ ... ] } / { ventas: [ ... ] }
        JsonElement root = JsonParser.parseString(body);

        if (root.isJsonArray()) {
            return gson.fromJson(root, LIST_VENTAS);
        }

        if (root.isJsonObject()) {
            JsonObject obj = root.getAsJsonObject();

            // Intenta llaves comunes
            JsonArray arr = null;
            if (obj.has("data") && obj.get("data").isJsonArray()) arr = obj.getAsJsonArray("data");
            else if (obj.has("items") && obj.get("items").isJsonArray()) arr = obj.getAsJsonArray("items");
            else if (obj.has("ventas") && obj.get("ventas").isJsonArray()) arr = obj.getAsJsonArray("ventas");
            else if (obj.has("value") && obj.get("value").isJsonArray()) arr = obj.getAsJsonArray("value");

            if (arr != null) {
                return gson.fromJson(arr, LIST_VENTAS);
            }
        }

        throw new RuntimeException("JSON inesperado (no array / no wrapper conocido): " + body);
    }

    /* ---------- POST ---------- */
    public void create(Ventas venta) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(baseUrl).openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(12000);

        String json = gson.toJson(venta);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(json.getBytes(StandardCharsets.UTF_8));
        }

        int code = conn.getResponseCode();
        if (code != 200 && code != 201) {
            String err = readAll(conn.getErrorStream());
            throw new RuntimeException("HTTP " + code + " -> " + err);
        }
    }

    /* ---------- UPDATE (PUT) ---------- */
    public void update(int id, Ventas venta) throws Exception {
        String url = baseUrl + "/" + id;

        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("PUT"); // Si tu API usa PATCH, te digo abajo cómo hacerlo pro
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(12000);

        String json = gson.toJson(venta);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(json.getBytes(StandardCharsets.UTF_8));
        }

        int code = conn.getResponseCode();
        if (code != 200 && code != 204) {
            String err = readAll(conn.getErrorStream());
            throw new RuntimeException("HTTP " + code + " -> " + err);
        }
    }

    /* ---------- DELETE ---------- */
    public void delete(int id) throws Exception {
        String url = baseUrl + "/" + id;

        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("DELETE");
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(12000);

        int code = conn.getResponseCode();
        if (code != 200 && code != 204) {
            String err = readAll(conn.getErrorStream());
            throw new RuntimeException("HTTP " + code + " -> " + err);
        }
    }

    /* ---------- Helpers ---------- */

    private static String readAll(InputStream is) throws IOException {
        if (is == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    // Gson adapter para LocalDate (evita reflection que revienta en Java 21)
    private static class LocalDateAdapter implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {
        @Override
        public JsonElement serialize(LocalDate src, Type typeOfSrc, JsonSerializationContext context) {
            return src == null ? JsonNull.INSTANCE : new JsonPrimitive(src.toString()); // yyyy-MM-dd
        }

        @Override
        public LocalDate deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            if (json == null || json.isJsonNull()) return null;

            String s = json.getAsString();
            // Si viene "2026-02-18T00:00:00", recorta a fecha
            if (s.length() >= 10) s = s.substring(0, 10);

            return LocalDate.parse(s);
        }
    }
}