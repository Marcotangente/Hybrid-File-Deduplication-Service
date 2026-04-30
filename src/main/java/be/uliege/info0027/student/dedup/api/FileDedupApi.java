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
    private final VirtualFileSystem vfs;

    public FileDedupApi(VirtualFileSystem vfs) {
        this.vfs = vfs;
    }

    @Override
    public String accept(String json) {
        try {
            Request request = JSONUtils.decode(json);
            List<VirtualFileInfo> files; // namra's job
            files = new ArrayList<>(); // so it compiles, but remove this after
            BatchDeduplicationStrategy deduplicator = DeduplicatorFactory.createBatchDeduplicator(request.scanType(), files);
            return JSONUtils.encode(deduplicator.dump());
        }

        catch (Exception e) {
            return JSONUtils.encode(e.getMessage());
        }
    }

    @Override
    public Stream<String> acceptStream(String json) {
        try {
            Request request = JSONUtils.decode(json);
            List<VirtualFileInfo> files; // namra's job
            files = new ArrayList<>(); // so it compiles, but remove this after
            BatchDeduplicationStrategy deduplicator = DeduplicatorFactory.createBatchDeduplicator(request.scanType(), files);
            return deduplicator.dump().stream()
                    .map(group -> JSONUtils.encodeGroup(group));
        }

        catch (Exception e) {
            return Stream.of(JSONUtils.encode(e.getMessage()));
        }
    }
}

