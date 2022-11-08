package org.nrg.dicom.dicomedit.defaultDateTimeShifter;

import java.time.OffsetDateTime;

public interface OffsetDateTimeFactory {
    OffsetDateTime dateTime(DateTimeString dts);
}
