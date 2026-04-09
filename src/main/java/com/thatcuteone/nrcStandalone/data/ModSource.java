package com.thatcuteone.nrcStandalone.data;



import com.google.gson.JsonObject;

import java.net.URI;

public interface ModSource {
    URI parseURI(String versionID);
    String parseFilename(String versionID);
}
