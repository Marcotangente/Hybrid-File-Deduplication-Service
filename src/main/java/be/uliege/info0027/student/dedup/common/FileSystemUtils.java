package be.uliege.info0027.student.dedup.common;

import java.util.ArrayList;
import java.util.List;

import be.uliege.info0027.deduplication.VirtualFileInfo;
import be.uliege.info0027.deduplication.VirtualFileSystem;

public class FileSystemUtils {

    private FileSystemUtils() {} // utility class, no instantiation

    // For GlobalDeduplicationDetector: gets ALL files across ALL users
    public static List<VirtualFileInfo> getAllFilesRecursively(VirtualFileSystem vfs) {
        List<VirtualFileInfo> result = new ArrayList<>();
        for (VirtualFileInfo file : vfs.listContent()) {
            if (file.isDirectory()) {
                result.addAll(getAllFilesRecursively(vfs, file.userId(), file.virtualPath()));
            } else {
                result.add(file);
            }
        }
        return result;
    }

    // For FileDedupApi: gets all files for a specific user and path
    public static List<VirtualFileInfo> getAllFilesRecursively(VirtualFileSystem vfs, String userId, String path) {
        List<VirtualFileInfo> result = new ArrayList<>();
        for (VirtualFileInfo file : vfs.listContent(userId, path)) {
            if (file.isDirectory()) {
                result.addAll(getAllFilesRecursively(vfs, file.userId(), file.virtualPath()));
            } else {
                result.add(file);
            }
        }
        return result;
    }
}