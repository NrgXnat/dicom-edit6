package org.nrg.dicom.dicomedit;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Model of DicomEdit script.
 *
 * It has properties that should be encapsulated, like version.
 * Currently stored as a list of String statements.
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

    public AnonScriptAbstractBase( Reader r) throws AnonException {
        try {
            this.statements = readScript(r);
        }
        catch( IOException e) {
            throw new AnonException(e);
        }
    }

    @Override
    public String getVersionString() {
        if( versionString == null) {
            versionString = parseVersionString();
        }
        return this.versionString;
    }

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
     * Parse the version string out of the script file.
     *
     * @return the version string or empty string if it is not found.
     */
    abstract protected String parseVersionString() ;

    @Override
    public InputStream getInputStream() throws UnsupportedEncodingException {
        return new ByteArrayInputStream( asString().getBytes("UTF-8"));
    }

    @Override
    public String asString() {
        StringBuilder sb = new StringBuilder();
        for( String s: statements) {
            sb.append(s).append("\n");
        }
        return sb.toString();
    }

}
