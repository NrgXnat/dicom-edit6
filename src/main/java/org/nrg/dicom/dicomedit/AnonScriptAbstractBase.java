package org.nrg.dicom.dicomedit;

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

    public AnonScriptAbstractBase(List<String> statements) throws AnonException {
        this.statements = statements;
    }

    public AnonScriptAbstractBase( Reader r) throws AnonException {
        try {
            this.statements = readScript(r);
        }
        catch( IOException e) {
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
     * Convert the list of script statements, provided by the {@link Reader}, into a List of Strings.
     * @param r {@link Reader} to script
     * @return List of Strings containing script statements.
     * @throws IOException if shit hits the fan.
     */
    protected List<String> readScript( Reader r) throws IOException {
        BufferedReader br = new BufferedReader(r);
        List<String> lines = new ArrayList<>();
        String line;
        while ((line = br.readLine()) != null) {
            lines.add(line);
        }
        return lines;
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
