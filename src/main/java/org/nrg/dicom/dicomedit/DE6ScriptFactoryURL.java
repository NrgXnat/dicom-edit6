package org.nrg.dicom.dicomedit;

import com.google.common.io.CharStreams;
import org.nrg.anonscriptprovider.auth.ScriptResourceAuthority;
import org.nrg.anonscriptprovider.auth.impl.URLResource;
import org.nrg.anonscriptprovider.clients.XnatAnonScriptServiceClient;
import org.nrg.anonscriptprovider.clients.impl.DefaultXnatAnonScriptServiceClient;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.service.http.HttpClient;
import org.nrg.dicom.mizer.service.http.IHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Create DE6Scripts.
 *
 * Provides a place to extend the DE6 language by providing hooks for pre- and post-processing of script files.
 *
 * Additional statements can be added to DE6Scripts that are preprocessing directives. These directives are parsed and acted
 * upon here. The directives are removed before the script is generated because the directives are not part of
 * the DE6 language.
 *
 * The factory delegates to a ScriptPostProcessor to process the script after all preprocessing has finished. The
 * default ScriptPostProcessor does nothing.
 *
 * This factory recognizes the following directives:
 * Preprocess:
 * 1. include <url>. <url> is the locator of another script. Import directives are followed recursively. An error
 * is thrown if the includes have circular references. The script statements are followed sequentially. Import statements
 * are replaced with the content found at the specified URL.
 *
 * PostProcess:
 * default postprocessing (do nothing).
 *
 */
public class DE6ScriptFactoryURL extends DE6ScriptFactory {
    private final IHttpClient httpClient;
    private final XnatAnonScriptServiceClient xnatHttpClient;
    private final ScriptResourceAuthority resourceAuthority;
    private static final Logger logger = LoggerFactory.getLogger(DE6ScriptFactory.class);

    private static final String XNAT_SCRIPT_PROVIDER_URL_FORMAT = "https://%s/xapi/anonymize/scripts/%s/version/%s";

    public DE6ScriptFactoryURL(ScriptResourceAuthority scriptResourceAuthority) {
        this.httpClient = new HttpClient();
        this.xnatHttpClient = new DefaultXnatAnonScriptServiceClient();
        this.resourceAuthority = scriptResourceAuthority;
    }

    public DE6Script create( URL url) throws MizerException {
        try {
            if( resourceAuthority.isAuthorized( new URLResource( url))) {
                return create( process( readLines(url)));
            } else {
                throw new MizerException( String.format("The URL '%s' is not an authorized resource provider."));
            }
        } catch (IOException e) {
            throw new MizerException( e);
        }
    }

    /**
     * Read a list of strings as lines from the URL.
     *
     * Http scheme:
     *
     * File scheme:
     * The file must be an absolute path to the script file on the server.
     *
     * @param url
     * @return
     * @throws IOException
     */
    public List<String> readLines( URL url) throws IOException {
        List<String> statements = new ArrayList<>();
        switch (url.getProtocol()) {
            case "http":
            case "https":
                String path = url.getPath();
                if( path != null && path.contains("xapi")) {
                    statements.addAll( xnatHttpClient.getAnonScript( url, null).getStatements());
                }
                else {
                    statements.addAll(httpClient.request(url));
                }
                break;
            case "file":
                statements.addAll( readLines( getFileAsStream( url)));
                break;
            default:
                throw new UnsupportedOperationException( "Unsupported scheme for anon script: " + url);
        }
        return statements;
    }

    private InputStream getFileAsStream( URL url) throws IOException {
        String fileName = url.getFile();
        ClassLoader classLoader = getClass().getClassLoader();
        InputStream is = (fileName.contains( "resources"))? classLoader.getResourceAsStream(fileName): new FileInputStream( fileName);

        if( is == null) {
            throw new IllegalArgumentException("file not found! " + fileName);
        } else {
            return is;
        }
    }

}
