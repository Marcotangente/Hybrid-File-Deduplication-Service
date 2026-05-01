package be.uliege.info0027.student.dedup.engine;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

import be.uliege.info0027.deduplication.VirtualFileInfo;

/**
 * Implements the AbstractHybridDeduplicatorTemplate using SHA-256.
 */
public class ExactJavaDeduplicator extends AbstractHybridDeduplicatorTemplate<String> {

    public ExactJavaDeduplicator(List<VirtualFileInfo> files) {
        super(files);
    }

    @Override
    protected boolean isMatch(String s1, String s2) {
        return s1.equals(s2);
    }

    @Override
    protected Optional<String> computeSignature(Path path) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream is = Files.newInputStream(path)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = is.read(buffer)) > 0) {
                    digest.update(buffer, 0, read);
                }
            }

            byte[] hashBytes = digest.digest();
            return Optional.of(HexFormat.of().formatHex(hashBytes));
        }

        catch (IOException | NoSuchAlgorithmException e) {
            return Optional.empty();
        }
    }
}
