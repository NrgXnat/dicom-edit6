package org.nrg.dicom.dicomedit;

import com.google.common.io.CharStreams;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base implementation of AnonScript.
 *
 * This implementation stores the script as a list of String statements.
 *
 */
public abstract class AnonScriptAbstractBase implements AnonScript {
    protected final List<String> statements;
    private String versionString;

    public AnonScriptAbstractBase() {
        statements = new ArrayList<>();
        versionString = null;
    }

    public AnonScriptAbstractBase(String scriptAsString) throws AnonException {
        this( new StringReader( scriptAsString));
    }

    public AnonScriptAbstractBase(InputStream is) throws AnonException {
        this( new InputStreamReader(is));
    }

    public AnonScriptAbstractBase(final List<String> statements) throws AnonException {
        this.statements = statements;
    }

    public AnonScriptAbstractBase(final Reader reader) throws AnonException {
        try {
            this.statements = CharStreams.readLines(reader);
        } catch( IOException e) {
            throw new AnonException(e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getVersionString() {
        if( versionString == null) {
            versionString = parseVersionString(statements);
        }
        return this.versionString;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public InputStream getInputStream() throws UnsupportedEncodingException {
        return new ByteArrayInputStream( asString().getBytes("UTF-8"));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String asString() {
        StringBuilder sb = new StringBuilder();
        for( String s: statements) {
            sb.append(s).append("\n");
        }
        return sb.toString();
    }

    /**
     * Parse the version string out of the script file.
     *
     * This method is called on the List of string statements.
     * Assumes the script file contains a line with format 'version "some-string"'. The version string is some-string
     * with the double-quotes removed.
     *
     * @return the version string or the empty string if it is not found.
     */
    public static String parseVersionString(List<String> statements) {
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


}
