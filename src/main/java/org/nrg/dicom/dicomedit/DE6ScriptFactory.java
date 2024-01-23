package org.nrg.dicom.dicomedit;

import org.nrg.dicom.mizer.exceptions.MizerException;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Create DE6Scripts.
 *
 * Provides a place to extend the DE6 language by providing hooks for pre-processing of script files.
 *
 * Additional statements can be added to DE6Scripts that are preprocessing directives. These directives are parsed and acted
 * upon here. The directives are removed before the script is generated because the directives are not part of
 * the DE6 language.
 *
 * The factory delegates to a list of ScriptDirectiveProcessor to process the script in list order. No processors are
 * handled by default.
 *
 */
public class DE6ScriptFactory {
    private final List<ScriptDirectiveProcessor> _processors;

    public DE6ScriptFactory() {
        _processors = new ArrayList<>();
        _processors.add( new ScriptProcessorRemoveEscNewline());
        _processors.add( new ScriptProcessorRemoveEndLineComments());
    }

    public DE6Script create() {
        return new DE6Script();
    }

    public DE6Script create(final String script) throws MizerException {
        return create( new StringReader(script));
    }

    public DE6Script create( final InputStream in) throws MizerException {
        return create( new InputStreamReader( in));
    }

    public DE6Script create( Reader reader) throws MizerException {
        try (BufferedReader br = new BufferedReader(reader)) {
            return create( readLines( br));
        } catch (IOException e) {
            throw new MizerException(e);
        }
    }

    public DE6Script create(final List<String> statements) throws MizerException {
        return new DE6Script( process( statements));
    }

    public DE6Script create(final List<String> statements, final LookupTable lookupTable) throws MizerException {
        return new DE6Script( process( statements), lookupTable);
    }

    public DE6Script create(final InputStream input, InputStream lookupTableStream) throws MizerException {
        try {
            return create( readLines( input), new LookupTable( new InputStreamReader( lookupTableStream)));
        } catch (IOException e) {
            throw new MizerException(e);
        }
    }

    public DE6Script create(final Reader scriptReader, final Reader lookupTableReader) throws MizerException {
        try {
            return new DE6Script( process( readLines( scriptReader)), new LookupTable( lookupTableReader));
        } catch (IOException e) {
            throw new MizerException(e);
        }
    }

    protected List<String> readLines(InputStream is) throws IOException {
        return readLines( new InputStreamReader( is));
    }

    protected List<String> readLines(Reader reader) throws IOException {
        try (BufferedReader br = new BufferedReader(reader)) {
            return br.lines().collect(Collectors.toList());
        }
    }

    protected List<String> process( List<String> statements) throws MizerException {
        List<String> lines = statements;
        for( ScriptDirectiveProcessor processor: _processors) {
            lines = processor.process( lines);
        }
        return lines;
    }

    public List<ScriptDirectiveProcessor> getProcessors() {
        return _processors;
    }

    public void appendProcessor( ScriptDirectiveProcessor processor) { _processors.add( processor); }

}
