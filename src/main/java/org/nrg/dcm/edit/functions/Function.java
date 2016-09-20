/*
 * DicomEdit: org.nrg.dcm.edit.functions.Function
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dcm.edit.functions;

import org.nrg.dcm.edit.ScriptEvaluationException;
import org.nrg.dcm.edit.Value;

import java.util.List;

/**
 * Created by drm on 4/20/16.
 */
public interface Function {

    String getName();

    String getUsage();

    Value execute( List<Value> args) throws ScriptEvaluationException;
}
