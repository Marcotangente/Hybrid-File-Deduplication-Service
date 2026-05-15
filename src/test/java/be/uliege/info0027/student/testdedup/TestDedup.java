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
import be.uliege.info0027.student.dedup.common.FileSystemUtils;
import be.uliege.info0027.student.dedup.engine.ExactJavaDeduplicator;
import be.uliege.info0027.student.dedup.engine.NativeCDeduplicator;
import be.uliege.info0027.student.dedup.engine.SimilarityBasedDeduplicator;

public class TestDedup {

    // 5 files: 2 duplicate pairs + 1 unique
    private static final List<VirtualFileInfo> files = new ArrayList<>();
    // 4 images: 2 similar pairs
    private static final List<VirtualFileInfo> images = new ArrayList<>();

    static {
        files.add(new VirtualFileInfo("statement1", false, 0, "", "docs/statement.pdf"));
        files.add(new VirtualFileInfo("statement2", false, 0, "", "docs/../docs/statement.pdf"));
        files.add(new VirtualFileInfo("build1",     false, 0, "", "build.gradle"));
        files.add(new VirtualFileInfo("build2",     false, 0, "", "../Projet-2/build.gradle"));
        files.add(new VirtualFileInfo("settings",   false, 0, "", "settings.gradle"));

        images.add(new VirtualFileInfo("meme_small",    false, 0, "", "data/factory_meme_small.jpg"));
        images.add(new VirtualFileInfo("meme_upscaled", false, 0, "", "data/factory_meme_upscaled.jpg"));
        images.add(new VirtualFileInfo("java_small",    false, 0, "", "data/java.png"));
        images.add(new VirtualFileInfo("java_upscaled", false, 0, "", "data/java_upscaled.png"));
    }

    // Checks that the ServiceLoader correctly discovers our bootstrap class
    @Test
    void testInit() {
        ServiceLoader<FileDeduplicationBootstrap> loader = ServiceLoader.load(FileDeduplicationBootstrap.class);
        assertTrue(loader.findFirst().isPresent());
    }

    // Checks that the Java exact deduplicator finds exactly 2 duplicate groups,
    // and that getDuplicate works correctly for both duplicate and non-duplicate files
    @Test
    void testJava() {
        ExactJavaDeduplicator dedup = new ExactJavaDeduplicator(files);
        List<List<VirtualFileInfo>> groups = dedup.dump();

        assertEquals(2, groups.size()); // 2 duplicate groups: statements + build files
        assertTrue(dedup.getDuplicate(Path.of("settings.gradle")).isEmpty());   // unique file
        assertFalse(dedup.getDuplicate(Path.of("build.gradle")).isEmpty());     // has a duplicate
        assertFalse(dedup.getDuplicate(Path.of("docs/statement.pdf")).isEmpty()); // has a duplicate
    }

    // Checks that the native C deduplicator finds the same 2 duplicate groups as Java
    @Test
    void testC() {
        List<List<VirtualFileInfo>> groups = new NativeCDeduplicator(files).dump();
        assertEquals(2, groups.size());
    }

    // Checks that the similarity engine groups similar images correctly (2 pairs)
    @Test
    void testSimilarity() {
        SimilarityBasedDeduplicator dedup = new SimilarityBasedDeduplicator(images);
        List<List<VirtualFileInfo>> groups = dedup.dump();

        assertEquals(2, groups.size()); // meme pair + java pair
        assertTrue(groups.stream().allMatch(g -> g.size() == 2)); // each group has exactly 2 images
    }

    // Checks that FileSystemUtils recursively traverses directories and returns only files
    @Test
    void testGetAllFilesRecursively() {
        // fake VFS simulating this structure:
        // root
        // ├── docs/              (directory)
        // │   └── statement.pdf  (file)
        // └── hello.txt          (file)
        VirtualFileSystem fakeVFS = new VirtualFileSystem() {
            @Override
            public List<VirtualFileInfo> listContent(String userId, String path) {
                if (path.equals("root")) {
                    return List.of(
                        new VirtualFileInfo("docs",  true,  0, "alice", "docs"),
                        new VirtualFileInfo("hello", false, 0, "alice", "hello.txt")
                    );
                } else if (path.equals("docs")) {
                    return List.of(
                        new VirtualFileInfo("statement", false, 0, "alice", "docs/statement.pdf")
                    );
                }
                return List.of();
            }

            @Override
            public List<VirtualFileInfo> listContent() {
                return listContent("alice", "root");
            }
        };

        List<VirtualFileInfo> result1 = FileSystemUtils.getAllFilesRecursively(fakeVFS, "alice", "root");
        assertEquals(2, result1.size());
        assertFalse(result1.stream().anyMatch(VirtualFileInfo::isDirectory));

        List<VirtualFileInfo> result2 = FileSystemUtils.getAllFilesRecursively(fakeVFS);
        assertEquals(2, result2.size());
        assertFalse(result2.stream().anyMatch(VirtualFileInfo::isDirectory));
    }
}