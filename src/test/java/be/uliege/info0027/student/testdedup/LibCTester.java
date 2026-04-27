package be.uliege.info0027.student.testdedup;

import java.util.List;

import org.junit.jupiter.api.Test;

import be.uliege.info0027.student.dedup.engine.NativeCDeduplicator;

public class LibCTester {

    @Test
    void test() {
        NativeCDeduplicator dedup = new NativeCDeduplicator(null);

        List<String> dumpRes = dedup.testDump();
        for (String s : dumpRes) {
            if (s == null)
                System.out.println("");
            else
                System.out.println(s);
        }
    }
}
