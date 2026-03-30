package com.thatcuteone.nrcStandalone.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.thatcuteone.nrcStandalone.installer.NRCInstaller;
import lombok.Getter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
@Slf4j
public class ModrinthSource implements ModSource{
    URI baseURL = NRCInstaller.getInstance().getRepositoryURI("modrinth");
    @Getter
    private String projectID;
    @Getter
    private String projectSlug;

    public ModrinthSource(String projectId, String projectSlug) {
        this.projectSlug = projectSlug;
        this.projectID = projectId;
    }


    public URI parseURI(@NonNull String versionID) {
        String filename = parseFilename(versionID);
        return baseURL.resolve(String.format("maven/modrinth/%s/%s/%s",projectID,versionID,filename));
    }

    public String parseFilename(@NonNull String versionID) {
        return String.format("%s-%s.jar",projectID,versionID);
    }

    public static ModSource fromJson(JsonObject json) {
        return new ModrinthSource(
                json.get("projectId").getAsString(),
                json.get("projectSlug").getAsString()
        );
    }

    public String parseAlternateFilename(@NonNull String versionID) {
        return String.format("%s-%s.jar",projectSlug,versionID);
    }

    public URI parseAlternateURL(@NonNull String versionID) {
        String filename = parseAlternateFilename(versionID);
        return baseURL.resolve(String.format("maven/modrinth/%s/%s/%s",projectSlug,versionID,filename));
    }
}
