package org.nrg.dicom.dicomedit.defaultDateTimeShifter;

import java.time.Month;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MidPointDateTimeFactory implements OffsetDateTimeFactory {
    private static final String zoneOffsetRegex = "[+-]?(\\d{2})(\\d{2})";
    private static final Pattern zoneOffsetPattern = Pattern.compile( zoneOffsetRegex);

    /**
     * Set the year if present, otherwise mid-year of 1900. 1900-07-01 00:00:00
     */
    @Override
    public OffsetDateTime dateTime( DateTimeString dts) {
        int year = 1900;
        if( dts.getYear() != null) {
            year = Integer.parseInt( dts.getYear());
        }
        return dateTime( year, dts);
    }

    private boolean isEven( int i) {
        return i % 2 == 0;
    }

    /**
     * Set the month if present, otherwise set time to the middle of the year: July 1, midnight.
     */
    private OffsetDateTime dateTime( int year, DateTimeString dts) {
        int month = 0;
        if( dts.getMonth() != null) {
            month = Integer.parseInt( dts.getMonth());
        }
        else {
            month = Month.JULY.getValue();
        }
        return dateTime( year,month, dts);
    }

    /**
     * Set the day if present, otherwise, if month is present, set day to the middle of the month. yyyy mm
     */
    private OffsetDateTime dateTime( int year, int month, DateTimeString dts) {
        int day = 1;
        if( dts.getDay() != null) {
            day = Integer.parseInt( dts.getDay());
        }
        else if( dts.getMonth() != null){
            int daysInMonth = YearMonth.of( year, month).lengthOfMonth();
            day = (daysInMonth / 2) + 1;
        }
        return dateTime( year, month, day, dts);
    }

    /**
     * Set the hour if present, otherwise, if day is present, set hour to the middle of the day.
     */
    private OffsetDateTime dateTime( int year, int month, int day, DateTimeString dts) {
        int hour = 0;
        if( dts.getHour() != null) {
            hour = Integer.parseInt( dts.getHour());
        }
        else if( dts.getDay() != null) {
            hour = 12;
        }
        else if( dts.getMonth() != null) {
            int daysInMonth = YearMonth.of( year, month).lengthOfMonth();
            hour = isEven( daysInMonth)? 0: 12;
        }
        return dateTime( year, month, day, hour, dts);
    }

    /**
     * Set the minute if present, otherwise, if hour is present, set time to half-passed the hour.
     */
    private OffsetDateTime dateTime( int year, int month, int day, int hour, DateTimeString dts) {
        int minutes = 0;
        if( dts.getMinute() != null) {
            minutes = Integer.parseInt( dts.getMinute());
        }
        else if( dts.getHour() != null) {
            minutes = 30;
        }
        return dateTime( year, month, day, hour, minutes, dts);
    }

    /**
     * Set the seconds if present, otherwise, if minutes is present, set seconds to mid-minute.
     */
    private OffsetDateTime dateTime( int year, int month, int day, int hour, int minute, DateTimeString dts) {
        int seconds = 0;
        if( dts.getSeconds() != null) {
            seconds = Integer.parseInt( dts.getSeconds());
        }
        else if( dts.getMinute() != null) {
            seconds = 30;
        }
        return dateTime( year, month, day, hour, minute, seconds, dts);
    }

    /**
     * Set the fractional seconds.
     * Not using this in OffsetDateTime in favor of just passing the original fractional-seconds string field through.
     */
    private OffsetDateTime dateTime( int year, int month, int day, int hour, int minute, int seconds, DateTimeString dts) {
        // Not tracking fractional seconds in OffsetDateTime
        int fractionalSeconds = 0;
        return dateTime( year, month, day, hour, minute, seconds, fractionalSeconds, dts);
    }

    /**
     * Set the zoneOffset.
     * This is needed to create the OffsetDateTime object but the ZoneOffset is not used in favor of just passing
     * the original zone-offset field through.
     */
    private OffsetDateTime dateTime( int year, int month, int day, int hour, int minute, int seconds, int fractionalSeconds, DateTimeString dts) {
        ZoneOffset timeZoneOffset;
        if( dts.getTzOffset() != null) {
            Matcher m = zoneOffsetPattern.matcher( dts.getTzOffset());
            timeZoneOffset = (m.matches())? ZoneOffset.ofHoursMinutes( Integer.parseInt( m.group(1)), Integer.parseInt( m.group(2))): ZoneOffset.ofHours(0);
        } else {
            timeZoneOffset = ZoneOffset.ofHours( 0);
        }
        return dateTime( year, month, day, hour, minute, seconds, fractionalSeconds, timeZoneOffset);
    }

    private OffsetDateTime dateTime( int year, int month, int day, int hour, int minute, int seconds, int fractionalSeconds, ZoneOffset tzOffset) {
        return OffsetDateTime.of( year, month, day, hour, minute, seconds, fractionalSeconds, tzOffset);
    }
}
