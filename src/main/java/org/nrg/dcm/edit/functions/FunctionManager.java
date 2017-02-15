/*
 * DicomEdit: org.nrg.dcm.edit.functions.FunctionManager
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dcm.edit.functions;

import org.nrg.dcm.edit.ScriptEvaluationException;
import org.nrg.dcm.edit.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by drm on 4/20/16.
 */
public class FunctionManager {
    private final Logger logger = LoggerFactory.getLogger(FunctionManager.class);
    private static FunctionManager functionManager;
    private static Map<String,ScriptFunction> functions;

    private FunctionManager() {
        functions = new HashMap<>();
        functionManager = this;

        add( new ConcatenateScriptFunction());
        add( new FormatScriptFunction());
        add( new LowercaseScriptFunction());
        add( new UppercaseScriptFunction());
        add( new SubstringScriptFunction());
        add( new ReplaceScriptFunction());
        add( new HashUIDScriptFunction());
        add( new NewUIDScriptFunction());
        add( new GetURLScriptFunction());
    }

    public void add( ScriptFunction f) {
        String fName = f.getName().toLowerCase();
        if( functions.containsKey( fName)) {
            logger.warn( "Function with name " + fName + " already exists.");
        }
        else {
            logger.debug( "Registering function " + fName);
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

        ScriptFunction scriptFunction = functions.get(functionName.toLowerCase());

        if( scriptFunction == null) {
            logger.error( "Failed to find function: " + functionName);
//            function = new DefaultFunction();
//            return Value.VOID;
            throw new ScriptEvaluationException("Failed to find function: " + functionName);
        }
        return scriptFunction.execute( args);
    }
}
