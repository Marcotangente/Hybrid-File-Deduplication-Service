package be.uliege.info0027.student.dedup.api;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import be.uliege.info0027.deduplication.FrontendGate;
import be.uliege.info0027.deduplication.VirtualFileInfo;
import be.uliege.info0027.deduplication.VirtualFileSystem;
import be.uliege.info0027.student.dedup.common.Request;
import be.uliege.info0027.student.dedup.engine.BatchDeduplicationStrategy;
import be.uliege.info0027.student.dedup.engine.DeduplicatorFactory;

public class FileDedupApi implements FrontendGate {
    private final VirtualFileSystem VFS;

    public FileDedupApi(VirtualFileSystem vfs) {
        this.VFS = vfs;
    }

    @Override
    public String accept(String json) {
        try {
            return JSONUtils.encode(getDeduplicator(json).dump());
        }
        catch (Exception e) {
            return JSONUtils.encode(e.getMessage());
        }
    }

    @Override
    public Stream<String> acceptStream(String json) {
        try {
            return getDeduplicator(json).dump().stream()
                    .map(group -> JSONUtils.encodeGroup(group));
        }
        catch (Exception e) {
            return Stream.of(JSONUtils.encode(e.getMessage()));
        }
    }

     private BatchDeduplicationStrategy getDeduplicator(String json) {
        Request request = JSONUtils.decode(json);
        return switch (request.actionType()) {
            case SCAN_DUPLICATES -> {
                List<VirtualFileInfo> files = getAllFilesRecursively(VFS, request.userId(), request.path());
                yield DeduplicatorFactory.createBatchDeduplicator(request.scanType(), files);
            }
        };
    }

    private List<VirtualFileInfo> getAllFilesRecursively(VirtualFileSystem vfs, String userId, String path) {
        List<VirtualFileInfo> result = new ArrayList<>();
        List<VirtualFileInfo> contents = vfs.listContent(userId, path);

        for (VirtualFileInfo file : contents) {
            if (file.isDirectory()) {
                result.addAll(getAllFilesRecursively(vfs, file.userId(), file.virtualPath()));
            } else {
                result.add(file);
            }
        }
        return result;
    }
}



