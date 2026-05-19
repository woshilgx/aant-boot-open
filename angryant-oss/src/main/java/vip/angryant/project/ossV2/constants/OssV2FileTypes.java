package vip.angryant.project.ossV2.constants;

import java.util.Arrays;
import java.util.List;

/**
 * OSS V2 文件类型常量
 * 定义文件类型分组和对应的扩展名列表
 *
 * @author lgx
 * @date 2026-02-26
 */
public class OssV2FileTypes {

    /**
     * 文件类型分组枚举
     */
    public enum FileTypeGroup {
        IMAGE("image", "图片", Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg", "ico",
            "tif", "tiff", "psd", "raw", "heic", "heif"
        )),

        DOCUMENT("document", "文档", Arrays.asList(
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            "txt", "rtf", "odt", "ods", "odp", "csv"
        )),

        VIDEO("video", "视频", Arrays.asList(
            "mp4", "avi", "mov", "wmv", "flv", "mkv", "webm",
            "m4v", "3gp", "rmvb", "rm", "asf", "ts"
        )),

        AUDIO("audio", "音频", Arrays.asList(
            "mp3", "wav", "flac", "aac", "ogg", "wma", "m4a", "opus"
        )),

        ARCHIVE("archive", "压缩包", Arrays.asList(
            "zip", "rar", "7z", "tar", "gz", "bz2", "xz", "cab", "iso"
        ));

        private final String code;
        private final String label;
        private final List<String> extensions;

        FileTypeGroup(String code, String label, List<String> extensions) {
            this.code = code;
            this.label = label;
            this.extensions = extensions;
        }

        public String getCode() {
            return code;
        }

        public String getLabel() {
            return label;
        }

        public List<String> getExtensions() {
            return extensions;
        }
    }

    /**
     * 根据分组代码获取扩展名列表
     *
     * @param groupCode 分组代码（image/document/video/audio/archive/all）
     * @return 扩展名列表，如果未找到返回空列表
     */
    public static List<String> getExtensionsByGroup(String groupCode) {
        if (groupCode == null || groupCode.isEmpty()) {
            return Arrays.asList();
        }

        // 查找对应分组
        for (FileTypeGroup group : FileTypeGroup.values()) {
            if (group.getCode().equalsIgnoreCase(groupCode)) {
                return group.getExtensions();
            }
        }

        return Arrays.asList();
    }

    /**
     * 获取所有文件类型的扩展名列表（全部）
     *
     * @return 所有扩展名列表
     */
    public static List<String> getAllExtensions() {
        return Arrays.asList(
            // 图片
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg", "ico",
            "tif", "tiff", "psd", "raw", "heic", "heif",
            // 文档
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            "txt", "rtf", "odt", "ods", "odp", "csv",
            // 视频
            "mp4", "avi", "mov", "wmv", "flv", "mkv", "webm",
            "m4v", "3gp", "rmvb", "rm", "asf", "ts",
            // 音频
            "mp3", "wav", "flac", "aac", "ogg", "wma", "m4a", "opus",
            // 压缩包
            "zip", "rar", "7z", "tar", "gz", "bz2", "xz", "cab", "iso"
        );
    }

    /**
     * 判断是否为有效的分组代码
     *
     * @param groupCode 分组代码
     * @return 是否有效
     */
    public static boolean isValidGroupCode(String groupCode) {
        if (groupCode == null || groupCode.isEmpty()) {
            return false;
        }

        for (FileTypeGroup group : FileTypeGroup.values()) {
            if (group.getCode().equalsIgnoreCase(groupCode)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 判断文件扩展名是否属于指定分组
     *
     * @param extension 文件扩展名（如 "jpg"）
     * @param groupCode 分组代码（如 "image"）
     * @return 是否属于该分组
     */
    public static boolean isBelongToGroup(String extension, String groupCode) {
        if (extension == null || extension.isEmpty()) {
            return false;
        }

        List<String> extensions = getExtensionsByGroup(groupCode);
        return extensions.contains(extension.toLowerCase());
    }

    /**
     * 根据文件扩展名获取所属分组代码
     *
     * @param extension 文件扩展名（如 "jpg"）
     * @return 分组代码，如果未找到返回 null
     */
    public static String getGroupCodeByExtension(String extension) {
        if (extension == null || extension.isEmpty()) {
            return null;
        }

        String ext = extension.toLowerCase();

        for (FileTypeGroup group : FileTypeGroup.values()) {
            if (group.getExtensions().contains(ext)) {
                return group.getCode();
            }
        }

        return null;
    }

    /**
     * 获取所有分组的代码列表
     *
     * @return 分组代码列表
     */
    public static List<String> getAllGroupCodes() {
        return Arrays.asList(
            FileTypeGroup.IMAGE.getCode(),
            FileTypeGroup.DOCUMENT.getCode(),
            FileTypeGroup.VIDEO.getCode(),
            FileTypeGroup.AUDIO.getCode(),
            FileTypeGroup.ARCHIVE.getCode()
        );
    }
}