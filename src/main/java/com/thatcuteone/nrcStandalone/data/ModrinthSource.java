package com.thatcuteone.nrcStandalone.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.thatcuteone.nrcStandalone.installer.NRCInstaller;
import lombok.Getter;

import java.net.URI;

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


    public URI parseURI(String versionID) {
        String filename = parseFilename(versionID);
        return baseURL.resolve(String.format("maven/modrinth/%s/%s/%s",projectID,versionID,filename));
    }

    public String parseFilename(String versionID) {
        return String.format("%s-%s",projectID,versionID);
    }

    public static ModSource fromJson(JsonObject json) {
        return new ModrinthSource(
                json.get("projectId").getAsString(),
                json.get("projectSlug").getAsString()
        );
    }

    public String parseAlternateFilename(String versionID) {
        return String.format("%s-%s",projectSlug,versionID);
    }

    public URI parseAlternateURL(String versionID) {
        String filename = parseAlternateFilename(versionID);
        return baseURL.resolve(String.format("maven/modrinth/%s/%s/%s",projectSlug,versionID,filename));
    }
}
