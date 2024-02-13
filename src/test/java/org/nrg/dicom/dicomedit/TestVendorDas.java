package org.nrg.dicom.dicomedit;

import org.junit.Test;
import org.nrg.dicom.mizer.objects.*;

import static org.junit.Assert.*;
import static org.nrg.dicom.dicomedit.TestUtils.*;

public class TestVendorDas {

    @Test
    public void testModalityPass_EnableRejection() {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag modality = new TestTag(0x00080060, "MR");
            put(dobj, modality);
            assertEquals(modality.initialValue, dobj.getString(modality.tag));
            final RestrictedScriptApplicator sa = TestUtils.createScriptApplicator(resourceFileInputStream("scripts/vendor-reject.das"), false);
            AnonymizationResult result = sa.apply(dobj);
            assertTrue( result instanceof AnonymizationResultSuccess);
        } catch( Exception e) {
            fail( "Unexpected exception: " + e);
        }
    }

    @Test
    public void testModalityPass_DisableRejection() {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag modality = new TestTag(0x00080060, "MR");
            put(dobj, modality);
            assertEquals(modality.initialValue, dobj.getString(modality.tag));
            final RestrictedScriptApplicator sa = TestUtils.createScriptApplicator(resourceFileInputStream("scripts/vendor-reject.das"), true);
            AnonymizationResult result = sa.apply(dobj);
            assertTrue( result instanceof AnonymizationResultSuccess);
        } catch( Exception e) {
            fail( "Unexpected exception: " + e);
        }
    }

    @Test
    public void testModalityFail_EnableRejection() {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag modality = new TestTag(0x00080060, "fubar");
            put(dobj, modality);
            assertEquals(modality.initialValue, dobj.getString(modality.tag));
            final RestrictedScriptApplicator sa = TestUtils.createScriptApplicator(resourceFileInputStream("scripts/vendor-reject.das"), false);
            AnonymizationResult result = sa.apply(dobj);
            assertTrue( result instanceof AnonymizationResultReject);
        } catch( Exception e) {
            fail( "Unexpected exception: " + e);
        }
    }

    @Test
    public void testModalityFail_DisableRejection() {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag modality = new TestTag(0x00080060, "fubar");
            put(dobj, modality);
            assertEquals(modality.initialValue, dobj.getString(modality.tag));
            final RestrictedScriptApplicator sa = TestUtils.createScriptApplicator(resourceFileInputStream("scripts/vendor-reject.das"), true);
            AnonymizationResult result = sa.apply(dobj);
            assertTrue( result instanceof AnonymizationResultSuccess);
        } catch( Exception e) {
            fail( "Unexpected exception: " + e);
        }
    }

    @Test
    public void testManufacturerPass_EnableRejection() {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag manufacturer = new TestTag(0x00080070, "Lexmark");
            TestTag modality = new TestTag(0x00080060, "MR");
            put(dobj, modality);
            put(dobj, manufacturer);
            assertEquals(manufacturer.initialValue, dobj.getString(manufacturer.tag));
            assertEquals(modality.initialValue, dobj.getString(modality.tag));

            final RestrictedScriptApplicator sa = TestUtils.createScriptApplicator(resourceFileInputStream("scripts/vendor-reject.das"), false);
            AnonymizationResult result = sa.apply(dobj);
            assertTrue( result instanceof AnonymizationResultReject);
        } catch( Exception e) {
            fail( "Unexpected exception: " + e);
        }
    }

    @Test
    public void testManufacturerFail_EnableRejection() {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag manufacturer = new TestTag(0x00080070, "Acme");
            TestTag modality = new TestTag(0x00080060, "MR");
            put(dobj, manufacturer);
            put(dobj, modality);
            assertEquals(manufacturer.initialValue, dobj.getString(manufacturer.tag));
            assertEquals(modality.initialValue, dobj.getString(modality.tag));
            final RestrictedScriptApplicator sa = TestUtils.createScriptApplicator(resourceFileInputStream("scripts/vendor-reject.das"), false);
            AnonymizationResult result = sa.apply(dobj);
            assertTrue( result instanceof AnonymizationResultSuccess);
        } catch( Exception e) {
            fail( "Unexpected exception: " + e);
        }
    }

    @Test
    public void testAllowedSeriesDescription_EnableRejection() {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag seriesDescription = new TestTag(0x0008103E, "Allowed");
            TestTag modality = new TestTag(0x00080060, "MR");
            put(dobj, seriesDescription);
            put(dobj, modality);
            assertEquals(seriesDescription.initialValue, dobj.getString(seriesDescription.tag));
            assertEquals(modality.initialValue, dobj.getString(modality.tag));
            final RestrictedScriptApplicator sa = TestUtils.createScriptApplicator(resourceFileInputStream("scripts/vendor-reject.das"), false);
            AnonymizationResult result = sa.apply(dobj);
            assertTrue( result instanceof AnonymizationResultSuccess);
        } catch( Exception e) {
            fail( "Unexpected exception: " + e);
        }
    }

    @Test
    public void testBLockedSeriesDescription_EnableRejection() {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag seriesDescription = new TestTag(0x0008103E, "Screen Save");
            TestTag modality = new TestTag(0x00080060, "MR");
            put(dobj, seriesDescription);
            put(dobj, modality);
            assertEquals(seriesDescription.initialValue, dobj.getString(seriesDescription.tag));
            assertEquals(modality.initialValue, dobj.getString(modality.tag));
            final RestrictedScriptApplicator sa = TestUtils.createScriptApplicator(resourceFileInputStream("scripts/vendor-reject.das"), false);
            AnonymizationResult result = sa.apply(dobj);
            assertTrue( result instanceof AnonymizationResultReject);
        } catch( Exception e) {
            fail( "Unexpected exception: " + e);
        }
    }

    @Test
    public void testBLockedSeriesDescription2_EnableRejection() {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag seriesDescription = new TestTag(0x0008103E, "mint Lesion Report with extra stuff");
            TestTag modality = new TestTag(0x00080060, "MR");
            put(dobj, seriesDescription);
            put(dobj, modality);
            assertEquals(seriesDescription.initialValue, dobj.getString(seriesDescription.tag));
            assertEquals(modality.initialValue, dobj.getString(modality.tag));
            final RestrictedScriptApplicator sa = TestUtils.createScriptApplicator(resourceFileInputStream("scripts/vendor-reject.das"), false);
            AnonymizationResult result = sa.apply(dobj);
            assertTrue( result instanceof AnonymizationResultReject);
        } catch( Exception e) {
            fail( "Unexpected exception: " + e);
        }
    }

    @Test
    public void testYesSecondary_NotSeries_soReject() {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag imageType = new TestTag(0x00080008, "DERIVED\\SECONDARY\\BIPLANE A");
            TestTag seriesDescription = new TestTag(0x0008103E, "mint Lesion Report with extra stuff");
            TestTag modality = new TestTag(0x00080060, "MR");
            put(dobj, imageType);
            put(dobj, seriesDescription);
            put(dobj, modality);
            assertEquals(imageType.initialValue, dobj.getString(imageType.tag));
            assertEquals(seriesDescription.initialValue, dobj.getString(seriesDescription.tag));
            assertEquals(modality.initialValue, dobj.getString(modality.tag));
            final RestrictedScriptApplicator sa = TestUtils.createScriptApplicator(resourceFileInputStream("scripts/vendor-reject.das"), false);
            AnonymizationResult result = sa.apply(dobj);
            assertTrue( result instanceof AnonymizationResultReject);
        } catch( Exception e) {
            fail( "Unexpected exception: " + e);
        }
    }

    @Test
    public void testYesSecondary_YesSeries_soKeep() {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag imageType = new TestTag(0x00080008, "DERIVED\\SECONDARY\\BIPLANE A");
            TestTag seriesDescription = new TestTag(0x0008103E, "SAGsomething A/P 2something");
            TestTag modality = new TestTag(0x00080060, "MR");
            put(dobj, imageType);
            put(dobj, seriesDescription);
            put(dobj, modality);
            assertEquals(imageType.initialValue, dobj.getString(imageType.tag));
            assertEquals(seriesDescription.initialValue, dobj.getString(seriesDescription.tag));
            assertEquals(modality.initialValue, dobj.getString(modality.tag));
            final RestrictedScriptApplicator sa = TestUtils.createScriptApplicator(resourceFileInputStream("scripts/vendor-reject.das"), false);
            AnonymizationResult result = sa.apply(dobj);
            assertTrue( result instanceof AnonymizationResultSuccess);
        } catch( Exception e) {
            fail( "Unexpected exception: " + e);
        }
    }

}
