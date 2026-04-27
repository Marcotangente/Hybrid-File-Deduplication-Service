package be.uliege.info0027.student.dedup.engine;

import java.util.List;
import be.uliege.info0027.deduplication.VirtualFileInfo;

public class SimilarityBasedDeduplicator implements BatchDeduplicator, OnTheFlyDeduplicator {

    public SimilarityBasedDeduplicator(List<VirtualFileInfo> files) {
    }

    @Override
    public VirtualFileInfo getDuplicate(VirtualFileInfo file) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getDuplicate'");
    }

    @Override
    public List<List<VirtualFileInfo>> dump() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'dump'");
    }

}
