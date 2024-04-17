package org.nrg.dicom.dicomedit.scriptpreprocessor;

import org.nrg.dicom.dicomedit.DE6Script;
import org.nrg.dicom.dicomedit.ScriptPreProcessor;

import java.util.ArrayList;
import java.util.List;

/**
 * This processor strips all escaped newlines out of the script.
 */
public class ScriptProcessorRemoveEscNewline implements ScriptPreProcessor {

    public ScriptProcessorRemoveEscNewline() {}

    @Override
    public DE6Script process(DE6Script script) {
        return null;
    }

    /**
     * strips all escaped newlines
     *
     * @param lines list of lines to strip.
     * @return list of stripped lines.
     */
    @Override
    public List<String> process(List<String> lines) {
        this.lines = lines;
        joinedLines = new ArrayList<>(lines.size());
        if( ! lines.isEmpty()) {
            int index = 0;
            while( index < lines.size()) {
                index = stitch( lines.get(index), index+1);
            }
        }
        return joinedLines;
    }

    private List<String> lines;
    private List<String> joinedLines;

    private int stitch( String s, int nexti) {
        if( s.endsWith("\\")) {
            StringBuilder sb = new StringBuilder(s.substring(0,s.length()-1));
            if( nexti < lines.size()) {
                sb.append(lines.get(nexti));
                nexti++;
                return stitch(sb.toString(), nexti);
            } else {
                joinedLines.add(sb.toString());
                return nexti;
            }
        } else {
            joinedLines.add(s);
            return nexti;
        }
    }

}
