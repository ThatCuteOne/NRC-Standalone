package com.thatcuteone.nrcStandalone.installer;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.thatcuteone.nrcStandalone.Constants;
import com.thatcuteone.nrcStandalone.data.IndexEntry;
import com.thatcuteone.nrcStandalone.data.ModIndex;
import com.thatcuteone.nrcStandalone.data.NoriskMod;
import com.thatcuteone.nrcStandalone.data.NoriskPack;
import com.thatcuteone.nrcStandalone.data.assets.AssetFile;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.function.Predicate;
import java.util.stream.Stream;

@Slf4j
public class NRCInstaller {
    @Getter
    private static final URI noriskURI = Constants.getNoriskURI();

    private static Map<String,URI> repositoryReferences;

    private static NRCInstaller instance;
    private static JsonObject rawNoriskAPIResponse;
    private static Map<String,NoriskPack> noriskPacks ;
    private static NoriskPack selectedNoriskPack;
    private List<Path> jarFiles;
    @Getter
    private NetworkHandler networkHandler;

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(50);

    private NRCInstaller() {}


    public static synchronized NRCInstaller getInstance() {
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
            NetworkHandler network = new NetworkHandler();
            response = network.getRequestToJson(getNoriskURI().resolve("launcher/modpacks-v3"));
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
    }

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
        Map<String,URI> repoMap = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : rawData.asMap().entrySet() ) {
            String id = entry.getKey();
            URI url = URI.create(entry.getValue().getAsString());
            repoMap.put(id,url);
        }
        return repoMap;

    }
    public Map<String,URI> getRepositoryReferences() {
        if (repositoryReferences != null) return repositoryReferences;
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

    public List<Path> getLocalModFiles(Path modDir) {
        if (jarFiles != null) return jarFiles;
        List<Path> jarFiles = new ArrayList<>();

        Predicate<Path> isRegularFile = Files::isRegularFile;
        Predicate<Path> hasJarExtension = path -> path.toString().endsWith(".jar");

        try (Stream<Path> stream = Files.list(modDir)) {
            stream.filter(isRegularFile.and(hasJarExtension))
                    .forEach(jarFiles::add);
        } catch (IOException e) {
            log.error("",e);
        }

        return jarFiles;
    }

    private CompletableFuture<Void> buildModInstallFutures() throws IOException {
        Path modsFolder = Constants.getNoriskModsFolder();
        if (!(Files.isDirectory(modsFolder) && Files.exists(modsFolder))) {Files.createDirectory(modsFolder);}
            ModIndex index = ModIndex.getInstance();
            Map<String ,NoriskMod> mods = selectedNoriskPack.getMods();

            // link index entries to remote mods
            for ( Map.Entry<String , IndexEntry> indexEntry : index.getIndexMap().entrySet())  {
               IndexEntry entry =  indexEntry.getValue();
               NoriskMod nrcMod = mods.get(entry.ID);
               if (nrcMod != null) nrcMod.linkIndexedMod(entry);
            }

        CompletableFuture<?>[] installFutures = mods.values().stream().map(
                mod -> {
                    if (mod.isUpToDate() || mod.getCompatibleModVersion() == null) return CompletableFuture.completedFuture(null);
                    return mod.installMod(modsFolder,networkHandler).thenApply( path -> {
                        log.info("Successfully installed {}", mod.getId());
                            return path;
                        }
                    ).exceptionally(
                            throwable -> {
                                log.error("Failed to install mod {} : {}", mod.getId(), throwable.getMessage());
                                return null;
                            }
                    );
                })
                .toArray(CompletableFuture[]::new);



        return CompletableFuture.allOf(installFutures)
                .thenRun(() -> System.out.println("All mods installed successfully!"))
                .exceptionally(ex -> {
                    System.err.println("Some mods failed to install: " + ex.toString());
                    return null;
                });

    }
    private CompletableFuture<Void> buildAssetFutures(String assetPack) {
        CompletableFuture<JsonObject> metadata = CompletableFuture.supplyAsync(() -> {
            URI url = Constants.getNoriskURI().resolve("launcher/pack/"+assetPack);
            JsonObject response;
            try {
                response = this.networkHandler.getRequestToJson(url);
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException(e);
            }
            return response;
        });

        return metadata.thenComposeAsync(rawMetadata -> {
                List<CompletableFuture<Void>> downloadFutures = new ArrayList<>();
                NetworkHandler assetNetworkHandler = new NetworkHandler(30);
                JsonObject objects = rawMetadata.get("objects").getAsJsonObject();
                for (Map.Entry<String ,JsonElement> entry : objects.asMap().entrySet()) {
                    String path = entry.getKey();
                    JsonObject json = entry.getValue().getAsJsonObject();
                    AssetFile file =new AssetFile(
                            path,
                            json.get("size").getAsInt(),
                            json.get("hash").getAsString(),
                            assetPack
                    );
                    CompletableFuture<Void> downloadFuture = CompletableFuture.runAsync(() ->
                            file.verifyOrDownload(assetNetworkHandler),
                            EXECUTOR
                    ).exceptionally(exception -> {
                        log.error(exception.getMessage());
                        exception.printStackTrace();
                        return null;
                    });
                    downloadFutures.add(downloadFuture);
                }
                return CompletableFuture.allOf(downloadFutures.toArray(new CompletableFuture[0])).thenRun(()-> System.out.println("All Assets installed successfully!"));
            },EXECUTOR
        );
    }


    public void installNRCPack(String ID) throws IOException, ExecutionException, InterruptedException, TimeoutException {
        log.info("Selecting {}", ID);
        this.networkHandler = new NetworkHandler();
        selectedNoriskPack = getPackFromID(ID);

        CompletableFuture<Void> assetFutures = CompletableFuture.allOf(
                selectedNoriskPack.assetPackIDs.stream()
                        .map(this::buildAssetFutures)
                        .toArray(CompletableFuture[]::new)
        );
        CompletableFuture<?> modFutures = buildModInstallFutures();
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(assetFutures, modFutures);

        //TODO Install the pack/update it
        allFutures.get(2, TimeUnit.MINUTES);


    }
}
