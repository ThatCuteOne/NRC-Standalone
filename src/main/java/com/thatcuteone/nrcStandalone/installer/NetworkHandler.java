package com.thatcuteone.nrcStandalone.installer;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.thatcuteone.nrcStandalone.Constants;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.Semaphore;

@Slf4j
public class NetworkHandler {
    private final int maxNetworkOperations;
    private final Semaphore semaphore;
    public NetworkHandler(){
        this.maxNetworkOperations = Constants.getConcurrentNetworkOperations();
        this.semaphore = new Semaphore(maxNetworkOperations);
    }
    public NetworkHandler(int max_network_operations){
        this.maxNetworkOperations = max_network_operations;
        this.semaphore = new Semaphore(maxNetworkOperations);
    }




    public JsonObject postRequestToJson(URI url,String body) throws IOException, InterruptedException {
        Gson gson = new Gson();
        String response = postRequest(url,body);
        return gson.fromJson(response, JsonObject.class);
    }
    public String postRequest(URI url,String body) throws IOException,InterruptedException {
        semaphore.acquire();
        try {
            log.info("Making POST request to {}", url);
            HttpRequest.BodyPublisher bodyClass;
            if (body == null) {
                bodyClass = HttpRequest.BodyPublishers.noBody();
            } else {
                bodyClass = HttpRequest.BodyPublishers.ofString(body);
            }

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(url)
                    .header("Content-Type", "application/json")
                    .POST(bodyClass).timeout(Duration.ofSeconds(30))
                    .build();
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            return response.body();

        } finally {
            semaphore.release();
        }

    }

    public String getRequest(URI url) throws IOException, InterruptedException {
        semaphore.acquire();
        try {
            log.info("Making GET request to {}", url);
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(url)
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            return response.body();
        } finally {
            semaphore.release();
        }
    }
    public JsonObject getRequestToJson(String url) throws IOException, InterruptedException {
        return getRequestToJson(URI.create(url));
    }
    public JsonObject getRequestToJson(URI url) throws IOException, InterruptedException {
        Gson gson = new Gson();
        String response = getRequest(url);
        return gson.fromJson(response, JsonObject.class);
    }



    public String getRequest(String url) throws IOException, InterruptedException {
        return getRequest(URI.create(url));
    }
    public HttpResponse<Path> downloadFile(URI url, Path targetPath,String hash, boolean verifyHash) {
        return downloadFile(url,targetPath,hash,3,verifyHash);
    }

    public HttpResponse<Path> downloadFile(URI url, Path targetPath,String hash,int maxRetry,boolean verifyHash) {
        HttpResponse<Path> response = null;
        int attempts = 0;
        // TODO make these configurable
        // like this is ugly but im to lazy to make it properly
        int cooldown = 5;
        int cooldownScaleFactor = 2;
        boolean success = false;

        while (attempts < maxRetry && !success) {
            attempts++;
            try {
                semaphore.acquire();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while acquiring semaphore", e);
            }

            try {
                    final HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.ALWAYS).build();
                    HttpRequest request = HttpRequest.newBuilder(url).GET().build();
                    response = client.send(request, HttpResponse.BodyHandlers.ofFile(targetPath));
                    if (response.statusCode() == 200) {success = true;}
                    else {
                        if (response.statusCode() == 404) {
                            semaphore.release();
                            return response;
                        }
                        log.warn("Download failed with status code: {}. Attempt {}/{}", response.statusCode(), attempts, maxRetry);
                        Thread.sleep(cooldown * 1000L);
                        cooldown *= cooldownScaleFactor;
                    }
            } catch (IOException | InterruptedException e) {
                log.warn("Download attempt {}/{} failed: {}", attempts, maxRetry, e);
                try {
                    if (response.statusCode() == 404) {
                        semaphore.release();
                        return response;
                    }
                    Thread.sleep(cooldown * 1000L);
                    cooldown *= cooldownScaleFactor;
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();

                    throw new RuntimeException("Retry interrupted", ie);
                }
            }
            finally {
                semaphore.release();
            }

        }// verify hash
    if (success) {
        String downloadedFileHashsha1 = FileUtil.calcSHA1Hash(response.body());
        String downloadedFileHashmd5 = FileUtil.calcMD5Hash(response.body());
        if (!downloadedFileHashsha1.equals(hash) && !downloadedFileHashmd5.equals(hash)) {
            if (verifyHash) throw new IllegalStateException(
                    String.format("Hash verification failed. Expected: %s, Got: %s",
                            hash, downloadedFileHashsha1)
            );
            log.warn("Hash mismatch detected for file: {} expected: {} but got {}",targetPath.getFileName(),hash,downloadedFileHashsha1);
        }
    }

        return response;
    }
}
