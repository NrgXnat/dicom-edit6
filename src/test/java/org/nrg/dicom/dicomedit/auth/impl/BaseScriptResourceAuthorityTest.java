package org.nrg.dicom.dicomedit.auth.impl;

import org.junit.Test;
import org.nrg.anonscriptprovider.auth.ResourceFactory;
import org.nrg.anonscriptprovider.auth.impl.BaseScriptResourceAuthority;
import org.nrg.anonscriptprovider.auth.impl.DefaultResourceFactory;

import java.net.URL;

import static org.junit.Assert.*;

public class BaseScriptResourceAuthorityTest {

    @Test
    public void testHostFile() {
        try {
            ResourceFactory resourceFactory = new DefaultResourceFactory();
            BaseScriptResourceAuthority scriptResourceAuthority = new BaseScriptResourceAuthority();
            scriptResourceAuthority.add( resourceFactory.create( new URL("https://localhost/tmp/foo.txt" )));

            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("https://localhost/tmp/foo.txt" ))));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("https://localhost/tmp/bad.txt" ))));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("https://localhost/tmp/" ))));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("https://localhost/tmp/foo.txt/foo" ))));

        } catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    public void testHostDirectory() {
        try {
            BaseScriptResourceAuthority scriptResourceAuthority = new BaseScriptResourceAuthority();
            ResourceFactory resourceFactory = new DefaultResourceFactory();
            scriptResourceAuthority.add( resourceFactory.create( new URL("https://localhost/tmp" )));

            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("https://localhost/tmp/foo.txt" ))));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("https://localhost/tmp/bad.txt" ))));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("https://localhost/tmp/" ))));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("https://localhost/tmp/foo.txt/foo" ))));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("https://badlocalhost/tmp/foo.txt" ))));

        } catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    public void testPathFile() {
        try {
            BaseScriptResourceAuthority scriptResourceAuthority = new BaseScriptResourceAuthority();
            ResourceFactory resourceFactory = new DefaultResourceFactory();
            scriptResourceAuthority.add( resourceFactory.create( new URL("file:///data/xnat/scripts/script.das" )));

            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("file:///data/xnat/scripts/script.das" ))));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("file:///data/xnat/scripts/script1.das" ))));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("file:///data/xnat/scripts/script/script.das" ))));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("file:///data/xnat/scripts/script/" ))));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("file:///data/xnat/script.das/" ))));
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    public void testPathDirectory() {
        try {
            BaseScriptResourceAuthority scriptResourceAuthority = new BaseScriptResourceAuthority();
            ResourceFactory resourceFactory = new DefaultResourceFactory();
            scriptResourceAuthority.add( resourceFactory.create( new URL("file:///data/xnat/scripts/" )));

            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("file:///data/xnat/scripts/script.das" ))));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("file:///data/xnat/scripts/script1.das" ))));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("file:///data/xnat/scripts/script/script.das" ))));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("file:///data/xnat/scripts/script/" ))));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( new URL("file:///data/xnat/script.das/" ))));
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    public void testServiceVersion() {
        try {
            BaseScriptResourceAuthority scriptResourceAuthority = new BaseScriptResourceAuthority();
            ResourceFactory resourceFactory = new DefaultResourceFactory();
            scriptResourceAuthority.add( resourceFactory.create( "localhost", "scriptName", "version"));

            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", "scriptName", "version")));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", "scriptName", "version2")));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", "scriptName2", "version")));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost2", "scriptName", "version")));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", "scriptName", null)));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", null, "version")));
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    public void testServiceName() {
        try {
            BaseScriptResourceAuthority scriptResourceAuthority = new BaseScriptResourceAuthority();
            ResourceFactory resourceFactory = new DefaultResourceFactory();
            scriptResourceAuthority.add( resourceFactory.create( "localhost", "scriptName", null));

            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", "scriptName", "version")));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", "scriptName", "version2")));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", "scriptName2", "version")));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost2", "scriptName", "version")));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", "scriptName", null)));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", null, "version")));
        } catch (Exception e) {
            ResourceFactory resourceFactory = new DefaultResourceFactory();
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    public void testServiceHost() {
        try {
            BaseScriptResourceAuthority scriptResourceAuthority = new BaseScriptResourceAuthority();
            ResourceFactory resourceFactory = new DefaultResourceFactory();
            scriptResourceAuthority.add( resourceFactory.create( "localhost", null, null));

            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", "scriptName", "version")));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", "scriptName", "version2")));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", "scriptName2", "version")));
            assertFalse( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost2", "scriptName", "version")));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", "scriptName", null)));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( "localhost", null, "version")));
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    public void testMultiplePermissions() {
        try {
            BaseScriptResourceAuthority scriptResourceAuthority = new BaseScriptResourceAuthority();
            ResourceFactory resourceFactory = new DefaultResourceFactory();
            scriptResourceAuthority.add( resourceFactory.create(new URL("https://localhost/tmp/foo.txt" )));
            scriptResourceAuthority.add( resourceFactory.create(new URL("file:///scripts/foo.txt" )));
            scriptResourceAuthority.add( resourceFactory.create(new URL( "https://myhost" )));
            scriptResourceAuthority.add( resourceFactory.create( "service1", "name1", "version1"));
            scriptResourceAuthority.add( resourceFactory.create( "service2", "name2", null));
            scriptResourceAuthority.add( resourceFactory.create( "service3", null, null));

            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create(new URL("https://localhost/tmp/foo.txt" ))));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create(new URL("file:///scripts/foo.txt" ))));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create(new URL( "https://myhost" ))));
            assertTrue( scriptResourceAuthority.isAuthorized( resourceFactory.create( "service1", "name1", "version1")));

        } catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

}