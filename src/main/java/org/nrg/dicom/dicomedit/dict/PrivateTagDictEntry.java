package org.nrg.dicom.dicomedit.dict;

import org.nrg.dicom.dicomedit.TagPathFactory;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.tags.TagPath;

import java.util.Objects;

public class PrivateTagDictEntry {
    private final static int ELEMENT_MASK = 0x000000FF;

    private final String creatorID;
    private final int group;
    private final int element;
    private final String vr;
    private final String name;
    private final String comment;
    private final Action action;
    private final TagPath tagPath;

    public enum Action {
        KEEP, DELETE, HASH, SHIFT, REVIEW
    }

    public PrivateTagDictEntry(String creatorID, int group, int element, String vr, String name, String comment, Action action) {
        this.creatorID = creatorID;
        this.group = group;
        this.element = element;
        this.vr = vr;
        this.name = name;
        this.comment = comment;
        this.action = action;
        this.tagPath = createTagPath( group, element, creatorID);
    }

    public PrivateTagDictEntry(String creatorID, int tag, String vr, String name, String comment, Action action) {
        this( creatorID, tag >> 16, (tag & ELEMENT_MASK), vr, name, comment, action);
    }

    public boolean isMatch(int tag, String creatorID, String vr) {
        return ( tag >> 16) == group
                && (tag & ELEMENT_MASK) == element
                && this.creatorID.equals(creatorID)
                && this.vr.equals(vr);
    }

    public Action getAction() {
        return action;
    }

    public TagPath getTagPath() {
        return tagPath;
    }

    // MizerException is recast as RunTimeException.
    protected TagPath createTagPath( int group, int element, String creatorID) {
        try {
            String s = String.format("(%04X,{%s}%02X)", group, creatorID, element);
            return TagPathFactory.createDE6Instance(s);
        }
        catch( MizerException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PrivateTagDictEntry entry = (PrivateTagDictEntry) o;
        return group == entry.group && element == entry.element && creatorID.equals(entry.creatorID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(creatorID, group, element);
    }
}
