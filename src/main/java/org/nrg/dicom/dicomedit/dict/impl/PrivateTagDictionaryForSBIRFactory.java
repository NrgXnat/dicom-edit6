package org.nrg.dicom.dicomedit.dict.impl;

import java.io.IOException;

public class PrivateTagDictionaryForSBIRFactory extends PrivateTagDictionaryFromCSVFactory{
    public PrivateTagDictionaryForSBIRFactory() throws IOException {
        super();
        load( "CT-profile", PrivateTagDictionaryForSBIRFactory.class.getClassLoader().getResourceAsStream("profiles/CT-profile.csv"));
    }
}
