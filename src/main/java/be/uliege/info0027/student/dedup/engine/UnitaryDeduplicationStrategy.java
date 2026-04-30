package be.uliege.info0027.student.dedup.engine;

import java.nio.file.Path;
import java.util.Optional;

import be.uliege.info0027.deduplication.VirtualFileInfo;

public interface UnitaryDeduplicationStrategy {
    Optional<VirtualFileInfo> getDuplicate(Path path);
}
