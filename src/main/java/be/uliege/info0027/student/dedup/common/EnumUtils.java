package be.uliege.info0027.student.dedup.common;

public class EnumUtils {
    public static <T extends Enum<T>> T fromString(Class<T> enumClass, String value) {
        for (T constant : enumClass.getEnumConstants()) {
            if (constant.name().equalsIgnoreCase(value)) {
                return constant;
            }
        }
        throw new IllegalArgumentException("Unknown value for " + enumClass.getSimpleName() + " : " + value);
    }
}
