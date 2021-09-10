package org.nrg.dicom.dicomedit.auth.impl;

import org.junit.Test;
import org.nrg.anonscriptprovider.auth.Resource;
import org.nrg.anonscriptprovider.auth.impl.ResourceList;

import java.util.List;

import static org.junit.Assert.*;

public class ResourceListTest {

    @Test
    public void testNullString() {
        List<Resource> resourceList = new ResourceList( null);
        assertTrue( resourceList.isEmpty());
    }

    @Test
    public void testString() {
        String s = "https://myhost/anon/script.das\nfile:///data/anon/scripts/\nlocalhost,script1,v1\nlocalhost2,script2\nlocalhost3";
        List<Resource> resourceList = new ResourceList( s);
        assertEquals( 5, resourceList.size() );
    }

}