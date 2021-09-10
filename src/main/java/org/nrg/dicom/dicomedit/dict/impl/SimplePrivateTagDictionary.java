package org.nrg.dicom.dicomedit.dict.impl;

import org.nrg.dicom.dicomedit.dict.PrivateTagDictEntry;
import org.nrg.dicom.dicomedit.dict.PrivateTagDictionary;
import org.nrg.dicom.mizer.tags.TagPath;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Stream;

public class SimplePrivateTagDictionary extends ArrayList<PrivateTagDictEntry> implements PrivateTagDictionary {
    private String label;
    public SimplePrivateTagDictionary(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public Optional<PrivateTagDictEntry> getEntry(TagPath tagPath) {
        return this.stream().filter( entry -> entry.getTagPath().isMatch( tagPath)).findAny();
    }

}
