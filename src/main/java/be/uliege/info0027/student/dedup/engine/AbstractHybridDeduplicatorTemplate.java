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

    private record FileGroup<S>(List<VirtualFileInfo> files, S signature) {}

    private final List<FileGroup<S>> GROUPS = new ArrayList<>();

    public AbstractHybridDeduplicatorTemplate(List<VirtualFileInfo> files) {
        for (VirtualFileInfo file : files)
            computeSignature(Paths.get(file.physicalPath())).ifPresent(sig -> add(file, sig));
    }

    protected abstract boolean isMatch(S s1, S s2);

    protected abstract Optional<S> computeSignature(Path path);

    private void add(VirtualFileInfo file, S signature) {
        for (FileGroup<S> group : GROUPS) {
            if (isMatch(signature, group.signature())) {
                group.files().add(file);
                return;
            }
        }

        FileGroup<S> newGroup = new FileGroup<>(new ArrayList<>(List.of(file)), signature);
        GROUPS.add(newGroup);
    }

    @Override
    public List<List<VirtualFileInfo>> dump() {
        return GROUPS.stream()
            .filter(group -> group.files().size() > 1) // only groups with more than 1 file
            .map(FileGroup::files) // maps the group to it's associated list
            .toList();
    }

    @Override
    public Optional<VirtualFileInfo> getDuplicate(Path path) {
        Optional<S> sig = computeSignature(path);
        if (sig.isEmpty())
            return Optional.empty();

        return GROUPS.stream()
        .filter(group -> isMatch(sig.get(), group.signature())) // only groups with same signature
        .map(FileGroup::files) // maps the group to it's associated list
        .flatMap(List::stream) // just a stream of all VirtualFileInfo, no more groups
        .filter(f -> !f.physicalPath().equals(path.toString()))
        .findFirst();
    }
}
