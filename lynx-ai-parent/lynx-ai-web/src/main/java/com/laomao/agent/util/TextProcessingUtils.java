package com.laomao.agent.util;

import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 文本处理工具类
 *
 * <p>提供文本分析、关键词提取、停用词过滤等通用功能</p>
 *
 * @author laomao
 */
public final class TextProcessingUtils {

    private TextProcessingUtils() {
        // 工具类禁止实例化
    }

    /**
     * 中文停用词集合
     *
     * <p>包含常见的中文虚词、代词、疑问词等，用于关键词提取时过滤</p>
     */
    public static final Set<String> STOP_WORDS = Set.of(
            "的", "了", "是", "在", "有", "和", "就", "不", "人", "都", "一", "个", "上", "也", "很", "到",
            "说", "要", "去", "你", "会", "着", "没有", "看", "好", "自己", "这", "那", "什么", "哪些",
            "怎么", "如何", "为什么", "吗", "呢", "啊", "吧", "相关", "内容", "关于", "介绍", "说明",
            "详细", "具体", "请问", "告诉", "帮我"
    );

    /**
     * 无意义词集合
     *
     * <p>包含一些分词错误产生的无意义片段</p>
     */
    public static final Set<String> MEANINGLESS_WORDS = Set.of(
            "ra", "ag", "g相", "关内", "相关内", "关内容"
    );

    /**
     * 英文字符匹配正则（预编译）
     */
    public static final Pattern ENGLISH_PATTERN = Pattern.compile("[a-zA-Z]+");

    /**
     * 中英文标点符号匹配正则（预编译）
     */
    public static final Pattern PUNCTUATION_PATTERN = Pattern.compile("[？?！!，,。.；;：:、]");

    /**
     * 图片占位符匹配正则（预编译）
     *
     * <p>匹配格式：[[IMAGE_1]]、[[IMAGE_2]] 等</p>
     */
    public static final Pattern IMAGE_PLACEHOLDER_PATTERN = Pattern.compile("\\[\\[IMAGE_(\\d+)\\]\\]");

    /**
     * 工具调用标记匹配正则（预编译）
     *
     * <p>匹配格式：[TOOL_CALL]...[/TOOL_CALL]</p>
     */
    public static final Pattern TOOL_CALL_PATTERN = Pattern.compile("\\[TOOL_CALL\\].*?\\[/TOOL_CALL\\]", Pattern.DOTALL);

    /**
     * 判断词语是否为停用词
     *
     * @param word 待检查的词语
     * @return 是否为停用词
     */
    public static boolean isStopWord(String word) {
        return word == null || word.length() < 2 || STOP_WORDS.contains(word);
    }

    /**
     * 判断词语是否为无意义词
     *
     * @param word 待检查的词语
     * @return 是否为无意义词
     */
    public static boolean isMeaninglessWord(String word) {
        return word == null || MEANINGLESS_WORDS.contains(word);
    }

    /**
     * 判断词语是否有效（非停用词且非无意义词）
     *
     * @param word 待检查的词语
     * @return 是否为有效词语
     */
    public static boolean isValidKeyword(String word) {
        return word != null && word.length() >= 2
                && !STOP_WORDS.contains(word)
                && !MEANINGLESS_WORDS.contains(word);
    }

    /**
     * 移除文本中的标点符号
     *
     * @param text 原始文本
     * @return 移除标点后的文本
     */
    public static String removePunctuation(String text) {
        if (text == null) {
            return "";
        }
        return PUNCTUATION_PATTERN.matcher(text).replaceAll(" ").trim();
    }

    /**
     * 统计子字符串在文本中出现的次数
     *
     * @param text 文本
     * @param substring 子字符串
     * @return 出现次数
     */
    public static int countOccurrences(String text, String substring) {
        if (text == null || substring == null || substring.isEmpty()) {
            return 0;
        }
        int count = 0;
        int index = 0;
        String lowerText = text.toLowerCase();
        String lowerSub = substring.toLowerCase();
        while ((index = lowerText.indexOf(lowerSub, index)) != -1) {
            count++;
            index += lowerSub.length();
        }
        return count;
    }

    /**
     * 判断文本是否为纯问题片段（不包含实质内容）
     *
     * @param text 文本内容
     * @return 是否为纯问题片段
     */
    public static boolean isPureQuestionSegment(String text) {
        if (text == null || text.length() < 20) {
            return true;
        }
        // 问题特征词
        String[] questionIndicators = {"什么", "如何", "怎么", "为什么", "哪些", "是否", "能否", "？", "?"};
        int questionCount = 0;
        for (String indicator : questionIndicators) {
            if (text.contains(indicator)) {
                questionCount++;
            }
        }
        // 如果问题特征词过多，且文本较短，认为是纯问题
        return questionCount >= 2 && text.length() < 100;
    }

    /**
     * 判断文本是否为目录内容
     *
     * @param text 文本内容
     * @return 是否为目录
     */
    public static boolean isTableOfContents(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }

        // 目录特征1：包含大量页码引用（如 "....... 12"）
        int pageRefCount = 0;
        String[] lines = text.split("\n");
        for (String line : lines) {
            if (line.matches(".*\\.{3,}\\s*\\d+\\s*$") || line.matches(".*\\s+\\d+\\s*$")) {
                pageRefCount++;
            }
        }
        if (pageRefCount >= 3) {
            return true;
        }

        // 目录特征2：包含"目录"关键词且有多个章节编号
        if (text.contains("目录") || text.contains("CONTENTS") || text.contains("Contents")) {
            int chapterCount = 0;
            for (String line : lines) {
                if (line.matches("^\\s*(第[一二三四五六七八九十]+章|\\d+\\.\\d*|[一二三四五六七八九十]+、).*")) {
                    chapterCount++;
                }
            }
            if (chapterCount >= 3) {
                return true;
            }
        }

        return false;
    }

    /**
     * 以编码容错方式读取文本文件内容
     *
     * <p>依次尝试 UTF-8、GBK 严格解码，若均失败则使用 UTF-8 并替换非法字节，
     * 避免 {@code MalformedInputException} 导致知识库处理中断。</p>
     *
     * @param filePath 文件路径
     * @return 文件文本内容
     * @throws java.io.IOException 读取文件时发生 I/O 错误
     */
    public static String readFileWithCharsetFallback(Path filePath) throws java.io.IOException {
        byte[] bytes = Files.readAllBytes(filePath);

        // 第一次尝试：UTF-8 严格解码
        if (isValidEncoding(bytes, StandardCharsets.UTF_8)) {
            return new String(bytes, StandardCharsets.UTF_8);
        }

        // 第二次尝试：GBK 解码（中文 Windows 常见编码）
        Charset gbk = Charset.forName("GBK");
        String gbkText = new String(bytes, gbk);
        if (!containsMojibake(gbkText)) {
            return gbkText;
        }

        // 最终兜底：UTF-8 替换非法字节
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * 检测字节数组是否能被指定字符集正确解码
     *
     * <p>使用 {@link CodingErrorAction#REPORT} 模式，遇到非法字节立即报告失败。</p>
     *
     * @param bytes 原始字节数组
     * @param charset 目标字符集
     * @return 是否能被正确解码
     */
    private static boolean isValidEncoding(byte[] bytes, Charset charset) {
        try {
            charset.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(java.nio.ByteBuffer.wrap(bytes));
            return true;
        } catch (java.nio.charset.CharacterCodingException e) {
            return false;
        }
    }

    /**
     * 检测文本是否包含乱码特征
     *
     * <p>通过检测替换字符（U+FFFD）和异常控制字符来判断解码结果是否可信。</p>
     *
     * @param text 待检测文本
     * @return 是否包含乱码特征
     */
    private static boolean containsMojibake(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        // 检测 Unicode 替换字符
        if (text.indexOf('\uFFFD') >= 0) {
            return true;
        }
        // 检测异常高频的控制字符（非正常文本中不应大量出现）
        int controlCount = 0;
        for (int i = 0; i < Math.min(text.length(), 500); i++) {
            char c = text.charAt(i);
            if (c < 0x20 && c != '\n' && c != '\r' && c != '\t') {
                controlCount++;
            }
        }
        return controlCount > 5;
    }
}
