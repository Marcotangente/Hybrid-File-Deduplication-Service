package be.uliege.info0027.student.dedup.engine;

import java.util.List;

import be.uliege.info0027.deduplication.VirtualFileInfo;

public interface DeduplicationStrategy {
    void initialize(List<VirtualFileInfo> files);

    List<List<VirtualFileInfo>> dump();

    VirtualFileInfo getDuplicate(VirtualFileInfo file);
}
