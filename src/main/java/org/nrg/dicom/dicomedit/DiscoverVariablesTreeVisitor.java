/*
 * DicomEdit: DiscoverVariablesTreeVisitor
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

import org.nrg.dicom.mizer.variables.Variable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

/**
 * Walk the parse tree and discover all referenced variables.
 *
 * Establishes a list of all defined variables.
 * Establishes a list of all variables that are referred to in the script but whose value is not set by the script. These
 * values must be passed in from an external source.
 *
 */
public class DiscoverVariablesTreeVisitor extends DE6ParserBaseVisitor<Void> {

    private Set<String> variables = new HashSet<>();
    private Set<String> externalVariables = new HashSet<>();

    private static final Logger logger = LoggerFactory.getLogger(DiscoverVariablesTreeVisitor.class);

    public Set<String> getVariables() {
        return variables;
    }

    public Set<String> getExternalVariables() {
        return externalVariables;
    }

    @Override
    public Void visitInitialization(DE6Parser.InitializationContext ctx) {
        logger.debug("Encountered initialization: " + ctx.getText());
        String id = ctx.ID().getText();
        visit(ctx.getChild(2));
        logger.debug(String.format("Set variable: name= %s", id));
        variables.add(id);
        return null;
    }

    @Override
    public Void visitIdTerm(DE6Parser.IdTermContext ctx)  {
        logger.debug("Encountered idTerm.");
        String id = ctx.variable().getText();
        if( ! variables.contains(id)) {
            Variable var = new ScriptReferencedVariable(id);
            externalVariables.add(id);
            variables.add(id);
        }
        return null;
    }

}
