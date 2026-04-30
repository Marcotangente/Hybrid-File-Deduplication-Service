package be.uliege.info0027.student.dedup.engine;

import java.util.List;
import be.uliege.info0027.deduplication.VirtualFileInfo;

public interface BatchDeduplicationStrategy {
    List<List<VirtualFileInfo>> dump();
}
