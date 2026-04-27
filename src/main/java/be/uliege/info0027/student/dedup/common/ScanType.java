package be.uliege.info0027.student.dedup.common;

public enum ScanType {
    EXACT,
    SIMILAR;

    public static ScanType fromString(String value) {
        for (ScanType type : ScanType.values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown scan type : " + value);
    }
}
