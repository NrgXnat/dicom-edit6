package org.nrg.dicom.dicomedit.dict;

import java.util.Optional;

public interface PrivateTagDictionaryFactory {

    Optional<PrivateTagDictionary> getDictionary(String label);
}
