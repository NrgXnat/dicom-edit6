/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.FormatFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;


import org.nrg.dicom.mizer.variables.Value;

import java.text.MessageFormat;
import java.util.List;

/**
 * Created by drm on 4/24/16.
 */
public class FormatScriptFunction extends ScriptFunction {

    public FormatScriptFunction() {
        super("format", ScriptFunction.DEFAULT_NAMESPACE,"Usage: ", "Description: ");
    }

    @Override
    public Value execute(List<Value> values) {
        Value value = null;

        try {
            if (values.size() > 0) {
                String pattern = values.get(0).asString();
                Object[] objects = values.subList(1, values.size()).toArray();
                StringBuffer sb = new StringBuffer();

                MessageFormat messageFormat = new MessageFormat( pattern);
                sb = messageFormat.format(objects, sb, null);
                value = new Value(sb.toString());
            }
        }
        catch( IllegalArgumentException e) {
            StringBuffer msg = new StringBuffer();
            msg.append("Error executing function " + getName());
            msg.append("\nArguments: ");
            for( Value v: values) {
                msg.append(" " + v.toString() + ",");
            }
            if( msg.lastIndexOf(",") == msg.length()-1) {
                msg.deleteCharAt(msg.length() - 1);
            }
            msg.append("\n" + getUsage());
        }

        return value;
    }
}
