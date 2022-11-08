package org.nrg.dicom.dicomedit.defaultDateTimeShifter;

import org.apache.commons.lang3.StringUtils;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DateTimeStringFactory {
    private static final String dateTimeRegex = "(\\d{4})(\\d{2})?(\\d{2})?(\\d{2})?(\\d{2})?(\\d{2})?(\\.\\d{1,6})?([+-]\\d{4})?";
    private static final Pattern dateTimePattern = Pattern.compile( dateTimeRegex);

    public static Optional<DateTimeString> fromString(String dateTimeString) {
        if(StringUtils.isNotEmpty( dateTimeString)) {
            Matcher m = dateTimePattern.matcher( dateTimeString);
            if( m.matches()) {
                return Optional.of( DateTimeString.builder()
                        .year( m.group(1))
                        .month( m.group(2))
                        .day( m.group(3))
                        .hour( m.group(4))
                        .minute( m.group(5))
                        .seconds( m.group(6))
                        // This includes the decimal point.
                        .fractionalSeconds( (m.group(7) != null) ? m.group(7) : "")
                        .tzOffset( (m.group(8) != null) ? m.group(8) : "")
                        .build());
            }
        }
        return Optional.empty();
    }
}
