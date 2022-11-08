package org.nrg.dicom.dicomedit.defaultDateTimeShifter;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class DateTimeString {
    private String year;
    private String month;
    private String day;
    private String hour;
    private String minute;
    private String seconds;
    private String fractionalSeconds;
    private String tzOffset;
}
