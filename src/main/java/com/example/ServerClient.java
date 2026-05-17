package com.example;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class ServerClient {

    private final String baseUrl;

    public ServerClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    private String fetchJson(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int status = conn.getResponseCode();
            if (status != 200) {
                System.out.println("Serverfel: HTTP " + status);
                return null;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            conn.disconnect();

            return sb.toString();

        } catch (IOException e) {
            System.out.println("Kunde inte nå servern: " + e.getMessage());
            return null;
        }
    }

    public ArrayList<Book> fetchBooks() {
        ArrayList<Book> books = new ArrayList<>();

        String json = fetchJson(baseUrl + "/books");
        if (json == null) return books;

        try {
            JsonArray jsonArray;
            if (json.trim().startsWith("[")) {
                jsonArray = JsonParser.parseString(json).getAsJsonArray();
            } else {
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                jsonArray = root.getAsJsonArray("books");
            }

            for (int i = 0; i < jsonArray.size(); i++) {
                JsonObject obj = jsonArray.get(i).getAsJsonObject();
                books.add(new Book(
                    obj.get("id").getAsString(),
                    obj.get("title").getAsString(),
                    obj.get("author").getAsString(),
                    obj.get("genre").getAsString(),
                    obj.get("pages").getAsInt(),
                    obj.get("isAvailable").getAsBoolean()
                ));
            }

        } catch (Exception e) {
            System.out.println("Fel vid tolkning av bokdata: " + e.getMessage());
        }

        return books;
    }

    public ArrayList<Magazine> fetchMagazines() {
        ArrayList<Magazine> magazines = new ArrayList<>();

        String json = fetchJson(baseUrl + "/magazines");
        if (json == null) return magazines;

        try {
            JsonArray jsonArray;
            if (json.trim().startsWith("[")) {
                jsonArray = JsonParser.parseString(json).getAsJsonArray();
            } else {
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                jsonArray = root.getAsJsonArray("magazines");
            }

            for (int i = 0; i < jsonArray.size(); i++) {
                JsonObject obj = jsonArray.get(i).getAsJsonObject();
                magazines.add(new Magazine(
                    obj.get("id").getAsString(),
                    obj.get("title").getAsString(),
                    obj.get("issueNumber").getAsInt(),
                    obj.get("category").getAsString(),
                    obj.get("publishedYear").getAsInt(),
                    obj.get("isAvailable").getAsBoolean()
                ));
            }

        } catch (Exception e) {
            System.out.println("Fel vid tolkning av tidningsdata: " + e.getMessage());
        }

        return magazines;
    }
}
