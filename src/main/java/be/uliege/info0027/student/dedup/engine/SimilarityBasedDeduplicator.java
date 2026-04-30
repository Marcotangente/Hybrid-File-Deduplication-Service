package be.uliege.info0027.student.dedup.engine;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import nu.pattern.OpenCV;

import be.uliege.info0027.deduplication.VirtualFileInfo;

public class SimilarityBasedDeduplicator implements BatchDeduplicator, OnTheFlyDeduplicator {

    static {
        OpenCV.loadShared(); 
    }

    private final List<ImageSignature> signatures = new ArrayList<>();

    private record ImageSignature(VirtualFileInfo file, Mat fingerprint) {}

    public SimilarityBasedDeduplicator(List<VirtualFileInfo> files) {
        for (VirtualFileInfo file : files) {
            Optional<Mat> fingerprint = preprocessImage(file.physicalPath());
            fingerprint.ifPresent(mat -> signatures.add(new ImageSignature(file, mat)));
        }
    }

    @Override
    public Optional<VirtualFileInfo> getDuplicate(Path path) {
        Optional<Mat> targetSig = preprocessImage(path.toString());
        if (targetSig.isEmpty())
            return Optional.empty();

        for (ImageSignature sig : signatures) {

            if (sig.file().physicalPath().equals(path.toString()))
                continue;

            if (areImagesSimilar(targetSig.get(), sig.fingerprint())) {
                return Optional.of(sig.file());
            }
        }
        return Optional.empty();
    }

    @Override
    public List<List<VirtualFileInfo>> dump() {
        List<List<VirtualFileInfo>> clusters = new ArrayList<>();
        Set<String> processedPaths = new HashSet<>();

        for (int i = 0; i < signatures.size(); i++) {
            ImageSignature current = signatures.get(i);
            if (processedPaths.contains(current.file().physicalPath()))
                continue;

            List<VirtualFileInfo> group = new ArrayList<>();
            group.add(current.file());
            processedPaths.add(current.file().physicalPath());

            for (int j = i + 1; j < signatures.size(); j++) {
                ImageSignature other = signatures.get(j);
                if (areImagesSimilar(current.fingerprint(), other.fingerprint())) {
                    group.add(other.file());
                    processedPaths.add(other.file().physicalPath());
                }
            }

            if (group.size() > 1) {
                clusters.add(group);
            }
        }
        return clusters;
    }

    private Optional<Mat> preprocessImage(String filePath) {
        Mat src = Imgcodecs.imread(filePath);
        if (src.empty())
            return Optional.empty();

        Mat gray = new Mat();
        Imgproc.cvtColor(src, gray, Imgproc.COLOR_BGR2GRAY);
        src.release();

        Mat resized = new Mat();
        Imgproc.resize(gray, resized, new Size(256, 256));
        gray.release();

        return Optional.of(resized);
    }

    private boolean areImagesSimilar(Mat mat1, Mat mat2) {
        Mat res = new Mat();

        Imgproc.matchTemplate(mat1, mat2, res, Imgproc.TM_CCOEFF_NORMED);
        double score = res.get(0, 0)[0];
        res.release();

        return score >= 0.90;
    }
}
