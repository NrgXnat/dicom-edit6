package org.nrg.dicom.dicomedit.dict;

import org.junit.Test;

import static org.junit.Assert.*;

public class PrivateTagDictEntryTest {

    @Test
    public void testMatch() {
        PrivateTagDictEntry entry = new PrivateTagDictEntry( "ELSCINT1", 0x00E1, 0x0001, "UN", null, null, PrivateTagDictEntry.Action.KEEP );
        assertTrue( entry.isMatch( 0x00E11001, "ELSCINT1", "UN"));
    }

    @Test
    public void testTagPath() {
        try {
            PrivateTagDictEntry entry = new PrivateTagDictEntry("ELSCINT1", 0x00E1, 0x0001, "UN", null, null, PrivateTagDictEntry.Action.KEEP);
            assertEquals("00E1\"ELSCINT1\"1001", entry.getTagPath().getPath());
        }
        catch ( Exception e) {
            fail("Unexpected Exception: " + e.getMessage());
        }
    }
}
