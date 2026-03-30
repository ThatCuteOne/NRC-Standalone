package com.thatcuteone.nrcStandalone.data;

import java.nio.file.Path;



public class IndexEntry {
    public String ID;
    public String VERSION;
    public Path FILE;

    public IndexEntry(String id,String version, Path file) {
        this.ID = id;
        this.VERSION = version;
        this.FILE = file;

    }
}
