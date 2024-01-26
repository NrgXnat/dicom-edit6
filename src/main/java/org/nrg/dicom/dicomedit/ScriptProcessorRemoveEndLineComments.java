package org.nrg.dicom.dicomedit;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * This processor strips all end-line comments out of the script.
 * Scan for comment-start string "//".
 * Lines can contain URLs. If the character before "//" is ":" then don't match.
 */
public class ScriptProcessorRemoveEndLineComments implements ScriptDirectiveProcessor {

    private static final Pattern pattern = Pattern.compile(".*?(?<comment>(?<!:)//)");

    public ScriptProcessorRemoveEndLineComments() {}

    @Override
    public DE6Script process(DE6Script script) {
        return null;
    }

    /**
     * strips all end-line comments
     *
     * @param lines list of lines to strip.
     * @return list of stripped lines.
     */
    @Override
    public List<String> process(List<String> lines) {
        return lines.stream()
            .map(this::removeComment)
            .collect(Collectors.toList());
    }

    private String removeComment(String line) {
        Matcher matcher = pattern.matcher(line);
        if( matcher.find()) {
            return line.substring(0, matcher.start("comment"));
        } else {
            return line;
        }
    }
}
