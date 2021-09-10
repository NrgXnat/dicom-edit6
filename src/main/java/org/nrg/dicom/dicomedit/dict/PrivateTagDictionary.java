package org.nrg.dicom.dicomedit.dict;

import org.nrg.dicom.mizer.tags.TagPath;

import java.util.Collection;
import java.util.Optional;

public interface PrivateTagDictionary {

    String getLabel();

    Optional<PrivateTagDictEntry> getEntry(TagPath tagPath);

    boolean add( PrivateTagDictEntry entry);
    boolean addAll(Collection<? extends PrivateTagDictEntry> entries);
}
