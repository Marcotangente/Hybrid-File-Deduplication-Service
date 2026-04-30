package be.uliege.info0027.student.testdedup;

import be.uliege.info0027.deduplication.FileDeduplicationBootstrap;
import be.uliege.info0027.deduplication.VirtualFileInfo;

import be.uliege.info0027.student.dedup.engine.*;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class TestDedup {
    private static List<VirtualFileInfo> files = new ArrayList<>();
    private static List<VirtualFileInfo> images = new ArrayList<>();
    static {
        files.add(new VirtualFileInfo("statement1", false, 0, "", "docs/statement.pdf"));
        files.add(new VirtualFileInfo("statement2", false, 0, "", "docs/../docs/statement.pdf"));
        files.add(new VirtualFileInfo("build1", false, 0, "", "build.gradle"));
        files.add(new VirtualFileInfo("build2", false, 0, "", "../Projet-2/build.gradle"));
        files.add(new VirtualFileInfo("settings", false, 0, "", "settings.gradle"));

        images.add(new VirtualFileInfo("settings", false, 0, "", "data/factory_meme_small.jpg"));
        images.add(new VirtualFileInfo("settings", false, 0, "", "data/factory_meme_upscaled.jpg"));
        images.add(new VirtualFileInfo("settings", false, 0, "", "data/java.png"));
        images.add(new VirtualFileInfo("settings", false, 0, "", "data/java_upscaled.png"));
    }

    @Test
    void testInit() {
        ServiceLoader<FileDeduplicationBootstrap> loader = ServiceLoader.load(FileDeduplicationBootstrap.class);
        assertTrue(loader.findFirst().isPresent());
    }

    void printDumpResult(List<List<VirtualFileInfo>> dumpResult) {
        for (List<VirtualFileInfo> group : dumpResult) {
            for (VirtualFileInfo file : group)
                System.out.println(file.physicalPath());
            System.out.println("");
        }
    }

    @Test
    void testC() {
        try (NativeCDeduplicator dedup = new NativeCDeduplicator(files)) {
            printDumpResult(dedup.dump());
        }
    }

    @Test
    void testJava() {
        ExactJavaDeduplicator dedup = new ExactJavaDeduplicator(files);
        printDumpResult(dedup.dump());

        assertTrue(dedup.getDuplicate(Path.of("settings.gradle")).isEmpty());
        assertFalse(dedup.getDuplicate(Path.of("build.gradle")).isEmpty());
        assertFalse(dedup.getDuplicate(Path.of("docs/statement.pdf")).isEmpty());
    }

    @Test
    void testSimilarity() {
        SimilarityBasedDeduplicator dedup = new SimilarityBasedDeduplicator(images);
        printDumpResult(dedup.dump());
    }
}
