package be.uliege.info0027.student.dedup.bootstrap;

import be.uliege.info0027.deduplication.FileDeduplicationBootstrap;
import be.uliege.info0027.deduplication.FrontendGate;
import be.uliege.info0027.deduplication.VirtualFileSystem;
import be.uliege.info0027.student.dedup.api.FileDedupApi;
import be.uliege.info0027.student.dedup.storage.GlobalDeduplicationDetector;
import be.uliege.info0027.deduplication.StorageChecker;

public class OurFileDeduplicationBootstrap implements FileDeduplicationBootstrap {

    private FrontendGate frontendGate = null;
    private StorageChecker storageChecker = null;

    @Override
    public FrontendGate getFrontendGate() {
        return frontendGate;
    }

    @Override
    public StorageChecker getStorageChecker() {
        return storageChecker;
    }

    @Override
    public void initialize(VirtualFileSystem vfs) {
        frontendGate = new FileDedupApi(vfs);
        storageChecker = new GlobalDeduplicationDetector(vfs);
    }

}
