package be.uliege.info0027.student.dedup.api;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import be.uliege.info0027.deduplication.VirtualFileInfo;
import be.uliege.info0027.student.dedup.common.Request;
import be.uliege.info0027.student.dedup.common.ScanType;

public class JSONUtils {
    public static Request decode(String json) {
        json = json.trim(); // remove spaces at the begining and the end

        if (!json.startsWith("{") || !json.endsWith("}")) {
            throw new IllegalArgumentException("Invalid JSON request.");
        }

        String action = getValue(json, "action");
        String scanTypeStr = getValue(json, "scan_type");
        String path = getValue(json, "path");
        String user = getValue(json, "user");

        if (!"scan_duplicates".equals(action)) {
            throw new IllegalArgumentException("Invalid action : " + action);
        }

        return new Request(
            ScanType.fromString(scanTypeStr),
            path,
            user
        );
    }

    private static String getValue(String json, String key) {
        // \"key\" search for "key:
        // \s*:\s* search for the :, with optional spaces before and after
        // \"([^"]+)\" take all the tings between the next " "
        Pattern pattern = Pattern.compile("\"" + key + "\":\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(json);

        if (matcher.find())
            return matcher.group(1);
        else
            throw new IllegalArgumentException("Missing " + key + " in the JSON");
    }

    public static String encode(List<List<VirtualFileInfo>> fileGroups) {
        String groupsJson = fileGroups.stream()
            .map(group -> encodeGroup(group))
            .collect(Collectors.joining(",\n    "));

        return """
        {
          "status": "success",
          "groups": [
            %s
          ]
        }
        """.formatted(groupsJson).trim();
    }

    public static String encodeGroup(List<VirtualFileInfo> group) {
        return group.stream()
                .map(file -> "\"" + file.virtualPath() + "\"")
                .collect(Collectors.joining(", ", "[", "]"));
    }

    public static String encode(String errorMessage) {
        return """
        {
          "status": "error",
          "message": "%s"
        }
        """.formatted(errorMessage).trim();
    }
}
