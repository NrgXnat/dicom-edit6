package org.nrg.dicom.dicomedit.dict.impl;

import org.nrg.dicom.dicomedit.dict.PrivateTagDictEntry;
import org.nrg.dicom.dicomedit.dict.PrivateTagDictionary;
import org.nrg.dicom.mizer.tags.TagPath;

import java.util.*;

public class HashMapPrivateTagDictionary extends HashMap< TagPath,PrivateTagDictEntry> implements PrivateTagDictionary {
    private String label;
    public HashMapPrivateTagDictionary(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public Optional<PrivateTagDictEntry> getEntry(TagPath tagPath) {
        return Optional.ofNullable( get( tagPath));
    }

    @Override
    public boolean add(PrivateTagDictEntry entry) {
        put( entry.getTagPath(), entry);
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends PrivateTagDictEntry> entries) {
        entries.forEach( entry -> put( entry.getTagPath(), entry));
        return true;
    }

}
