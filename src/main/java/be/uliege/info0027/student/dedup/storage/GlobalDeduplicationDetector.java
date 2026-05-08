package be.uliege.info0027.student.dedup.storage;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import be.uliege.info0027.deduplication.StorageChecker;
import be.uliege.info0027.deduplication.VirtualFileInfo;
import be.uliege.info0027.deduplication.VirtualFileSystem;
import be.uliege.info0027.student.dedup.engine.DeduplicatorFactory;
import be.uliege.info0027.student.dedup.engine.UnitaryDeduplicationStrategy;

public class GlobalDeduplicationDetector implements StorageChecker {
    private final UnitaryDeduplicationStrategy DEDUPLICATOR;

    public GlobalDeduplicationDetector(VirtualFileSystem vfs) {
        List<VirtualFileInfo> allFiles = new ArrayList<>();
        for (VirtualFileInfo file : vfs.listContent()) {
            if (file.isDirectory()) {
                allFiles.addAll(getAllFilesRecursively(vfs, file.userId(), file.virtualPath()));
            } else {
                allFiles.add(file);
            }
        }
        DEDUPLICATOR = DeduplicatorFactory.createUnitaryDeduplicator(allFiles);
    }

    @Override
    public VirtualFileInfo findDuplicate(Path path) {
        return DEDUPLICATOR.getDuplicate(path).orElse(null);
    }

    private List<VirtualFileInfo> getAllFilesRecursively(VirtualFileSystem vfs, String userId, String path) {
        List<VirtualFileInfo> result = new ArrayList<>();
        for (VirtualFileInfo file : vfs.listContent(userId, path)) {
            if (file.isDirectory()) {
                result.addAll(getAllFilesRecursively(vfs, file.userId(), file.virtualPath()));
            } else {
                result.add(file);
            }
        }
        return result;
    }

}

