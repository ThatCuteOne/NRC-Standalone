package com.thatcuteone.nrcStandalone.installer;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.thatcuteone.nrcStandalone.Constants;
import com.thatcuteone.nrcStandalone.data.NoriskPack;
import com.thatcuteone.nrcStandalone.util.Network;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class NRCInstaller {
    @Getter
    private static final URI noriskURI = Constants.getNoriskURI();

    private static Map<String,URI> repositoryReferences;

    private static NRCInstaller instance;
    private static JsonObject rawNoriskAPIResponse;
    private static Map<String,NoriskPack> noriskPacks ;

    private NRCInstaller() {}


    public static NRCInstaller getInstance() {
        if (instance == null) {
            instance = new NRCInstaller();
        }
        return instance;
    }
    private static NoriskPack parseNoriskPack(JsonObject rawJson,String id) {
        return NoriskPack.fromJson(rawJson,id);
    }


    private static JsonObject getNRCModpacksFromAPI(){
        JsonObject response;
        try {
            response = Network.getRequest(getNoriskURI().resolve("launcher/modpacks-v3"));
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        rawNoriskAPIResponse = response;
        return response;

    }
    private static Map<String,NoriskPack> parseAllPacksFromResponse(JsonObject response){
        Map<String,NoriskPack> packs = new HashMap<>();
        for (String key : response.get("packs").getAsJsonObject().keySet()) {
            JsonObject rawPack = response.getAsJsonObject("packs").getAsJsonObject(key);
            NoriskPack pack = parseNoriskPack(rawPack,key);
            packs.put(key,pack);
        }
        return packs;
    };

    public Map<String,NoriskPack> getNRCPacks() {
        if (noriskPacks != null) return noriskPacks;
        if (rawNoriskAPIResponse != null) {
            noriskPacks = parseAllPacksFromResponse(rawNoriskAPIResponse);
            return noriskPacks;
        }
        JsonObject apiData = getNRCModpacksFromAPI();
        noriskPacks = parseAllPacksFromResponse(apiData);
        return noriskPacks;
    }
    public NoriskPack getPackFromID(String ID) {
        return getNRCPacks().get(ID);
    }
    private Map<String,URI> parseRepoRefs(JsonObject rawData) {
        Map<String,URI> repoMap = new HashMap<String,URI>();
        for (Map.Entry<String, JsonElement> entry : rawData.asMap().entrySet() ) {
            String id = entry.getKey();
            URI url = URI.create(entry.getValue().getAsString());
            repoMap.put(id,url);
        }
        return repoMap;

    }
    public Map<String,URI> getRepositoryReferences() {
        if (repositoryReferences != null) return repositoryReferences;
        Map<String,URI> repoRefs;
        if (rawNoriskAPIResponse != null) {
            repositoryReferences = parseRepoRefs(rawNoriskAPIResponse.get("repositories").getAsJsonObject());
        } else {
            JsonObject apiData = getNRCModpacksFromAPI();
            repositoryReferences = parseRepoRefs(apiData);
        }
        return repositoryReferences;

    }

    public URI getRepositoryURI(String ID) {
        return getRepositoryReferences().get(ID);
    }

    public void installNRCPack(String ID) {
        log.info("Installing {}",ID);
        //TODO Install the pack/update it


    }
}
