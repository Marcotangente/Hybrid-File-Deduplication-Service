package be.uliege.info0027.student.dedup.engine;

import java.util.ArrayList;
import java.util.List;
import java.lang.foreign.*;

import be.uliege.info0027.deduplication.VirtualFileInfo;
import be.uliege.info0027.student.dedup.nativeapi.NativeLibLoader;
import be.uliege.info0027.student.dedup.nativeapi.Filededup;

public class NativeCDeduplicator implements BatchDeduplicator, AutoCloseable {
    private MemorySegment fdHandle = MemorySegment.NULL;

    public NativeCDeduplicator(List<VirtualFileInfo> files) {
        NativeLibLoader.loadFilededup();

        fdHandle = Filededup.FDInit();
        if (fdHandle.equals(MemorySegment.NULL)) {
            throw new RuntimeException("Error while loading filededup");
        }

        try (Arena arena = Arena.ofConfined()) {
            Filededup.FDCheck(fdHandle, arena.allocateFrom("docs/statement.pdf"));
            Filededup.FDCheck(fdHandle, arena.allocateFrom("../Projet-2/docs/statement.pdf"));
        }
    }

    @Override
    public List<List<VirtualFileInfo>> dump() {
        // TODO Auto-generated method stub
        return null;
    }

    public List<String> testDump() {
        if (fdHandle.equals(MemorySegment.NULL)) {
            return List.of();
        }

        List<String> results = new ArrayList<>();

        try (Arena arena = Arena.ofConfined()) {
            // Alloue un pointeur pour recevoir l'entier 'length'
            MemorySegment lengthPtr = arena.allocate(ValueLayout.JAVA_INT);
            
            // Appel au C (char**)
            MemorySegment resultPtr = Filededup.FDDump(fdHandle, lengthPtr);
            
            int length = lengthPtr.get(ValueLayout.JAVA_INT, 0);

            // On parcourt le tableau de pointeurs
            for (int i = 0; i < length; i++) {
                // On récupère le char* à l'index i
                MemorySegment strPtr = resultPtr.getAtIndex(ValueLayout.ADDRESS, i);
                
                if (strPtr.equals(MemorySegment.NULL)) {
                    results.add(null); // Marqueur de fin de groupe dans ta liste si besoin
                } else {
                    // Conversion char* -> String Java
                    String path = strPtr.reinterpret(Long.MAX_VALUE).getString(0);
                    results.add(path);
                }
            }
        }
        return results;
    }

    @Override
    public void close() {
        if (!fdHandle.equals(MemorySegment.NULL)) {
            Filededup.FDFree(fdHandle);
            fdHandle = MemorySegment.NULL;
        }
    }
}
