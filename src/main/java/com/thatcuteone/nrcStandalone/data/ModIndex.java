package com.thatcuteone.nrcStandalone.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.thatcuteone.nrcStandalone.Constants;
import com.thatcuteone.nrcStandalone.installer.NRCInstaller;
import com.thatcuteone.nrcStandalone.installer.FileUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class  ModIndex {
    @Getter
    private Map<String,IndexEntry> indexMap;
    private Map<String,IndexEntry> newIndexMap = new HashMap<>();
    private Map<String,IndexEntry> removedFilesMap;
    private Map<String,Path> diskFiles;
    private static ModIndex instance;


    private ModIndex() {
        Map<String,IndexEntry> index = loadIndexFile();
        Map<String,Path> files = getDiskFiles();
        Map<String,IndexEntry> removedFilesMap = new HashMap<>();
        for (Map.Entry<String, IndexEntry> entry : index.entrySet()) {
            String hash = entry.getKey();
            IndexEntry entryValue = entry.getValue();
            Path file = files.get(hash);
            if (file != null) {
                IndexEntry newEntry = new IndexEntry(
                        entryValue.ID,
                        entryValue.VERSION,
                        file
                    );
                index.replace(hash,newEntry);
            } else {
                removedFilesMap.put(hash,entryValue);
            }
        }
        this.removedFilesMap = removedFilesMap;
        this.indexMap = index;
        this.diskFiles = files;
    }


    private static Map<String,Path> getDiskFiles() {
        Map<String , Path> fileHashMap = new HashMap<>();
        Path dir = Constants.getNoriskModsFolder();
        List<Path> modFiles = NRCInstaller.getInstance().getLocalModFiles(dir);
        for (Path modfile: modFiles) {
            String hash = FileUtil.calcSHA1Hash(modfile);
            fileHashMap.put(hash,modfile);
        }
        return fileHashMap;
    }

    private static Map<String,IndexEntry> loadIndexFile() {
        Map<String,IndexEntry> resultMap = new HashMap<>();
        Path indexFile = Constants.getIndexFileLocation();
        if (Files.exists(indexFile) && Files.isRegularFile(indexFile)) {
            try (FileReader reader = new FileReader(indexFile.toFile())) {
                Gson gson = new Gson();
                JsonObject jsonObject = gson.fromJson(reader, JsonObject.class);
                for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
                    JsonObject value = entry.getValue().getAsJsonObject();
                    resultMap.put(
                            entry.getKey(),
                            new IndexEntry(
                                     value.get("ID").getAsString(),
                                    value.get("VERSION").getAsString(),
                                    null
                            )
                    );
                }
                return resultMap;
            } catch (Exception e) {
                log.error("An Error Occurred while loading index file", e);
                return new HashMap<>();
            }
        }
        return resultMap;
    }

    public void addToNewIndex(IndexEntry newEntry) {
        String hash = FileUtil.calcSHA1Hash(newEntry.FILE);
        newIndexMap.put(hash,newEntry);
    }

    public void removeOrphanedMods() {

    }

    public void saveToFile() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(Constants.getIndexFileLocation().toFile())) {
            gson.toJson(newIndexMap, writer);
            log.info("JSON written to file successfully");
        } catch (IOException e) {
            log.error("Index saving failed",e);
        }

    }


    public static synchronized ModIndex getInstance() {
        if (instance == null) {
            instance = new ModIndex();
        }
       return instance;
    }

}
