package be.uliege.info0027.student.dedup.storage;

import java.nio.file.Path;
import java.util.List;
import be.uliege.info0027.deduplication.StorageChecker;
import be.uliege.info0027.deduplication.VirtualFileInfo;
import be.uliege.info0027.deduplication.VirtualFileSystem;
import be.uliege.info0027.student.dedup.common.FileSystemUtils;
import be.uliege.info0027.student.dedup.common.ScanType;
import be.uliege.info0027.student.dedup.engine.DeduplicatorFactory;
import be.uliege.info0027.student.dedup.engine.UnitaryDeduplicationStrategy;

public class GlobalDeduplicationDetector implements StorageChecker {

    private final UnitaryDeduplicationStrategy DEDUPLICATOR;

    public GlobalDeduplicationDetector(VirtualFileSystem vfs) {
        List<VirtualFileInfo> allFiles = FileSystemUtils.getAllFilesRecursively(vfs);
        DEDUPLICATOR = DeduplicatorFactory.createUnitaryDeduplicator(ScanType.EXACT, allFiles);
    }

    @Override
    public VirtualFileInfo findDuplicate(Path path) {
        return DEDUPLICATOR.getDuplicate(path).orElse(null);
    }
}
