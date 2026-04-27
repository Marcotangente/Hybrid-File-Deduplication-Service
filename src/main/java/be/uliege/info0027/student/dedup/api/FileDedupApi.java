package be.uliege.info0027.student.dedup.api;

import java.util.stream.Stream;
import be.uliege.info0027.deduplication.FrontendGate;

public class FileDedupApi implements FrontendGate {

    @Override
    public String accept(String arg0) {
        // TODO Auto-generated method stub

        return null;
    }

    @Override
    public Stream<String> acceptStream(String arg0) {
        // TODO Auto-generated method stub
        return null;
    }
    

    // both methods will probably ask jsondecoder to see if the request is well formated and to read the arguments, then pass the work to an engine created by the factory then return the result
}

