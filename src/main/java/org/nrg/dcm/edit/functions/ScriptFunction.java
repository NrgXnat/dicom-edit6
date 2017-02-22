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
import org.nrg.dcm.edit.annotation.DicomEditFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.Inherited;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Properties;

/**
 * Base class for all script functions
 */
@DicomEditFunction(value="myvalue",name="foo")
abstract public class ScriptFunction {
    private String name;
    private String usage;

    private final Logger logger = LoggerFactory.getLogger(ScriptFunction.class);

    public ScriptFunction(String name, String usage) {
        this.name = name;
        this.usage = usage;
    }

    public ScriptFunction(Properties properties) {
        name = properties.getProperty("name");
        if( name == null) {
            String msg = "Failed to create ScriptFunction. Required property \'name\' is missing.";
            logger.error(msg);
            throw new IllegalArgumentException(msg);
        }
        usage = properties.getProperty("name");
        if( usage == null) {
            String msg = "Failed to create ScriptFunction. Required property \'usage\' is missing.";
            logger.error(msg);
            throw new IllegalArgumentException(msg);
        }
    }

    static public ScriptFunction createInstance( Properties properties) throws ClassNotFoundException, NoSuchMethodException, IllegalAccessException, InvocationTargetException, InstantiationException {
        String fqn = properties.getProperty("fqn");
        Class functionClass = Class.forName(fqn);
        Constructor constructor = functionClass.getConstructor(Properties.class);
        ScriptFunction function = (ScriptFunction) constructor.newInstance(properties);
        return function;
    }

    public String getName() { return name;}

    public String getUsage() { return usage;}

    abstract public Value execute( List<Value> args) throws ScriptEvaluationException;
}