package org.nrg.dicom.dicomedit;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.List;
import java.util.Set;

/**
 * Model of DicomEdit version 6 script.
 *
 * Currently stored as a list of String statements.
 *
 * Uses the DE6Lexer and DE6Parser to create ParseTree of a script and used repeatedly by
 * a {@link ScriptApplicator}
 *
 */
public class DE6Script extends AnonScriptAbstractBase {
    private ParseTree tree;
    private Set<Integer> referencedTags;
    private Set<String> variableNames;
    private Set<String> externalVariableNames;

    private static final Logger logger = LoggerFactory.getLogger(DE6Script.class);

    public DE6Script(String scriptAsString) throws AnonException {
        this( new StringReader( scriptAsString));
    }

    public DE6Script(InputStream is) throws AnonException {
        this( new InputStreamReader(is));
    }

    public DE6Script(Reader r) throws AnonException {
        super( r);
        tree = createParseTree();
        referencedTags = null;
    }

    public DE6Script(List<String> statements) throws AnonException {
        super( statements);
        tree = createParseTree();
        referencedTags = null;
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