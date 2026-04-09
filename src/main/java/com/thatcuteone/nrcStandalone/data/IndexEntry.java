package com.thatcuteone.nrcStandalone.data;

import com.google.gson.annotations.Expose;

import java.nio.file.Path;



public class IndexEntry {
    @Expose
    public String ID;
    @Expose
    public String VERSION;
    public transient Path FILE;

    public IndexEntry(String id,String version, Path file) {
        this.ID = id;
        this.VERSION = version;
        this.FILE = file;

    }
}
