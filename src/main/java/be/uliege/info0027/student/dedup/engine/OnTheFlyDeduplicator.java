package be.uliege.info0027.student.dedup.engine;

import be.uliege.info0027.deduplication.VirtualFileInfo;

public interface OnTheFlyDeduplicator extends DeduplicationStrategy {
    VirtualFileInfo getDuplicate(VirtualFileInfo file);
}
