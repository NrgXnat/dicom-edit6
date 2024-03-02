package org.nrg.dicom.dicomedit;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.scripts.AbstractMizerScript;
import org.nrg.dicom.mizer.variables.Variable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.text.MessageFormat;
import java.util.List;
import java.util.Map;

/**
 * Model of DicomEdit version 6 script.
 *
 * Currently stored as a list of String statements.
 *
 * Uses the DE6Lexer and DE6Parser to create ParseTree of a script and used repeatedly by
 * a {@link RestrictedScriptApplicator}
 */
public class DE6Script extends AbstractMizerScript {

    private static final Logger logger = LoggerFactory.getLogger(DE6Script.class);
    private final ParseTree _tree;
    private final LookupTable _lookupTable;

    public DE6Script() {
        _tree = null;
        _lookupTable = new LookupTable();
    }

    public DE6Script(final String script) throws MizerException {
        this(new StringReader(script));
    }

    public DE6Script(final InputStream input) throws MizerException {
        this(new InputStreamReader(input));
    }

    public DE6Script(final InputStream input, InputStream lookupTableStream) throws MizerException {
        this(new InputStreamReader(input), new InputStreamReader( lookupTableStream));
    }

    public DE6Script(final Reader reader) throws MizerException {
        super(reader);
        _tree = createParseTree();
        _lookupTable = new LookupTable();
    }

    public DE6Script(final Reader scriptReader, final Reader lookupTableReader) throws MizerException {
        super( scriptReader);
        _tree = createParseTree();
        try {
            _lookupTable = new LookupTable( lookupTableReader);
        } catch (IOException e) {
            throw new MizerException(e);
        }
    }

    public DE6Script(final List<String> statements) throws MizerException {
        super(statements);
        _tree = createParseTree();
        _lookupTable = new LookupTable();
    }

    public DE6Script(final List<String> statements, final LookupTable lookupTable) throws MizerException {
        super(statements);
        _tree = createParseTree();
        _lookupTable = lookupTable;
    }

    protected ParseTree getParseTree() {
        return _tree;
    }

    public LookupTable getLookupTable() {
        return _lookupTable;
    }

    @Override
    protected void initialize() {
        final DiscoverVariablesTreeVisitor variablesTreeVisitor = new DiscoverVariablesTreeVisitor();
        variablesTreeVisitor.visit(_tree);
        final DiscoverReferencedTagsTreeVisitor tagsTreeVisitor = new DiscoverReferencedTagsTreeVisitor();
        tagsTreeVisitor.visit(_tree);
        final Map<String, Variable> externalVariables = variablesTreeVisitor.getExternalVariables();

        setEntities(variablesTreeVisitor.getVariables(), variablesTreeVisitor.getExternalVariables(), tagsTreeVisitor.getReferenedTags());
    }

    protected ParseTree createParseTree() throws MizerException {
        logger.debug("Parsing DE6 script syntax.");
        try (final InputStream input = getInputStream()) {
            return new DE6Parser(new CommonTokenStream(new DE6Lexer(new ANTLRInputStream(input)))) {{
                addErrorListener(new BaseErrorListener() {
                    @Override
                    public void syntaxError(final Recognizer<?, ?> recognizer,
                                            final Object offendingSymbol,
                                            final int line,
                                            final int position,
                                            final String message,
                                            final RecognitionException e) {
                        final String errorMessage = MessageFormat.format("Failed to parse at {0}:{1} due to {2}", line, position, message);
                        logger.error(errorMessage, e);
                        throw new IllegalStateException(errorMessage, e);
                    }
                });
            }}.script();
        } catch (Exception e) {
            throw new MizerException("Failed creating DE6Lexer.", e);
        }
    }
}