package org.nrg.dicom.dicomedit;

import org.junit.Test;
import org.nrg.anonscriptprovider.auth.impl.PermissiveScriptResourceAuthority;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import static org.junit.Assert.*;

public class TestImportsInIfStatements {

    // Need to restore reading scripts from resources.
    @Test
    public void testMRSiemens() {
        try {
            final DicomObjectI src_dobj = DicomObjectFactory.newInstance();
            src_dobj.putString( 0x00100010, "");
            src_dobj.putString( 0x00080060, "MR");
            src_dobj.putString( 0x00080070, "SIEMENS");

            DE6ScriptFactoryURL factory = new DE6ScriptFactoryURL(  new PermissiveScriptResourceAuthority());
            factory.appendProcessor( new ScriptDirectiveProcessorInclude());
            final String script =
                    "include file:///resources/das/root.das \n";
            DE6Script de6Script = factory.create(script);

            assertFalse(src_dobj.contains(0x00100020));

            final RestrictedScriptApplicator sa = new RestrictedScriptApplicator( de6Script);
            final DicomObjectI result_dobj = sa.apply(src_dobj);

            assertEquals( "SIEMENS", result_dobj.getString(0x00100020));
        }
        catch( Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testMRGE() {
        try {
            final DicomObjectI src_dobj = DicomObjectFactory.newInstance();
            src_dobj.putString( 0x00100010, "");
            src_dobj.putString( 0x00080060, "MR");
            src_dobj.putString( 0x00080070, "GE");

            DE6ScriptFactoryURL factory = new DE6ScriptFactoryURL( new PermissiveScriptResourceAuthority());
            factory.appendProcessor( new ScriptDirectiveProcessorInclude());
            final String script =
                    "include file:///resources/das/root.das \n";
            DE6Script de6Script = factory.create(script);

            assertFalse(src_dobj.contains(0x00100020));

            final RestrictedScriptApplicator sa = new BaseScriptApplicator( de6Script);
            final DicomObjectI result_dobj = sa.apply(src_dobj);

            assertEquals( "GE", result_dobj.getString(0x00100020));
        }
        catch( Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testMRUnknown() {
        try {
            final DicomObjectI src_dobj = DicomObjectFactory.newInstance();
            src_dobj.putString( 0x00100010, "");
            src_dobj.putString( 0x00080060, "MR");
            src_dobj.putString( 0x00080070, "foo");

            DE6ScriptFactoryURL factory = new DE6ScriptFactoryURL( new PermissiveScriptResourceAuthority());
            factory.appendProcessor( new ScriptDirectiveProcessorInclude());
            final String script =
                    "include file:///resources/das/root.das \n";
            DE6Script de6Script = factory.create(script);

            assertFalse(src_dobj.contains(0x00100020));

            final RestrictedScriptApplicator sa = new BaseScriptApplicator( de6Script);
            final DicomObjectI result_dobj = sa.apply(src_dobj);

            assertEquals( "unspecified MR", result_dobj.getString(0x00100020));
        }
        catch( Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

}