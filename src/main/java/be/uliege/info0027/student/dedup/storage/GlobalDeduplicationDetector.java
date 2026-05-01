package be.uliege.info0027.student.dedup.storage;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import be.uliege.info0027.deduplication.VirtualFileSystem;
import be.uliege.info0027.student.dedup.engine.DeduplicatorFactory;
import be.uliege.info0027.student.dedup.engine.UnitaryDeduplicationStrategy;
import be.uliege.info0027.deduplication.VirtualFileInfo;
import be.uliege.info0027.deduplication.StorageChecker;

public class GlobalDeduplicationDetector implements StorageChecker {
    private final VirtualFileSystem vfs;
    private final List<VirtualFileInfo> allFiles;
    private final UnitaryDeduplicationStrategy deduplicator;

    public GlobalDeduplicationDetector(VirtualFileSystem vfs) {
        this.vfs = vfs;
        allFiles = new ArrayList<>(); // namra's job
        deduplicator = DeduplicatorFactory.createUnitaryDeduplicator(allFiles);
    }

    @Override
    public VirtualFileInfo findDuplicate(Path path) {
        return deduplicator.getDuplicate(path).orElse(null);
    }
}

