package edu.wustl.mir.nrg.functions;

import edu.wustl.mir.nrg.Value;

import java.util.List;

/**
 * Created by drm on 4/20/16.
 */
public class HashFunction implements Function {

    @Override
    public String getName() {
        return "hash";
    }

    @Override
    public String getUsage() {
        return "Usage";
    }

    @Override
    public Value execute(List<Value> args) {
        return null;
    }
}
