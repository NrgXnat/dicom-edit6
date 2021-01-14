package org.nrg.dicom.dicomedit.functions;

import org.dcm4che2.util.DateUtils;

import java.util.Calendar;
import java.util.Date;

public interface DateTimeShifter {

    default String shiftDateTime( int increment, String dateTimeString) {
        String shiftedDTString;
        if( dateTimeString == null || dateTimeString.isEmpty()) {
            shiftedDTString = dateTimeString;
        }
        else {
            final Date date = DateUtils.parseDT(dateTimeString, false);
            Calendar c = Calendar.getInstance();
            c.setTime(date);
            c.add(Calendar.SECOND, increment);

            shiftedDTString = DateUtils.formatDT(c.getTime());
        }
        return shiftedDTString;
    }
}
