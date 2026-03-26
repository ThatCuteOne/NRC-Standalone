package com.thatcuteone.nrcStandalone.util;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
@Slf4j
public class Network {
    public static JsonObject getRequest(URI url) throws IOException, InterruptedException {
        log.info("Making GET request to {}",url);
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(url)
                .GET()
                .build();
        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
        Gson gson = new Gson();
        return gson.fromJson(response.body(), JsonObject.class);
    }
    public static JsonObject getRequest(String url) throws IOException, InterruptedException {
        return getRequest(URI.create(url));
    }
}
