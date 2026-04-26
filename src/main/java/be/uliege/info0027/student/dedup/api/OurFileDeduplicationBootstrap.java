package be.uliege.info0027.student.dedup.api;

import be.uliege.info0027.deduplication.FileDeduplicationBootstrap;
import be.uliege.info0027.deduplication.FrontendGate;

public class OurFileDeduplicationBootstrap implements FileDeduplicationBootstrap{

    @Override
    public FrontendGate getFrontendGate() {
        // Tu renvoies ici une instance de la classe qu'on a créée juste au-dessus
        return new MyFrontendGateImpl();
    }
    
    // Tu auras sans doute d'autres méthodes à implémenter ici selon l'interface
}
