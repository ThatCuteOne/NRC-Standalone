package com.thatcuteone.nrcStandalone.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.thatcuteone.nrcStandalone.Constants;
import com.thatcuteone.nrcStandalone.installer.NetworkHandler;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpResponse;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

@Slf4j
public class NoriskMod {
    @Getter
    private String id;
    private String displayName;
    private ModSource source;
    private Map<String, CompatibilityEntry> compatibility;
    @Getter
    private IndexEntry linkedLocalMod;

    public void linkIndexedMod(IndexEntry indexMod) {
        this.linkedLocalMod = indexMod;
    }

    public NoriskMod(String id, String displayName, ModSource source, Map<String, CompatibilityEntry> compatibilityEntryMap) {
        this.id = id;
        this.displayName = displayName;
        this.source = source;
        this.compatibility = compatibilityEntryMap;

    }


    private static ModSource makeSource(JsonObject jsonSourceObj) {
            String sourceType = jsonSourceObj.get("type").getAsString();

            if (Objects.equals(SourceType.MODRINTH.getValue(), sourceType)) {
                // make modrinth source obj
                return ModrinthSource.fromJson(jsonSourceObj);

            } else if (Objects.equals(SourceType.MAVEN.getValue(), sourceType)) {
                // make maven source obj
                return MavenSource.fromJson(jsonSourceObj);
            } else if (Objects.equals(SourceType.URL.getValue(), sourceType)) {
                //TODO
                // make url source obj
                return null;
            }
            throw new IllegalStateException(String.format( "Invalid Sourcetype %s",sourceType));
    }

    public static NoriskMod fromJson(JsonObject jsonObject) {
        try {
            String id = jsonObject.get("id").getAsString();
            String displayName = jsonObject.get("displayName").getAsString();
            JsonObject jsonSourceObj = jsonObject.get("source").getAsJsonObject();
            ModSource source  = makeSource(jsonSourceObj);


            Map<String,CompatibilityEntry> compatibilityEntryMap = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : jsonObject.get("compatibility").getAsJsonObject().asMap().entrySet()) {

                JsonObject json = entry.getValue().getAsJsonObject();
                if (json.get("fabric") == null) continue;
                ModSource compatSource = null;
                JsonElement sourcejson = json.get("fabric").getAsJsonObject().get("source");
                if ( sourcejson != null && sourcejson.isJsonObject() ) compatSource = makeSource(sourcejson.getAsJsonObject());


                compatibilityEntryMap.put(
                        entry.getKey(),
                        new CompatibilityEntry(
                                entry.getKey(),
                                entry.getValue().getAsJsonObject().get("fabric").getAsJsonObject().get("identifier").getAsString(),
                                compatSource
                        )
                );
            }




            return new NoriskMod(
                    id,
                    displayName,
                    source,
                    compatibilityEntryMap

            );

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public boolean isUpToDate() {
        CompatibilityEntry compatEntry = getCompatibleData();
        if(linkedLocalMod == null) return false;
        return (Objects.equals(linkedLocalMod.VERSION, compatEntry.getModVersionIdentifier()));
    }
    // I HATE ALL OF THIS OML
    private HttpResponse<Path> attemptDownload(
            NetworkHandler networkHandler,
            URI primary,
            URI fallback,
            Path primaryPath,
            Path fallbackPath,
            String hash
    ) throws IOException, InterruptedException {

        HttpResponse<Path> response = networkHandler.downloadFile(primary, primaryPath,hash,false);

        if (response.statusCode() == 200) {
            return response;
        }

        if (fallback != null) {
            return networkHandler.downloadFile(fallback, fallbackPath,hash,false);
        }

        Thread.sleep(10_000);
        return networkHandler.downloadFile(primary, primaryPath,hash,false);
    }

    public CompatibilityEntry getCompatibleData() {
        return compatibility.get(Constants.getGameVersion());
    };

    private String getHash(NetworkHandler networkHandler,URI baseurl) {
        URI hashURL = URI.create(baseurl.toString() + ".sha1");
        String response;
        try {
            response = networkHandler.getRequest(hashURL);
        } catch (IOException | InterruptedException e) {
            log.warn(String.format("Failed to fetch hash for mod: %s",displayName),e);
            return null;
        }
        return response;

    }

    public CompletableFuture<Path> installMod(Path dir, NetworkHandler networkHandler) {
        return CompletableFuture.supplyAsync(() -> {
            CompatibilityEntry compatibilityEntry = getCompatibleData();

            if (compatibilityEntry.isEmpty()) throw new IllegalStateException("No compatible mod version found for mod: " + id);;
            if (compatibilityEntry.getSource() != null) {
                source = getCompatibleData().getSource();
            }

            String modVersion = compatibilityEntry.getModVersionIdentifier();
            URI url = source.parseURI(modVersion);

            String hash = getHash(networkHandler,url);

            String filename = source.parseFilename(modVersion);
            Path targetPath = dir.resolve(filename);
            // lowkey useless code but whatever
            Path backupPath = Paths.get(targetPath + ".backup");
            if(Files.exists(targetPath)) {
                try {
                    Files.move(targetPath, backupPath, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    log.warn("Couldn't create backup file: ",e);
                }
            }
            URI fallbackURL = null;
            String fallbackFilename = null;
            Path fallbackPath = null;
            if (source instanceof ModrinthSource modrinthSource) {
                fallbackURL = modrinthSource.parseAlternateURL(modVersion);
                fallbackFilename = modrinthSource.parseFilename(modVersion);
                fallbackPath = dir.resolve(fallbackFilename);
            }

            try {
                HttpResponse<Path> response = attemptDownload(
                        networkHandler,
                        url,
                        fallbackURL,
                        targetPath,
                        fallbackPath,
                        hash
                );
                try {Files.deleteIfExists(backupPath);} catch (IOException e) {
                    log.warn("failed to delete backup file: {}",backupPath);
                }
                if (linkedLocalMod  != null )
                {
                    try {Files.deleteIfExists(linkedLocalMod.FILE);} catch (IOException e) {
                        log.warn("failed to old mod file: {}",linkedLocalMod.FILE);
                    }
                }
                linkedLocalMod = new IndexEntry(
                        id,
                        modVersion,
                        response.body()
                );





                return response.body();
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException("Failed to download mod " + id + " from " + url, e);
            }

        });
    }
}

