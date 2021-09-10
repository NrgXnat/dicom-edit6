package org.nrg.dicom.dicomedit;

import org.junit.Ignore;
import org.junit.Test;
import org.nrg.anonscriptprovider.auth.impl.PermissiveScriptResourceAuthority;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import java.io.ByteArrayInputStream;
import java.net.URL;

import static org.junit.Assert.*;

public class DE6ScriptFactoryTest {

    // Test needs fixing. Not reading files from resources on classpath now.
    @Test
    @Ignore
    public void create() {
        try {
            final DicomObjectI src_dobj = DicomObjectFactory.newInstance();
            DE6ScriptFactoryURL factory = new DE6ScriptFactoryURL( new PermissiveScriptResourceAuthority());
            final String script =
                    "(0010,0010) := \"Howard^Curly\" \n" +
                            "include file:///resource/das/import1.das \n";
            URL url = new URL( "file:///test");
            DE6Script de6Script = factory.create(script);

            assertFalse(src_dobj.contains(0x00100010));

            final RestrictedScriptApplicator sa = new RestrictedScriptApplicator( de6Script);
            final DicomObjectI result_dobj = sa.apply(src_dobj);

            assertEquals( "import2", result_dobj.getString(0x00100010));
        }
        catch( Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    // Integration test needs fixing
    @Test
    @Ignore
    public void createFromURL() {
        try {
            final DicomObjectI src_dobj = DicomObjectFactory.newInstance();
            src_dobj.putString( 0x00080060, "MR");
            src_dobj.putString( 0x00080070, "GE");
            DE6ScriptFactoryURL factory = new DE6ScriptFactoryURL( new PermissiveScriptResourceAuthority());
            URL url = new URL("https://bitbucket.org/radiologics/anon-scripts/raw/master/test/root.das");

            DE6Script de6Script = factory.create(url);

            assertFalse(src_dobj.contains(0x00100020));
            assertEquals( "GE", src_dobj.getString(0x00080070));

            final RestrictedScriptApplicator sa = new RestrictedScriptApplicator( de6Script);
            final DicomObjectI result_dobj = sa.apply(src_dobj);

            assertEquals( "GE", result_dobj.getString(0x00100020));
        }
        catch( Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    // Test needs fixing
    @Test
    @Ignore
    public void exceptionOnCircularImport() {
        try {
            final DicomObjectI src_dobj = DicomObjectFactory.newInstance();
            DE6ScriptFactoryURL factory = new DE6ScriptFactoryURL( new PermissiveScriptResourceAuthority());
            final String script =
                    "(0010,0010) := \"Howard^Curly\" \n" +
                            "include file:///resource/das/circular1.das \n";
            URL url = new URL( "file:///test");
            DE6Script de6Script = factory.create(script);

            fail( "Exception expected.");
        }
        catch( Exception e) {
            assertTrue( e.getMessage().contains("Skipping previously loaded URL"));
        }
    }

    // This is an integration test for debugging during development. It requires an XNAT serving a particular script.
    @Test
    @Ignore
    public void createFromXnatURL() {
        try {
            DE6ScriptFactoryURL factory = new DE6ScriptFactoryURL( new PermissiveScriptResourceAuthority());
            URL url = new URL("http://10.1.9.183/xapi/anonymize/scripts/root/version/v1");

            DE6Script de6Script = factory.create(url);
            assertEquals(3, de6Script.getStatements().size());
        }
        catch( Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

}