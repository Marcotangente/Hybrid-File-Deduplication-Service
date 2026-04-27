package be.uliege.info0027.student.dedup.nativeapi;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class NativeLibLoader {
    private static boolean loaded = false;

    public static void loadFilededup() {
        if (loaded) return;

        String libPathInJar = "/linux/filededup.so"; 
        
        try (InputStream is = NativeLibLoader.class.getResourceAsStream(libPathInJar)) {
            if (is == null) {
                throw new RuntimeException("Counld not find the native library in the JAR : " + libPathInJar);
            }

            Path tempLib = Files.createTempFile("filededup-", ".so");
            tempLib.toFile().deleteOnExit();

            Files.copy(is, tempLib, StandardCopyOption.REPLACE_EXISTING);

            System.load(tempLib.toAbsolutePath().toString());
            loaded = true;
        } catch (Exception e) {
            throw new RuntimeException("Error while loading the native library filededup", e);
        }
    }
}
