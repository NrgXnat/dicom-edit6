package org.nrg.dicom.dicomedit.clients.impl;

import org.junit.Ignore;
import org.junit.Test;
import org.nrg.anonscriptprovider.clients.XnatAnonScriptServiceClient;
import org.nrg.anonscriptprovider.clients.impl.DefaultXnatAnonScriptServiceClient;
import org.nrg.anonscriptprovider.entities.AnonScript;
import org.nrg.dicom.dicomedit.DE6Script;
import org.nrg.dicom.mizer.exceptions.MizerException;

import java.io.IOException;
import java.net.URL;

import static org.junit.Assert.*;

public class DefaultXnatAnonScriptServiceClientTest {

    @Test
    @Ignore
    public void testPost() {
        try {
            XnatAnonScriptServiceClient client = new DefaultXnatAnonScriptServiceClient();
            String label = "test_label";
            String version = "test_version";
            String description = "test description";
            String host = "10.1.9.183";
            String userCredentials = "admin:admin";
            DE6Script script = new DE6Script( "(0010,0010) := \"fubar\"\n");
            int responseCode = client.upload( script.getStatements(), label, version, description, host, userCredentials);
            assertEquals( 200, responseCode);
        } catch (IOException | MizerException e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    @Ignore
    public void testRequest() {
        try {
            XnatAnonScriptServiceClient httpClient = new DefaultXnatAnonScriptServiceClient();
            String host = "10.1.9.183";
            String userCredentials = "admin:admin";
            AnonScript script = httpClient.getAnonScript( new URL("http://10.1.9.183/xapi/anonymize/scripts/test_label/version/test_version"), "admin:admin");
            assertEquals( "(0010,0010) := \"fubar\"", script.getContent());
        } catch (IOException e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

}