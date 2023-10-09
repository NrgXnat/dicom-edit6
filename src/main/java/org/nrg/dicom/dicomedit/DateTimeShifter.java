package org.nrg.dicom.dicomedit;

public interface DateTimeShifter {

    String shiftBySeconds( long increment);
    String shiftByDays( long increment);
    String shift(long increment, String incrementUnits);
}
