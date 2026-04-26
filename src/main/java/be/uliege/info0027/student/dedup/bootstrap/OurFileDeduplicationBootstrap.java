package be.uliege.info0027.student.dedup.bootstrap;

import be.uliege.info0027.deduplication.FileDeduplicationBootstrap;
import be.uliege.info0027.deduplication.FrontendGate;
import be.uliege.info0027.deduplication.VirtualFileSystem;
import be.uliege.info0027.deduplication.StorageChecker;

public class OurFileDeduplicationBootstrap implements FileDeduplicationBootstrap{

    public void initialize(VirtualFileSystem var1) {

    }

    public FrontendGate getFrontendGate() {
        return (FrontendGate) new Object();
    }


    public StorageChecker getStorageChecker() {
        return (StorageChecker) new Object();
    }
}
