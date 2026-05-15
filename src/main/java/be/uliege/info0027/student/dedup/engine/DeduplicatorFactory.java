package be.uliege.info0027.student.dedup.engine;

import java.util.List;

import be.uliege.info0027.deduplication.VirtualFileInfo;
import be.uliege.info0027.student.dedup.common.ScanType;

public class DeduplicatorFactory {
    public static BatchDeduplicationStrategy createBatchDeduplicator(ScanType scanType, List<VirtualFileInfo> files) {
        if (scanType == ScanType.SIMILAR)
            return new SimilarityBasedDeduplicator(files);

        String os = System.getProperty("os.name").toLowerCase();
        String arch = System.getProperty("os.arch").toLowerCase();
        boolean isUnix = os.contains("nix") || os.contains("nux");
        boolean isAmd64 = arch.equals("amd64");
        if (isUnix && isAmd64)
            return new NativeCDeduplicator(files);
        return new ExactJavaDeduplicator(files);
    }

    public static UnitaryDeduplicationStrategy createUnitaryDeduplicator(ScanType scanType, List<VirtualFileInfo> files) {
        return switch (scanType) {
            case EXACT -> new ExactJavaDeduplicator(files);
            case SIMILAR -> new SimilarityBasedDeduplicator(files);
        };
    }
}
