package org.nrg.dicom.dicomedit.dict.impl;

import org.nrg.dicom.dicomedit.dict.PrivateTagDictEntry;
import org.nrg.dicom.dicomedit.dict.PrivateTagDictionary;
import org.nrg.dicom.dicomedit.dict.PrivateTagDictionaryFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.nrg.dicom.dicomedit.dict.PrivateTagDictEntry.Action.*;

public class PrivateTagDictionaryTestFactory implements PrivateTagDictionaryFactory {
    private List<PrivateTagDictionary> dictionaryList;

    public PrivateTagDictionaryTestFactory() {
        dictionaryList = new ArrayList<>();
        init();
   }

    private void init() {
        PrivateTagDictionary dictionary = new SimplePrivateTagDictionary("Philips");
        dictionary.addAll( Arrays.asList(
                new PrivateTagDictEntry("ELSCINT1", 0x00E1, 0x0001, "UN", "", "", KEEP),
                new PrivateTagDictEntry("ELSCINT1", 0x00E1, 0x0021, "DS", "Exposure Dose Sequence:DLP Total", "", KEEP)
        ));
        dictionaryList.add( dictionary);

        dictionary = new SimplePrivateTagDictionary("GE");
        dictionary.addAll( Arrays.asList(
                new PrivateTagDictEntry("GEMS_ACQU_01", 0x0019, 0x0002, "SL", "Number of cells I in Detector", "", KEEP),
                new PrivateTagDictEntry("GEMS_ACQU_01", 0x0019, 0x0003, "DS", "Cell number at Theta", "", KEEP)
        ));
        dictionaryList.add( dictionary);
    }

    public Optional<PrivateTagDictionary> getDictionary(String label) {
        return dictionaryList.stream().filter( dict -> dict.getLabel().equals(label)).findAny();
    }
}
