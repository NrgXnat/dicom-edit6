package org.nrg.dicom.dicomedit;

import org.junit.Ignore;
import org.junit.Test;
import org.nrg.dicom.dicomedit.scriptpreprocessor.ScriptPreProcessorInclude;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class TestIncludeStatements {

    /**
     * This is for manual inspection of the output to see what info is leaked from an included file.
     */
    @Test
    @Ignore
    public void testIncludedFileLeak() {
        try {

            DE6ScriptFactory factory = new DE6ScriptFactory();
            final String script =
//                    "include file:///etc/passwd \n";
                    "include file:///tmp/foo \n";
            DE6Script de6Script = factory.create(script, false);

        }
        catch( Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test()
    @Ignore
    public void testIncludedMissingFile() {
        try {

            DE6ScriptFactory factory = new DE6ScriptFactory();
            factory.appendProcessor( new ScriptPreProcessorInclude());
            final String script =
                    "include file:///tmp/xyzzz \n";
            DE6Script de6Script = factory.create(script, false);

            fail("Missing fileNotFoundException .");

        }
        catch( Exception e) {
            assertTrue(e.getMessage().contains("NoSuchFile"));
        }
    }

}