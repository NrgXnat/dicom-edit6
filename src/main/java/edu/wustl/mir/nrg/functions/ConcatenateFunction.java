package edu.wustl.mir.nrg.functions;

import edu.wustl.mir.nrg.Value;

import java.util.List;

/**
 * Created by drm on 4/20/16.
 */
public class ConcatenateFunction implements Function {

    static String FUNCTION_NAME = "concatenate";

    public String getName() {
        return FUNCTION_NAME;
    }

    @Override
    public String getUsage() {
        return "Usage";
    }

    public Value execute(List<Value> args) {
        StringBuilder sb = new StringBuilder();
        for (Value arg : args) {
            sb.append(arg.asString());
        }

        return new Value( sb.toString());
    }

}
