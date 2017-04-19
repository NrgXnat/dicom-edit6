/*
 * DicomEdit: ScriptApplicator
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectFactory;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * The entry point into the library.
 *
 * The applicator parses the script on creation. Dicom objects are modified by calling the applicator's apply methods.
 */
public class ScriptApplicator {
    private final Logger logger = LoggerFactory.getLogger(ScriptApplicator.class);
    private final DiscoverVariablesTreeVisitor variablesVisitor;
    private final DicomEditParseTreeVisitor visitor;
    private ParseTree                 tree;

    private static final List<String> versions = Arrays.asList( new String[] {"6.0", "6.1"});

    /**
     * Construct the applicator from the specified anon-script stream.
     *
     * @param in {@link InputStream} to anon-script.
     *
     * @throws IOException When an error occurs during an I/O operation.
     */
    public ScriptApplicator(InputStream in) throws IOException {

        DE6Lexer lexer;

        logger.info("Creating ScriptApplicator from stream.");
        try {
            ANTLRInputStream ais = new ANTLRInputStream(in);
            lexer = new DE6Lexer(ais);
        } finally {
            if (in != null) {
                in.close();
            }
        }

        TokenStream tokenStream = new CommonTokenStream(lexer);
        DE6Parser   parser      = new DE6Parser(tokenStream);
        parser.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine, String msg, RecognitionException e) {
                String s = "Failed to parse at line " + line + " due to " + msg;
                logger.error(s, e);
                throw new IllegalStateException(s, e);
            }
        });

        visitor = new DicomEditParseTreeVisitor();
        tree = parser.script();
        logger.info("Parse successful.");

        variablesVisitor = new DiscoverVariablesTreeVisitor();
        variablesVisitor.visit( tree);
    }

    /**
     * Apply this script to the specified DICOM object file.
     *
     * @param file {@link java.io.File}  The DICOM object file.
     *
     * @return {@link DicomObjectI} the modified DicomObject.
     *
     * @throws IOException When an error occurs during an I/O operation.
     */
    public DicomObjectI apply(File file) throws IOException {
        logger.info("Applying script to file: " + file);
        DicomObjectI dicomObject = DicomObjectFactory.newInstance(file);
        return apply(dicomObject);
    }

    /**
     * Apply this script to the specified DICOM object input stream.
     *
     * @param is {@link InputStream}  The DICOM object input stream.
     *
     * @return {@link DicomObjectI} the modified DicomObject.
     *
     * @throws IOException When an error occurs during an I/O operation.
     */
    public DicomObjectI apply(InputStream is) throws IOException {
        logger.debug("Applying script to stream.");
        DicomObjectI dicomObject = DicomObjectFactory.newInstance(is);
        return apply(dicomObject);
    }

    /**
     * Apply this script to the specified DICOM object.
     *
     * @param dicomObject The DICOM object.
     *
     * @return {@link DicomObjectI} the modified DicomObject.
     */
    public DicomObjectI apply(DicomObjectI dicomObject) {

        logger.trace("Applying script to Dicom object: " + dicomObject);
        visitor.setDicomObject(dicomObject);
        visitor.visit(tree);
        logger.trace("Edited Dicom object: " + dicomObject);
        return dicomObject;
    }

    public List<String> getVariableNames() {
        return variablesVisitor.getVariables();
    }

    public List<String> getExternalVariableNames() {
        return variablesVisitor.getExternalVariables();
    }

    /**
     * Return the {@link Variable} with the specified name.
     *
     * @param name The name of the variable.
     *
     * @return {@link Variable} the value of the named variable, null if it does not exist.
     */
    public Variable getVariable(String name) {
        return visitor.getVariable(name);
    }

    /**
     * Return the {@link Value} of the defined variable with the specified name.
     *
     * @param name The name of the variable.
     *
     * @return {@link Value} the value of the named variable, null if the variable is not defined.
     */
    public Value getValue(String name) {
        Variable variable = visitor.getVariable(name);
        return (variable == null) ? null : variable.getValue();
    }

    /**
     * Maximum tag value potentially required for or modified by this operation.
     *
     * Punt for now and assume everything up to Pixel Data is allowed.
     *
     * @return The value of the top tag.
     */
    public long getTopTag() {
        return 0x7FE00010 - 1;
    }

    /**
     * Apply the script to the provided dcm4che2 dicom object.
     *
     * This is for backwards compatibility with anonymize package.
     *
     * @param matchFile   TODO:  What is this? Ignored for now.
     * @param dicomObject The DICOM object to be processed.
     *
     * @throws IOException When an error occurs during an I/O operation.
     */
    public void apply(File matchFile, org.dcm4che2.data.DicomObject dicomObject) throws IOException {
        DicomObjectI de_dobj = DicomObjectFactory.newInstance( matchFile, dicomObject);
        apply(de_dobj);
    }

    /**
     * Return a map with variables.
     *
     * For compatibility with anonymize package which hardcodes use of dcm4che2.
     *
     * @return The variables for the script application.
     */
    public Map<String, Variable> getVariables() {
        return visitor.getVariables();
    }

    /**
     * Set a variable.
     *
     * TODO: will want a "Variable" version too?
     *
     * @param name  The name of the variable to set.
     * @param value The value to set for the variable.
     */
    public void setVariable(String name, String value) {
        visitor.setVariable(name, new Value(value));
    }

    /**
     * Return list of strings identifying DicomEdit script version supported.
     *
     * @return list of Dicom Edit script versions.
     */
    public List<String> getSupportedVersions() {
        return versions;
    }

}
