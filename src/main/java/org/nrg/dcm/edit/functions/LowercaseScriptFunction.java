/*
 * DicomEdit: org.nrg.dcm.edit.functions.LowercaseFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dcm.edit.functions;

import org.nrg.dcm.edit.ScriptEvaluationException;
import org.nrg.dcm.edit.Value;

import java.text.MessageFormat;
import java.util.List;

/**
 * Created by drm on 4/24/16.
 */
public class LowercaseScriptFunction extends ScriptFunction {

    public LowercaseScriptFunction() {
        super("lowercase", ScriptFunction.DEFAULT_NAMESPACE,"Usage: ", "Description: ");
    }

    @Override
    public Value execute(List<Value> values) throws ScriptEvaluationException {

        if( values.size() == 1 ) {
            return new Value(values.get(0).asString().toLowerCase());
        }
        else {
            String msg = MessageFormat.format("Illegal number of arguments in script function 'lowwercase'. Expect 1, has {0}", values.size());
            throw new ScriptEvaluationException( msg);
        }
    }
}
