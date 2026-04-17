package com.thatcuteone.nrcStandalone.data.assets;

import com.thatcuteone.nrcStandalone.Constants;
import com.thatcuteone.nrcStandalone.installer.FileUtil;
import com.thatcuteone.nrcStandalone.installer.NetworkHandler;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URI;

@Slf4j
public class AssetFile {
    private final Path path;
    private final String md5Hash;
    private final String assetpackID;
    private final int size;

    public AssetFile(
            String path,
            int size,
            String hash,
            String assetPack
    ){
        this.path = Path.of(path);
        this.md5Hash = hash;
        this.size = size;
        this.assetpackID = assetPack;
    }

    private URI buildDownloadURI() {
        String subPath = String.format("assets/%s/assets/%s",assetpackID,path);
        return Constants.getNoriskCDNURI().resolve(subPath.replace(" ","%20"));
    }
    private Path getFullPath() {return Constants.getAssetDir().resolve(path);}


    public boolean isVerified() {
        Path fullPath = getFullPath();
        if (Files.isRegularFile(fullPath)) {
            String localHash = FileUtil.calcMD5Hash(fullPath);
            return localHash.equals(md5Hash);

        } else return false;
    }

    public void verifyOrDownload(NetworkHandler networkHandler){
            if (!isVerified()) {
                URI url = buildDownloadURI();
                Path fullPath = getFullPath();
                if (!Files.exists(fullPath.getParent())) {
                    try {
                        Files.createDirectories(fullPath.getParent());
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to create directory: " + path.getParent(), e);
                    }
                }
                log.info("Downloading {}",fullPath.getFileName());
                networkHandler.downloadFile(url, getFullPath(), md5Hash, false);
            }

        }
}


