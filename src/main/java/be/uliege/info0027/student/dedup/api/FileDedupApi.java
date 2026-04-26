package be.uliege.info0027.student.dedup.api;

import java.util.stream.Stream;
import be.uliege.info0027.deduplication.VirtualFileSystem;
import be.uliege.info0027.deduplication.VirtualFileInfo;
import be.uliege.info0027.deduplication.FrontendGate;
import be.uliege.info0027.deduplication.StorageChecker;

public class FileDedupApi implements FrontendGate {
    public String accept(String var1) {
        return "";
    }

    public Stream<String> acceptStream(String var1) {
        return new Stream<String>();
    }

}

