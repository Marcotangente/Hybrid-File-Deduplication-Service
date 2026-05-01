package be.uliege.info0027.student.dedup.engine;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import be.uliege.info0027.deduplication.VirtualFileInfo;

/**
 * Abstract template for a hybrid deduplication which implements the two deduplication strategies.
 * This implementation works by associating each file with a signature of type S.
 * The subclasses have to provide a way of computing the signature and a way of comparing the signatures to know if they match.
 */
public abstract class AbstractHybridDeduplicatorTemplate<S> implements BatchDeduplicationStrategy, UnitaryDeduplicationStrategy {

    /**
     * Association of a VirtualFileInfo and its signature S
     */
    private record FileSignature<S>(VirtualFileInfo file, S signature) {}

    private final List<List<FileSignature<S>>> GROUPS = new ArrayList<>();

    public AbstractHybridDeduplicatorTemplate(List<VirtualFileInfo> files) {
        for (VirtualFileInfo file : files)
            computeSignature(Paths.get(file.physicalPath())).ifPresent(sig -> add(file, sig));
    }

    protected abstract boolean isMatch(S s1, S s2);

    protected abstract Optional<S> computeSignature(Path path);

    private void add(VirtualFileInfo file, S signature) {
        for (List<FileSignature<S>> group : GROUPS) {
            if (isMatch(signature, group.get(0).signature())) {
                group.add(new FileSignature<>(file, signature));
                return;
            }
        }

        List<FileSignature<S>> newGroup = new ArrayList<>();
        newGroup.add(new FileSignature<>(file, signature));
        GROUPS.add(newGroup);
    }

    @Override
    public List<List<VirtualFileInfo>> dump() {
        return GROUPS.stream()
            .filter(group -> group.size() > 1)
            .map(group -> group.stream() // maps the group of {vfi, sig} to group of vfi
                .map(FileSignature::file) // maps a {vfi, sig} to vfi
                .toList())
            .toList();
    }

    @Override
    public Optional<VirtualFileInfo> getDuplicate(Path path) {
        Optional<S> sig = computeSignature(path);
        if (sig.isEmpty())
            return Optional.empty();

        return GROUPS.stream()
        .filter(group -> isMatch(sig.get(), group.get(0).signature())) // only groups with same signature
        .flatMap(List::stream) // just a stream of all FileSignature, no more groups
        .map(FileSignature::file)
        .filter(f -> !f.physicalPath().equals(path.toString()))
        .findFirst();
    }
}
