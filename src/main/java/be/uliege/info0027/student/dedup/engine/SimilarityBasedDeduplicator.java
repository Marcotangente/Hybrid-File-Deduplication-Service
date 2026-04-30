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

public class SimilarityBasedDeduplicator extends AbstractHybridDeduplicatorTemplate<Mat> {
    static {
        OpenCV.loadLocally(); 
    }

    public SimilarityBasedDeduplicator(List<VirtualFileInfo> files) {
        super(files);
    }

    @Override
    protected Optional<Mat> computeSignature(Path path) {
        Mat src = Imgcodecs.imread(path.toString());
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

    @Override
    protected boolean isMatch(Mat mat1, Mat mat2) {
        Mat res = new Mat();

        Imgproc.matchTemplate(mat1, mat2, res, Imgproc.TM_CCOEFF_NORMED);
        double score = res.get(0, 0)[0];
        res.release();

        return score >= 0.90;
    }
}
