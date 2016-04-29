package edu.wustl.mir.nrg.functions;

import edu.wustl.mir.nrg.ScriptEvaluationException;
import edu.wustl.mir.nrg.Value;

import java.util.List;

/**
 * Created by drm on 4/20/16.
 */
public interface Function {

    String getName();

    String getUsage();

    Value execute( List<Value> args) throws ScriptEvaluationException;
}
