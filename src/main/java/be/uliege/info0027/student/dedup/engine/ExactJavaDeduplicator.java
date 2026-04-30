package be.uliege.info0027.student.dedup.engine;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import be.uliege.info0027.deduplication.VirtualFileInfo;

public class ExactJavaDeduplicator implements BatchDeduplicator, OnTheFlyDeduplicator {
    private final Map<String, List<VirtualFileInfo>> hashGroups = new HashMap<>();

    public ExactJavaDeduplicator(List<VirtualFileInfo> files) {
        for (VirtualFileInfo file : files)
            addFile(file);
    }

    private void addFile(VirtualFileInfo file) {
        try {
            String hash = computeHash(Paths.get(file.physicalPath()));
            List<VirtualFileInfo> group = hashGroups.computeIfAbsent(hash, key -> new ArrayList<>());
            group.add(file);
        } catch (IOException | NoSuchAlgorithmException e) {
            System.err.println("Error for the file : " + file.physicalPath());
        }
    }

    @Override
    public Optional<VirtualFileInfo> getDuplicate(Path path) {
        try {
            String hash = computeHash(path);
            List<VirtualFileInfo> group = hashGroups.get(hash);

            if (group != null) {
                return group.stream()
                        .filter(f -> !f.physicalPath().equals(path.toString())) // dont care about the exact same file
                        .findFirst(); // arbitraryChoice
            }
        } catch (Exception e) {
            return Optional.empty();
        }
        return Optional.empty();
    }

    @Override
    public List<List<VirtualFileInfo>> dump() {
        return hashGroups.values().stream()
                .filter(group -> group.size() > 1)
                .collect(Collectors.toList());
    }

    private String computeHash(Path path) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream is = Files.newInputStream(path)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) > 0) {
                digest.update(buffer, 0, read);
            }
        }
        return Base64.getEncoder().encodeToString(digest.digest());
    }

}
