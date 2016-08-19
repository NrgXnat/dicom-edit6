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
