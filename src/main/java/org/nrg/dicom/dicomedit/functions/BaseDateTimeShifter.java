package org.nrg.dicom.dicomedit.functions;

import org.apache.commons.lang3.StringUtils;

import javax.annotation.Nullable;
import java.util.Calendar;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BaseDateTimeShifter implements DateTimeShifter {
    private Calendar calendar;
    private String year, month, day, hour, minutes, seconds, fractionalSeconds, tzOffset;

    private static String regex = "(\\d{4})(\\d{2})?(\\d{2})?(\\d{2})?(\\d{2})?(\\d{2})?(\\.\\d{1,6})?([+-]\\d{4})?";
    private static Pattern pattern = Pattern.compile( regex);

    /**
     * parseDateTimeString
     *
     * Missing precision is filled in with the earliest time in the field. For example,
     * "2022" becomes "20220101000000", midnight on January 1.
     * Fractional seconds and time-zone offset are not applied.
     * This sets the exact time from which shifts are computed. For example,
     * shifting '2022' forward 3 days results in '2022'. Shifting '2022' back 3 days results in '2021'.
     *
     * @param dateTimeString the DICOM DT formatted string
     * @return true if success parsing.
     */
    private boolean parseDateTimeString( @Nullable String dateTimeString) {
        boolean isParsed = false;
        if(StringUtils.isNotEmpty( dateTimeString)) {
            Matcher m = pattern.matcher( dateTimeString);
            if( m.matches()) {
                calendar = Calendar.getInstance();
                year = m.group(1);
                int i = (year != null) ? Integer.parseInt(year) : 0;
                calendar.set(Calendar.YEAR, i);
                month = m.group(2);
                i = (month != null) ? Integer.parseInt(month) : Calendar.JANUARY;
                calendar.set(Calendar.MONTH, i);
                day = m.group(3);
                i = (day != null) ? Integer.parseInt(day) : 1;
                calendar.set(Calendar.DAY_OF_MONTH, i);
                hour = m.group(4);
                i = (hour != null) ? Integer.parseInt(hour) : 0;
                calendar.set(Calendar.HOUR_OF_DAY, i);
                minutes = m.group(5);
                i = (minutes != null) ? Integer.parseInt(minutes) : 0;
                calendar.set(Calendar.MINUTE, i);
                seconds = m.group(6);
                i = (seconds != null) ? Integer.parseInt(seconds) : 0;
                calendar.set(Calendar.SECOND, i);
                // This includes the decimal point.
                fractionalSeconds = (m.group(7) != null) ? m.group(7) : "";
                tzOffset = (m.group(8) != null) ? m.group(8) : "";

                isParsed = true;
            }
        }
        return isParsed;
    }

    /**
     * formatDateTimeString
     *
     * The output is in the same precision as the input parsed with parseDateTimeString.
     * The optional time-zone offset field is passed through.
     *
     * @return DICOM DT formatted string.
     */
    private String formatDateTimeString() {
        StringBuilder sb = new StringBuilder();
        if( year != null) {
            sb.append( String.format("%04d", calendar.get(Calendar.YEAR)));
            if( month != null) {
                sb.append( String.format("%02d", calendar.get(Calendar.MONTH)));
                if( day != null) {
                    sb.append( String.format("%02d", calendar.get(Calendar.DAY_OF_MONTH)));
                    if( hour != null) {
                        sb.append( String.format("%02d", calendar.get(Calendar.HOUR_OF_DAY)));
                        if( minutes != null) {
                            sb.append( String.format("%02d", calendar.get(Calendar.MINUTE)));
                            if( seconds != null) {
                                sb.append( String.format("%02d", calendar.get(Calendar.SECOND)));
                                if( fractionalSeconds != null) {
                                    sb.append( fractionalSeconds);
                                }
                            }
                        }
                    }
                }
            }
            if( tzOffset != null) {
                sb.append( tzOffset);
            }
        }
        return sb.toString();
    }

    /**
     * shiftBySeconds
     *
     * Missing precision in the input is filled in with the earliest time in the missing field. For example,
     * '20222' becomes '20220101000000'. Shifts are applied to this dateTime.
     * The output has the same precision as the input.
     * The optional time-zone offset field is not considered in shifts but is carried through if present.
     *
     * @param dateTimeString DICOM DT formatted string
     * @param shiftInSeconds the number of seconds of shift
     * @return DICOM DT formatted string with shifted dateTime.
     */
    @Override
    public String shiftBySeconds( String dateTimeString, int shiftInSeconds) {
        if( parseDateTimeString( dateTimeString)) {
            calendar.add( Calendar.SECOND, shiftInSeconds);
            return formatDateTimeString();
        } else {
            throw new IllegalArgumentException( String.format("Failed to parse DateTime String: '%s'", dateTimeString));
        }
    }
}
