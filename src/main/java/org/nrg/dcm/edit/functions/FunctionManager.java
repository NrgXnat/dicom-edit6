package org.nrg.dcm.edit.functions;

import org.nrg.dcm.edit.ScriptEvaluationException;
import org.nrg.dcm.edit.Value;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by drm on 4/20/16.
 */
public class FunctionManager {
    private static FunctionManager functionManager;
    private static Map<String,Function> functions;

    private FunctionManager() {
        functions = new HashMap<>();
        functionManager = this;

        add( new ConcatenateFunction());
        add( new FormatFunction());
        add( new LowercaseFunction());
        add( new UppercaseFunction());
        add( new SubstringFunction());
        add( new ReplaceFunction());
        add( new HashUIDFunction());
        add( new NewUIDFunction());
        add( new GetURLFunction());
    }

    public void add( Function f) {
        String fName = f.getName().toLowerCase();
        if( functions.containsKey( fName)) {
            System.out.println( "Function with name " + fName + " already exists.");
        }
        else {
            System.out.println( "Registering function " + fName);
            functions.put(fName, f);
        }
    }

    public static FunctionManager getInstance() {
        if( functionManager == null) {
            functionManager = new FunctionManager();
        }
        return functionManager;
    }

    public Value execute(String functionName, List<Value> args) throws ScriptEvaluationException {

        Function function = functions.get(functionName.toLowerCase());

        if( function == null) {
            System.out.println( "Failed to find function: " + functionName);
//            function = new DefaultFunction();
//            return Value.VOID;
            throw new ScriptEvaluationException("Failed to find function: " + functionName);
        }
        return function.execute( args);
    }
}
