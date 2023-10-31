package org.nrg.dicom.dicomedit.defaultDateTimeShifter;

import org.apache.commons.lang3.StringUtils;
import org.nrg.dicom.dicomedit.DateTimeShifter;
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationRuntimeException;

import javax.annotation.Nullable;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

public class DefaultDateTimeShifter implements DateTimeShifter {

    private final DateTimeString dateTimeString;
    private final OffsetDateTime offsetDateTime;
    private final MidPointDateTimeFactory midPointDateTimeFactory;
    private static final DateTimeFormatter fracFormatter = new DateTimeFormatterBuilder()
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 6, true)
            .toFormatter();
    private static final DateTimeFormatter tzFormatter = new DateTimeFormatterBuilder()
            .appendPattern("x")
            .toFormatter();
    // This is a DateTimeFormatter for DICOM DT VR format. It is not used but is left here for possible future use.
    private static final DateTimeFormatter dtFormatter = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.YEAR, 4)
            .appendPattern( "[MM[dd[HH[mm[ss]]]]]")
            .appendOptional( fracFormatter)
            .appendOptional( tzFormatter)
            .toFormatter();

    /**
     * DefaultDateTimeShifter
     *
     * Missing precision is filled in with the midpoint in the missing fields' range.
     * Fractional seconds and time-zone offset are not applied.
     * This sets the exact time from which shifts are computed.
     *
     * OffsetDateTime is far superior to Calendar for computing time shifts.
     *
     * @param dateTimeAsString the DICOM DT formatted string
     */
    public DefaultDateTimeShifter( @Nullable String dateTimeAsString ) {
        this.midPointDateTimeFactory = new MidPointDateTimeFactory();
        this.dateTimeString = DateTimeStringFactory.fromString( dateTimeAsString)
                .orElseThrow( () -> new ScriptEvaluationRuntimeException( String.format( "Failed to parse DICOM dateTime string '%s'", dateTimeAsString)));
        this.offsetDateTime = midPointDateTimeFactory.dateTime( dateTimeString);
    }

    /**
     * formatDateTimeString
     *
     * The output is in the same precision as the input parsed with parseDateTimeString.
     * The optional time-zone offset field is passed through.
     *
     * @return DICOM DT formatted string.
     */
    private String formatDateTimeString( OffsetDateTime dateTime) {
        StringBuilder sb = new StringBuilder();
        if( dateTimeString.getYear() != null) {
            sb.append( String.format("%04d", dateTime.getYear()));
            if( dateTimeString.getMonth() != null) {
                sb.append( String.format("%02d", dateTime.getMonthValue()));
                if( dateTimeString.getDay() != null) {
                    sb.append( String.format("%02d", dateTime.getDayOfMonth()));
                    if( dateTimeString.getHour() != null) {
                        sb.append( String.format("%02d", dateTime.getHour()));
                        if( dateTimeString.getMinute() != null) {
                            sb.append( String.format("%02d", dateTime.getMinute()));
                            if( dateTimeString.getSeconds() != null) {
                                sb.append( String.format("%02d", dateTime.getSecond()));
                                if( StringUtils.isNotEmpty( dateTimeString.getFractionalSeconds())) {
                                    sb.append( dateTimeString.getFractionalSeconds());
                                }
                            }
                        }
                    }
                }
            }
            if( StringUtils.isNotEmpty( dateTimeString.getTzOffset())) {
                sb.append( dateTimeString.getTzOffset());
            }
        }
        return sb.toString();
    }

    /**
     * shiftBySeconds
     *
     * Missing precision in the input is filled in with the time mid-range in the range of the missing fields.
     * For example,
     * '2022' becomes '20220701000000'.
     * '202207' becomes '20220716120000'
     * '202206' becomes '20220616000000'
     * Shifts are applied to this dateTime.
     * The output has the same precision as the input.
     * The optional time-zone offset field is not considered in shifts but is carried through if present.
     *
     * @param shiftInSeconds the number of seconds of shift
     * @return DICOM DT formatted string with shifted dateTime.
     */
    @Override
    public String shiftBySeconds( long shiftInSeconds) {
        return formatDateTimeString( offsetDateTime.plusSeconds( shiftInSeconds));
    }

    @Override
    public String shiftByDays( long shiftInDays) {
        return shift( shiftInDays, "days");
    }

    @Override
    public String shift(long increment, String incrementUnits) {
        switch (incrementUnits.toLowerCase()) {
            case "seconds":
                return formatDateTimeString( offsetDateTime.plusSeconds( increment));
            case "minutes":
                return formatDateTimeString( offsetDateTime.plusMinutes( increment));
            case "hours":
                return formatDateTimeString( offsetDateTime.plusHours( increment));
            case "days":
                return formatDateTimeString( offsetDateTime.plusDays( increment));
            case "months":
                return formatDateTimeString( offsetDateTime.plusMonths( increment));
            case "years":
                return formatDateTimeString( offsetDateTime.plusYears( increment));
            default:
                throw new ScriptEvaluationRuntimeException("Unknown units to shift DateTime: " + incrementUnits);
        }
    }

    @Override
    public String shift(Duration duration) {
        return formatDateTimeString( offsetDateTime.plus(duration));
    }
}
