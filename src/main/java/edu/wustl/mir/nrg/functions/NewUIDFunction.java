package edu.wustl.mir.nrg.functions;

import edu.wustl.mir.nrg.Value;
import org.dcm4che2.util.UIDUtils;

import java.util.List;

/**
 * Created by drm on 4/20/16.
 */
public class NewUIDFunction implements Function {

    @Override
    public String getName() {
        return "newUID";
    }

    @Override
    public String getUsage() {
        return "Usage";
    }

    @Override
    public Value execute(List<Value> args) {
        return new Value(UIDUtils.createUID());
    }
}
