package edu.wustl.mir.nrg.functions;

import edu.wustl.mir.nrg.Value;

import java.text.MessageFormat;
import java.util.List;

/**
 * Created by drm on 4/24/16.
 */
public class LowercaseFunction implements Function {

    @Override
    public String getName() {
        return "lowercase";
    }

    @Override
    public String getUsage() { return "Usage";}

    @Override
    public Value execute(List<Value> values) {

        return new Value( values.get(0).asString().toLowerCase());
    }
}