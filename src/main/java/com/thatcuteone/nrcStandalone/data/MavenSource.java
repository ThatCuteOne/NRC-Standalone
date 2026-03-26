package com.thatcuteone.nrcStandalone.data;

import com.google.gson.JsonObject;
import com.thatcuteone.nrcStandalone.installer.NRCInstaller;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;

@Slf4j
public class MavenSource implements ModSource{
    private String repositoryRef;
    private String groupID;
    private String artifactID;

    private URI baseURL = NRCInstaller.getInstance().getRepositoryURI(repositoryRef);

    public MavenSource(String repositoryRef, String groupId, String artifactId) {
        this.repositoryRef = repositoryRef;
        this.groupID = groupId;
        this.artifactID = artifactId;
    }

    public URI parseURI(String versionID) {
        String group = groupID.replace(".","/");
        String filename = parseFilename(versionID);
        return baseURL.resolve(String.format("%s/%s/%s/%s/%s",group,artifactID,versionID,filename));
    }
    public static ModSource fromJson(JsonObject json) {
        return new MavenSource(
                json.get("repositoryRef").getAsString(),
                json.get("groupId").getAsString(),
                json.get("artifactId").getAsString()
        );
    }
    public String parseFilename(String versionID) {
        return String.format("%s-%s",artifactID,versionID);
    }
}
