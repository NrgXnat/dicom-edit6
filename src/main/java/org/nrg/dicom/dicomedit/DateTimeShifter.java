package org.nrg.dicom.dicomedit;

import java.time.Duration;

public interface DateTimeShifter {

    String shiftBySeconds( long increment);
    String shiftByDays( long increment);
    String shift(long increment, String incrementUnits);
    String shift(Duration duration);
}
