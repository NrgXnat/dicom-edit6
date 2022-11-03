package org.nrg.dicom.dicomedit.functions;

public interface DateTimeShifter {

    String shiftBySeconds( String dateTimeString, int increment);
}
