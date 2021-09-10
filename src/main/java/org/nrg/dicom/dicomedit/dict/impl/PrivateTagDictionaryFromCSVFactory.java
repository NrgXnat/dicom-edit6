package org.nrg.dicom.dicomedit.dict.impl;

import org.nrg.dicom.dicomedit.dict.PrivateTagDictEntry;
import org.nrg.dicom.dicomedit.dict.PrivateTagDictionary;
import org.nrg.dicom.dicomedit.dict.PrivateTagDictionaryFactory;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.nrg.dicom.dicomedit.dict.PrivateTagDictEntry.Action.*;

public class PrivateTagDictionaryFromCSVFactory implements PrivateTagDictionaryFactory {
    private List<PrivateTagDictionary> dictionaryList;

    public PrivateTagDictionaryFromCSVFactory() {
        dictionaryList = new ArrayList<>();
    }

    public void load(String label, InputStream is) throws IOException {
        try (BufferedReader br = new BufferedReader( new InputStreamReader(is))) {
            load( label, br);
        }
    }

    protected void load(String label, BufferedReader br) throws IOException {
//        PrivateTagDictionary dictionary = new HashMapPrivateTagDictionary( label);
        PrivateTagDictionary dictionary = new SimplePrivateTagDictionary( label);
        String line = null;
        while( (line = br.readLine()) != null) {
            if( ! line.trim().isEmpty() && ! line.trim().startsWith("#")) {
                dictionary.add(createEntry(line));
            }
        }
        dictionaryList.add( dictionary);
    }

    protected PrivateTagDictEntry createEntry( String line) throws IOException {
        String[] tokens = line.split(",", -1);
        if( tokens.length != 7) {
            String msg = String.format("PrivateTagDictEntry expects 7 tokens; company, creatorID, tag, vr, action, name, comment: '%s'", line);
            throw new IOException( msg);
        }
        // tag has format HHHHxxHH
        String company = tokens[0].trim();
        String creatorID = tokens[1].trim();
        int group;
        int element;
        String tag = tokens[2].trim();
        try {
            if( tag.length() != 8) {
                throw new NumberFormatException(String.format("The tag value, '%s', should have form HHHHxxHH", tag));
            }
            group = Integer.parseInt(tag.substring(0,4), 16);
            element = Integer.parseInt(tag.substring(6,8), 16);
        }
        catch( NumberFormatException e) {
            throw new NumberFormatException(String.format("Invalid tag value: '%s'.", tag));
        }
        String vr = tokens[3].trim();
        String actionString = tokens[4].trim();
        PrivateTagDictEntry.Action action;
        switch (actionString.toLowerCase()) {
            case "keep":
                action = KEEP;
                break;
            case "delete":
                action = DELETE;
                break;
            case "offset":
                action = SHIFT;
                break;
            case "hash":
                action = HASH;
                break;
            case "review":
                action = REVIEW;
                break;
            default:
                throw new IOException(String.format("Line contains unknown action: '%s'", actionString));
        }
        String name = tokens[5].trim();
        String comment = tokens[6].trim();
        return new PrivateTagDictEntry( creatorID, group, element, vr, name, comment, action);
    }

    public Optional<PrivateTagDictionary> getDictionary(String label) {
        return dictionaryList.stream().filter( dict -> dict.getLabel().equals(label)).findAny();
    }
}
