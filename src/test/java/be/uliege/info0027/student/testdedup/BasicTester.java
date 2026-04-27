package be.uliege.info0027.student.testdedup;

import be.uliege.info0027.deduplication.FileDeduplicationBootstrap;
import java.util.ServiceLoader;
import org.junit.jupiter.api.Test;

public class BasicTester {

    @Test
    void testInitialisation() {
        // Cette ligne simule ce que le correcteur automatique fera
        ServiceLoader<FileDeduplicationBootstrap> loader = 
            ServiceLoader.load(FileDeduplicationBootstrap.class);

        if (loader.findFirst().isPresent()) {
            System.out.println("✅ Succès : Ton implémentation a été trouvée !");
            FileDeduplicationBootstrap boot = loader.findFirst().get();
            System.out.println("FrontendGate chargé : " + boot.getFrontendGate());
            System.out.println("StorageChecker chargé : " + boot.getStorageChecker());
        } else {
            System.err.println("❌ Erreur : Ton implémentation n'est pas détectée.");
            System.err.println("Vérifie ton fichier dans META-INF/services/");
        }
    }
}
