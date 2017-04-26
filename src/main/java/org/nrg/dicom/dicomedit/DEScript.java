package org.nrg.dicom.dicomedit;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Model of DicomEdit script.
 *
 * It has properties that should be encapsulated, like version.
 * Currently stored as a list of String statements.
 *
 */
public class DEScript extends AnonScriptAbstractBase {
    private ParseTree tree;
    private Set<Integer> referencedTags;
    private Set<String> variableNames;
    private Set<String> externalVariableNames;

    private final Logger logger = LoggerFactory.getLogger(DEScript.class);

    public DEScript(String scriptAsString) throws AnonException {
        this( new StringReader( scriptAsString));
    }

    public DEScript(InputStream is) throws AnonException {
        this( new InputStreamReader(is));
    }

    public DEScript( Reader r) throws AnonException {
        super( r);
        tree = createParseTree();
        referencedTags = null;
    }

    /**
     * Parse the version string out of the script file.
     *
     * Assumes the script file contains a line with format 'version "some-string"'. The version string is some-string
     * with the double-quotes removed.
     *
     * @return the version string or the empty string if it is not found.
     */
    @Override
    protected String parseVersionString() {
        String versionString = "";
        for( String statement: statements) {
            if( statement.startsWith("version")) {
                String[] tokens = statement.split("\\s");
                versionString = tokens[1];
                versionString = versionString.replaceAll("\"", "");
                break;
            }
        }
        return versionString;
    }

    @Override
    public Set<Integer> getReferencedTags() {
        if( referencedTags == null) {
            DiscoverReferencedTagsTreeVisitor visitor = new DiscoverReferencedTagsTreeVisitor();
            visitor.visit( tree);
            referencedTags = visitor.getReferenedTags();
        }
        return referencedTags;
    }

    @Override
    public Set<String> getVariableNames() {
        if( variableNames == null) {
            DiscoverVariablesTreeVisitor visitor = new DiscoverVariablesTreeVisitor();
            visitor.visit( tree);
            variableNames = visitor.getVariables();
            externalVariableNames = visitor.getExternalVariables();
        }
        return variableNames;
    }

    @Override
    public Set<String> getExternalVariableNames() {
        if( externalVariableNames == null) {
            DiscoverVariablesTreeVisitor visitor = new DiscoverVariablesTreeVisitor();
            visitor.visit( tree);
            variableNames = visitor.getVariables();
            externalVariableNames = visitor.getExternalVariables();
        }
        return externalVariableNames;
    }

    public ParseTree getParseTree() {
        return tree;
    }

    protected ParseTree createParseTree() throws AnonException {
        DE6Lexer lexer;

        logger.debug("Parsing DE6 script syntax.");
        ANTLRInputStream ais = null;
        try (InputStream in = this.getInputStream()){
            ais = new ANTLRInputStream(in);
            lexer = new DE6Lexer(ais);
        }
        catch( IOException e) {
            throw new AnonException( "Failed creating DE6Lexer.", e);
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

        tree = parser.script();
        logger.debug("DE6-syntax parse successful.");
        return tree;
    }
}
