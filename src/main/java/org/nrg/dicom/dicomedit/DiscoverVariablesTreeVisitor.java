/*
 * DicomEdit: DiscoverVariablesTreeVisitor
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Walk the parse tree and discover all referenced variables.
 *
 * Establishes a list of all defined variables.
 * Establishes a list of all variables that are referred to in the script but whose value is not set by the script. These
 * values must be passed in from an external source.
 *
 */
public class DiscoverVariablesTreeVisitor extends DE6ParserBaseVisitor<Void> {

    private List<String> variables = new ArrayList<>();
    private List<String> externalVariables = new ArrayList<>();

    private static final Logger logger = LoggerFactory.getLogger(DiscoverVariablesTreeVisitor.class);

    public List<String> getVariables() {
        return variables;
    }

    public List<String> getExternalVariables() {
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
            Variable var = new ScriptReferencedVariable( id);
            externalVariables.add(id);
            variables.add(id);
        }
        return null;
    }

}
