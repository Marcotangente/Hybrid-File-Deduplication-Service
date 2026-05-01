package be.uliege.info0027.student.dedup.api;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import be.uliege.info0027.deduplication.VirtualFileInfo;
import be.uliege.info0027.student.dedup.common.Request;
import be.uliege.info0027.student.dedup.common.ScanType;
import be.uliege.info0027.student.dedup.common.ActionType;
import be.uliege.info0027.student.dedup.common.EnumUtils;

public class JSONUtils {

    /**
     * Accepts a json string of this format
     *
     * {
     *    "action": "scan_duplicates",
     *    "scan_type": "exact | similar",
     *    "path": "a virtual path",
     *    "user": "user id"
     * }
     * 
     * And returns a Request object, or throws an IllegalArgumentException if the request is invalid.
     */
    public static Request decode(String json) {
        json = json.trim(); // remove spaces at the begining and the end

        if (!json.startsWith("{") || !json.endsWith("}")) {
            throw new IllegalArgumentException("Invalid JSON request.");
        }

        String action = getValue(json, "action");
        String scanType = getValue(json, "scan_type");
        String path = getValue(json, "path");
        String user = getValue(json, "user");

        return new Request(
            EnumUtils.fromString(ActionType.class, action),
            EnumUtils.fromString(ScanType.class, scanType),
            path,
            user
        );
    }

    /**
     * Search for the value of the given key in the json string.
     * Throws an IllegalArgumentException if the value isn't found.
     * The method assume the value is a "string".
     */ 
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

    /**
     * Returns a json containing the groups of files.
     * Each file is represented as its path.
     * The format is
     * {
     *    "status": "success",
     *    "groups": [
     *        [
     *            "/file1-1.png",
     *            "/file1-2.png",
     *            "/folder/file1-3.jpg"
     *        ],
     *        [
     *            "/file2-1.pdf",
     *            "/file2-2.pdf"
     *        ]
     *    ]
     * }
     */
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

    /**
     * Returns the group as a json list of path.
     */
    public static String encodeGroup(List<VirtualFileInfo> group) {
        return group.stream()
                .map(file -> "\"" + file.virtualPath() + "\"")
                .collect(Collectors.joining(", ", "[", "]"));
    }

    /**
     * Returns the errorMessage as a json.
     */
    public static String encode(String errorMessage) {
        return """
        {
          "status": "error",
          "message": "%s"
        }
        """.formatted(errorMessage).trim();
    }
}
