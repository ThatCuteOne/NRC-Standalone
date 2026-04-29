package com.thatcuteone.nrcStandalone.auth;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.thatcuteone.nrcStandalone.Constants;
import com.thatcuteone.nrcStandalone.installer.NetworkHandler;
import liquibase.analytics.AnonymousSeed;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
public class NRCAuthenticator {
    private final NRCUser mcUser;

    public record NRCUser(@NonNull String accessToken,@NonNull String name,@NonNull String profileId) { }


    public NRCAuthenticator(NRCUser user) {
        this.mcUser = user;
    }

    private void authFlow() throws IOException, InterruptedException {
        NetworkHandler network = new NetworkHandler();

        // get server id from Norisk client API
        URI serverIDURL = Constants.getNoriskURI().resolve("launcher/auth/request-server-id");
        JsonObject response = network.postRequestToJson(serverIDURL,null);

        String serverID = response.get("serverId").getAsString();
        String selectedProfile = mcUser.profileId;
        String accessToken = mcUser.accessToken;
        URI mojSessionURI = Constants.getMojangSessionServerURI().resolve("session/minecraft/join");

        JsonObject json = new JsonObject();
        Gson gson = new Gson();
        log.info("TOKEN: "+ accessToken);
        log.info("PROFILE: "+ selectedProfile);
        log.info("SERVERID: "+ serverID);

        json.addProperty("accessToken",accessToken );
        json.addProperty("selectedProfile",selectedProfile);
        json.addProperty("serverId",serverID);

        network.postRequest(mojSessionURI,gson.toJson(json));
        String nrcToken = getAuthTokenFromNRCAPI(serverID);
        log.info("RESULT TOKEN:  {}",nrcToken);

        System.setProperty("norisk.token",nrcToken);

    }

    private String getAuthTokenFromNRCAPI(String serverID) throws IOException, InterruptedException {
        String username = mcUser.name;
        String urlString = String.format("%slauncher/auth/validate/v2?force=true&hwid=%s&username=%s&server_id=%s",
                Constants.getNoriskURI(),
                URLEncoder.encode(getHardwareID(), StandardCharsets.UTF_8),
                URLEncoder.encode(username, StandardCharsets.UTF_8),
                URLEncoder.encode(serverID, StandardCharsets.UTF_8)
        );

        URI uri = URI.create(urlString);
        JsonObject response = new NetworkHandler().postRequestToJson(uri, null);
        log.info(response.toString());
        if (response.has("value")) {
            return response.get("value").getAsString();
        } else {
            throw new IllegalStateException("Response missing 'value' field");
        }

    }


    private static String getHardwareID() {
        AnonymousSeed seed = new AnonymousSeed();
        return seed.generateId();
    }

    public void authenticate() throws IOException, InterruptedException {
        authFlow();
    }

}
