package be.uliege.info0027.student.dedup.engine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.lang.ref.Cleaner;
import java.lang.ref.Cleaner.Cleanable;

import be.uliege.info0027.deduplication.VirtualFileInfo;
import be.uliege.info0027.student.dedup.nativeapi.NativeLibLoader;
import be.uliege.info0027.student.dedup.nativeapi.Filededup;

/**
 * Implements the BatchDeduplicationStrategy using the Filededup library of the first project.
 */
public class NativeCDeduplicator implements BatchDeduplicationStrategy {
    private static final MethodHandle FREE = NativeLibLoader.loadFree();
    private static final Cleaner CLEANER = Cleaner.create();

    private record FreeAction(MemorySegment fd) implements Runnable {
        @Override
        public void run() {
            if (!fd.equals(MemorySegment.NULL))
                Filededup.FDFree(fd);
        }
    }

    private final MemorySegment fd;
    @SuppressWarnings("unused")
    private final Cleanable cleanable;
    private final Map<String, VirtualFileInfo> fileMap = new HashMap<>();

    public NativeCDeduplicator(List<VirtualFileInfo> files) {
        NativeLibLoader.loadFilededup();

        fd = Filededup.FDInit();
        if (fd.equals(MemorySegment.NULL)) {
            throw new RuntimeException("Error while loading filededup");
        }

        // the memory of fd will be free when the Deduplicator is garbage collected
        this.cleanable = CLEANER.register(this, new FreeAction(fd));

        try (Arena arena = Arena.ofConfined()) {
            // allocate memory for the path then free it after the check
            for (VirtualFileInfo file : files) {
                fileMap.put(file.physicalPath(), file);
                MemorySegment path = arena.allocateFrom(file.physicalPath());
                Filededup.FDCheck(fd, path);
            }
        }
    }

    @Override
    public List<List<VirtualFileInfo>> dump() {
        List<List<VirtualFileInfo>> result = new ArrayList<>();
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment lengthPtr = arena.allocate(ValueLayout.JAVA_INT);
            MemorySegment resultPtr = Filededup.FDDump(fd, lengthPtr);
            int totalElements = lengthPtr.get(ValueLayout.JAVA_INT, 0);

            List<VirtualFileInfo> currentGroup = new ArrayList<>();
            for (int i = 0; i < totalElements; i++) {
                MemorySegment currStrPtr = resultPtr.getAtIndex(ValueLayout.ADDRESS, i);

                if (currStrPtr.equals(MemorySegment.NULL)) {
                    if (!currentGroup.isEmpty()) {
                        result.add(new ArrayList<>(currentGroup));
                        currentGroup.clear();
                    }
                }
                else {
                    String path = currStrPtr.reinterpret(Long.MAX_VALUE).getString(0);

                    VirtualFileInfo virtualFile = fileMap.get(path);
                    if (virtualFile != null) {
                        currentGroup.add(virtualFile);
                    }
                }
            }

            freeAfterDump(resultPtr);
        }

        return result;
    }

    private static void freeAfterDump(MemorySegment memory) {
        try {
            if (!memory.equals(MemorySegment.NULL))
                FREE.invokeExact(memory);
        }
        catch (Throwable t) {
            throw new RuntimeException("Failed to free memory", t);
        }
    }
}
