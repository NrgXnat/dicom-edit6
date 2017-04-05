package org.nrg.dicom.dicomedit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.Arrays;
import java.util.List;

/**
 * Service class to evaluate script files.
 */
public class VersionManager {

    private static final Logger logger = LoggerFactory.getLogger(VersionManager.class);
    private static VersionManager versionManager;
    private        List<String>   supportedVersionStrings;

    private VersionManager() {
        supportedVersionStrings = Arrays.asList("6.0");
    }

    /**
     * Get the singleton instance of the VersionManager.
     *
     * @return version manager.
     */
    public static VersionManager getInstance() {
        if (versionManager == null) {
            versionManager = new VersionManager();
        }
        return versionManager;
    }

    public List<String> getSupportedVersionStrings() {
        return supportedVersionStrings;
    }

    /**
     * Scan the scriptFile and determine if its supported.
     *
     * Use readVersionString() to extract version identifier and isKnownVersion() to evaluate the identifier.
     *
     * @param scriptFile The file containing the script to evaluate.
     *
     * @return true if file is supported or false if not supported or if an error occured scanning the script file.
     */
    public boolean isSupportedScript(File scriptFile) {
        boolean supported = false;
        try {
            String versionString = readVersionString(scriptFile);
            if (isKnownVersion(versionString)) {
                supported = true;
            }
        } catch (IOException e) {
            logger.error("Failed to determine if script is supported: " + scriptFile);
            logger.error("Reason: " + e.getMessage());
        }
        return supported;
    }

    /**
     * Check the version string against a list of known versions.
     *
     * Version strings are assumed to have the form 6.0, i.e. &lt;major&gt;.&lt;minor&gt;.
     *
     * @param versionString The version string to evaluate.
     *
     * @return true if known string, false if not.
     */
    protected boolean isKnownVersion(String versionString) {
        boolean knownVersion = false;

        if (versionString != null) {
            for (String supportedVersionString : supportedVersionStrings) {
                if (versionString.equals(supportedVersionString)) {
                    knownVersion = true;
                    break;
                }
            }
        }
        return knownVersion;
    }

    /**
     * Parse the version string out of the script file.
     *
     * Assumes the script file contains a line with format 'version "some-string"'. The version string is some-string
     * with the double-quotes removed.
     *
     * @param scriptFile The file containing the script to evaluate.
     *
     * @return the version string or null if it is not found.
     *
     * @throws IOException if the scriptFile is not found or if an IO error occurs.
     */
    protected String readVersionString(File scriptFile) throws IOException {
        String versionString = null;
        try (BufferedReader br = new BufferedReader(new FileReader(scriptFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("version")) {
                    String[] tokens = line.split("\t ");
                    versionString = tokens[1];
                    break;
                }
            }
        }
        return versionString;
    }
}
