package be.uliege.info0027.student.testdedup;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import be.uliege.info0027.deduplication.FileDeduplicationBootstrap;
import be.uliege.info0027.deduplication.VirtualFileInfo;
import be.uliege.info0027.deduplication.VirtualFileSystem;
import be.uliege.info0027.student.dedup.api.FileDedupApi;
import be.uliege.info0027.student.dedup.common.FileSystemUtils;
import be.uliege.info0027.student.dedup.engine.ExactJavaDeduplicator;
import be.uliege.info0027.student.dedup.engine.NativeCDeduplicator;
import be.uliege.info0027.student.dedup.engine.SimilarityBasedDeduplicator;
import be.uliege.info0027.student.dedup.storage.GlobalDeduplicationDetector;

public class TestDedup {

    // exact duplicates: same file, two different paths using the .. trick
    private static final List<VirtualFileInfo> exactFiles = new ArrayList<>();
    // similar image pairs from data/
    private static final List<VirtualFileInfo> images = new ArrayList<>();

    static {
        exactFiles.add(new VirtualFileInfo("meme1",  false, 0, "alice", "data/factory_meme_small.jpg"));
        exactFiles.add(new VirtualFileInfo("meme2",  false, 0, "alice", "data/../data/factory_meme_small.jpg"));
        exactFiles.add(new VirtualFileInfo("java1",  false, 0, "alice", "data/java.png"));
        exactFiles.add(new VirtualFileInfo("java2",  false, 0, "alice", "data/../data/java.png"));
        exactFiles.add(new VirtualFileInfo("unique", false, 0, "alice", "data/factory_meme_upscaled.jpg"));

        images.add(new VirtualFileInfo("meme_small",    false, 0, "alice", "data/factory_meme_small.jpg"));
        images.add(new VirtualFileInfo("meme_upscaled", false, 0, "alice", "data/factory_meme_upscaled.jpg"));
        images.add(new VirtualFileInfo("java_small",    false, 0, "alice", "data/java.png"));
        images.add(new VirtualFileInfo("java_upscaled", false, 0, "alice", "data/java_upscaled.png"));
    }

    // fake VFS: alice has exact duplicate files
    private static final VirtualFileSystem fakeVFS = new VirtualFileSystem() {
        @Override
        public List<VirtualFileInfo> listContent(String userId, String path) {
            if (userId.equals("alice") && path.equals("data"))
                return exactFiles;
            return List.of();
        }

        @Override
        public List<VirtualFileInfo> listContent() {
            return exactFiles;
        }
    };

    // Checks that the ServiceLoader correctly discovers our bootstrap class
    @Test
    void testInit() {
        ServiceLoader<FileDeduplicationBootstrap> loader = ServiceLoader.load(FileDeduplicationBootstrap.class);
        assertTrue(loader.findFirst().isPresent());
    }

    // Checks that the Java exact deduplicator finds the right groups
    @Test
    void testJava() {
        ExactJavaDeduplicator dedup = new ExactJavaDeduplicator(exactFiles);
        List<List<VirtualFileInfo>> groups = dedup.dump();

        assertEquals(2, groups.size());
        assertFalse(dedup.getDuplicate(Path.of("data/factory_meme_small.jpg")).isEmpty());
        assertFalse(dedup.getDuplicate(Path.of("data/java.png")).isEmpty());
        assertTrue(dedup.getDuplicate(Path.of("data/factory_meme_upscaled.jpg")).isEmpty());
    }

    // Checks that the native C deduplicator finds the same groups as Java
    @Test
    void testC() {
        List<List<VirtualFileInfo>> groups = new NativeCDeduplicator(exactFiles).dump();
        assertEquals(2, groups.size());
    }

    // Checks that the similarity engine correctly groups similar images
    @Test
    void testSimilarity() {
        SimilarityBasedDeduplicator dedup = new SimilarityBasedDeduplicator(images);
        List<List<VirtualFileInfo>> groups = dedup.dump();

        assertEquals(2, groups.size());
        assertTrue(groups.stream().allMatch(g -> g.size() == 2));
    }

    // Checks that FileDedupApi returns a success response with the right groups
    @Test
    void testFileDedupApi() {
        FileDedupApi api = new FileDedupApi(fakeVFS);
        String request = """
            {
                "action": "scan_duplicates",
                "scan_type": "exact",
                "path": "data",
                "user": "alice"
            }
            """;
        String response = api.accept(request);
        assertTrue(response.contains("success"));
        assertFalse(response.contains("error"));
    }

    // Checks that GlobalDeduplicationDetector finds exact duplicates across all users
    @Test
    void testGlobalDeduplicationDetector() {
        GlobalDeduplicationDetector detector = new GlobalDeduplicationDetector(fakeVFS);
        assertFalse(detector.findDuplicate(Path.of("data/factory_meme_small.jpg")) == null);
        assertFalse(detector.findDuplicate(Path.of("data/java.png")) == null);
        assertTrue(detector.findDuplicate(Path.of("data/factory_meme_upscaled.jpg")) == null);
    }

    // Checks that FileSystemUtils recursively traverses directories and returns only files
    @Test
    void testGetAllFilesRecursively() {
        // simulated structure: root/ contains docs/ (dir) and hello.txt (file)
        // docs/ contains statement.pdf (file)
        VirtualFileSystem nestedVFS = new VirtualFileSystem() {
            @Override
            public List<VirtualFileInfo> listContent(String userId, String path) {
                if (path.equals("root"))
                    return List.of(
                        new VirtualFileInfo("docs",  true,  0, "alice", "docs"),
                        new VirtualFileInfo("hello", false, 0, "alice", "hello.txt")
                    );
                if (path.equals("docs"))
                    return List.of(
                        new VirtualFileInfo("statement", false, 0, "alice", "docs/statement.pdf")
                    );
                return List.of();
            }

            @Override
            public List<VirtualFileInfo> listContent() {
                return listContent("alice", "root");
            }
        };

        List<VirtualFileInfo> result1 = FileSystemUtils.getAllFilesRecursively(nestedVFS, "alice", "root");
        assertEquals(2, result1.size());
        assertFalse(result1.stream().anyMatch(VirtualFileInfo::isDirectory));

        List<VirtualFileInfo> result2 = FileSystemUtils.getAllFilesRecursively(nestedVFS);
        assertEquals(2, result2.size());
        assertFalse(result2.stream().anyMatch(VirtualFileInfo::isDirectory));
    }
}