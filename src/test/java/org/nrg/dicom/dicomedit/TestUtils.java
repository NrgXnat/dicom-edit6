package org.nrg.dicom.dicomedit;

import org.nrg.dicom.mizer.objects.DicomObjectI;

public class TestUtils {
    public static class TestTag {
        int tag;
        String value;
        public TestTag( int tag, String value) {
            this.tag = tag;
            this.value = value;
        }
        public String valueFrom( DicomObjectI dobj) {
            return dobj.getString( tag);
        }
    }
    public static class TestSeqTag {
        int[] tag;
        String value;
        public TestSeqTag( int[] tag, String value) {
            this.tag = tag;
            this.value = value;
        }
        public String valueFrom( DicomObjectI dobj) {
            return dobj.getString( tag);
        }
    }

    public static void put( DicomObjectI dobj, TestTag tag) {
        dobj.putString( tag.tag, tag.value);
    }

    public static void put( DicomObjectI dobj, TestSeqTag tag) {
        dobj.putString( tag.tag, tag.value);
    }

}
