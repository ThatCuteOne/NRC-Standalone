package com.thatcuteone.nrcStandalone.installer;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Collection;

public class FileUtil {

    private static String calcGenericHash(Path file,String algorithm) {
        try {
            MessageDigest md = MessageDigest.getInstance(algorithm);
            byte[] buffer = new byte[8192];
            int bytesRead;
            try (InputStream is = Files.newInputStream(file)) {
                while ((bytesRead = is.read(buffer)) != -1) {
                    md.update(buffer, 0, bytesRead);
                }
            }
            byte[] hashBytes = md.digest();
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();


        } catch (Exception e) {
            throw new RuntimeException("Failed to calculate SHA256 for: " + file, e);
        }
    }

    public static String calcMD5Hash(Path file) {
        return calcGenericHash(file,"md5");
    }
    public static String calcSHA1Hash(Path file) {
        return calcGenericHash(file,"SHA1");
    }
    public static String calcSHA256Hash(Path file) {
        return calcGenericHash(file,"SHA256");
    }




}
