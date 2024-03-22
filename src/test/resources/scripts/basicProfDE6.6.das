version "6.6"

// ICR / NCITA DicomEdit anonymisation script

// Author: Simon J Doran, The Institute of Cancer Research, UK
// Adapted from DICOM Standard, PS3.15, Table E.1-1, 2023b
// With acknowledgements to Jason Lunn for early work and to James Darcy for helpful advice.

/////////////////////////////////////

// The following options from the Application Level Confidentiality Profile Attributes
// are in effect with this script:

// Basic Profile
// No options

// Note: We do not formally follow the Clean Descriptors Option, as that
// requires too much checking of the sanitisation of fields, but we do
// allow (0008,103E) Series Description to be retained, and so this should
// be checked for personal information prior to data anonymisation.

////////////////////////////////////

// WARNINGS AND POTENTIAL NON-APPLICABILITY

// The structure of DICOM files and current capabilities of the DicomEdit software framework mean that
// certain anonymisation operations ca    nnot be performed according to the specifications in the DICOM Standard.
// This particularly applies to:
// (a) tags within sequences that must be assigned dummy or "zero" values rather than simply deleted;
// (b) certain conditional tags that require anonymisation based on the context in which the tag occurs;
// (c) operations involving modules that might not be present.
//
// Known issues of compliance are highlighted by comments in the script. In most cases, these contain
// DicomEdit code that is invalid, but indicative of the desired (not yet existing) behaviour.
//
// In other cases, script trades deidentification for strict compliance with the standard and may "over-anonymise".
// For example, this may remove data in Type 1 fields to ensure privacy. This script should not be used in
// projects that expect to receive presentation states, because a Type 1 sequence is deleted for confidentiality reasons.
// If you intend to archive presentation states, an alternative script should be developed. Similarly, the entirety
// of the (optional) clinical trials module is removed.
//
// Testing is performed only with the data available at the time of script creation and thus not
// all possible tag combinations have been seen "in the wild". The script has been optimised for common
// radiology modalities (e.g., MRI, CT, PET) and should be independently verified for other
// modalities.

////////////////////////////////////


// Variables to set interactively.

// It turns out that when variables appear in an anonymisation script, the opportunity
// to upload patients in bulk is not available in the XNAT Desktop client. Thus,
// where possible, we have chosen to hard-code the dummy values below rather than use variables.
// describe dummyDate "19000101"
// describe dummyDateTime "19000101000000"
// describe dummyTime "000000"

// This line is retained for potential future use. 
// describe DicomPatientID "Patient ID: You can leave this tag value as is or change to a trial-specific code."

////////////////////////////////////

// Guide to the requirements from the DICOM standard

// D      - replace with a non-zero length value that may be a dummy value and consistent with the VR
// Z      - replace with a zero length value, or a non-zero length value that may be a dummy value
//          and consistent with the VR
// X      - remove
// K      - keep (unchanged for non-Sequence Attributes, cleaned for Sequences)
// C      - clean, that is replace with values of similar meaning known not to contain
//          identifying information and consistent with the VR
// U      - replace with a non-zero length UID that is internally consistent within a set of Instances
// Z/D    - Z unless D is required to maintain IOD conformance (Type 2 versus Type 1)
// X/Z    - X unless Z is required to maintain IOD conformance (Type 3 versus Type 2)
// X/D    - X unless D is required to maintain IOD conformance (Type 3 versus Type 1)
// X/Z/D  - X unless Z or D is required to maintain IOD conformance (Type 3 versus Type 2 versus Type 1)
// X/Z/U* - X unless Z or replacement of contained instance UIDs (U) is required to maintain
//          IOD conformance (Type 3 versus Type 2 versus Type 1 sequences containing UID references)

////////////////////////////////////

// If the Clean Descriptors option is inserted, any tags commented out below should
// be checked manually for PHI and other unwanted information.

- (0010,2110) // Allergies
- (0038,0500) // Patient State
- (0040,0012) // Pre-Medication
- (0038,0050) // Special Needs
// (0008,103E) // Series Description

////////////////////////////////////

removeAllPrivateTags

////////////////////////////////////


(0008,0050) := ""           // Z : Accession Number

- (0018,4000)                   // X : Acquisition Comments

- (0040,0555)               // X/Z : Acquisition Context Sequence (This is a Type 2 tag.)

- (0040,0556)               // Acquisition Context Description (This is a Type 3 field and not mentioned
                            // specifically. However, if we delete this, then we can delete the Type 2
                            // tag above, because the whole Acquisition Context module is user optional and
                            // there are only these two tags in the module.

- (0008,0022)               // X/Z : Acquisition Date

- (0008,002A)               // X/Z/D : Acquisition DateTime

(0018,1400) ?= "ANONYMISED"     // X/D : Acquisition Device Processing Description

+/(0018,11BB) ?= "ANONYMISED"   // D : Acquisition Field Of View Label

- (0018,9424)               // X : Acquisition Protocol Description

(0008,0032) ?= "000000"         // X/Z : Acquisition Time

(0008,0017) ~ ".*" ? (0008,0017) := hashUID[(0008,0017)]     // U : Acquisition UID

- (0040,4035)               // X : Actual Human Performers Sequence

- (0010,21B0)               // X : Additional Patient History

- (0040,A353)               // X : Address (Trial)

- (0038,0010)               // X : Admission ID

- (0038,0020)               // X : Admitting Date

- (0008,1084)               // X : Admitting Diagnoses Code Sequence

- (0008,1080)               // X : Admitting Diagnoses Description

- (0038,0021)               // X : Admitting Time

- (0000,1000)               // X : Affected SOP Instance UID

- (0010,2110)               // X : Allergies

- +/(006A,0006)             // X : Annotation Group Description
                            // Note that this is a sequence element and so needs deleting everywhere

+/(006A,0005) ?= "ANONYMISED"       // D : Annotation Group Label

hashUIDList[+/(006A, 0003)]  // D : Annotation Group UID (Why isn't it U in the standard?)

- (0044,0004)               // X : Approval Status DateTime

- (4000,0010)               // X : Arbitrary

+/(0044,0104) ?= "19000101000000"   // D : Assertion DateTime

- +/(0044,0104)             // X : Assertion Expiration DateTime

+/(0400,0562) ?= "19000101000000"       // D : Attribute Modification DateTime

- (0040,A078)               // X : Author Observer Sequence

*/(2200,0005) ?= ""         // X/Z : Barcode Value

- +/(300A,00C3)             // X : Beam Description

+/(300C,0127) := "19000101000000"   // D : Beam Hold Transition DateTime

- +/(300A,00DD)             // X : Bolus Description

- (0010,1081)               // X : Branch of Service

- (0014,407E)               // X : Calibration Date

+/(0018,1203) ?= "19000101000000"   // Z : Calibration DateTime (Type 2 tag)

- (0014, 407C)              // X : Calibration Time

- (0016,004D)               // X : Camera Owner Name

- (0018,1007)               // X : Cassette ID

(0400,0115) ?= "ANONYMISED"      // D : Certificate of Signer

- +/(0400,0310)             // X : Certified Timestamp


// The various clinical trial IODs are quite a pain to deal with, because of all the Type 1C fields.
// First, the whole module itself is optional. If it is absent, there is a risk that setting what would be
// a mandatory Type 1 field backfires if the module isn't there en masse. DicomEdit 6.5 has the if ... else
// syntax and, in due course, I will try and develop this sub-optimal section of code properly. In the meantime,
// making sure that we remove systematically all clinical trial IOD
// related content seems safest.

// Clinical Trial Subject IOD
- (0012,0010)               // Clinical Trial Sponsor Name

- (0012,0020)               // Clinical Trial Protocol ID

- (0012,0021)               // Clinical Trial Protocol Name

- (0012,0030)               // Clinical Trial Site ID

- (0012,0031)               // Clinical Trial Site Name

- (0012,0040)               // Clinical Trial Subject ID

- (0012,0042)               // Clinical Trial Subject Reading ID
                            // (current state is a legal combination - may alter for a given blinded trial)

- (0012,0081)               // Clinical Trial Protocol Ethics Committee Name

- (0012,0082)               // Clinical Trial Protocol Ethics Committee Approval Number

// Clinical Trial Study IOD
- (0012,0050)               // Clinical Trial Time Point ID

- (0012,0051)               // Clinical Trial Time Point Description

- (0012,0053)               // Longitudinal Temporal Event Offset from Event

- (0012,0053)               // Longitudinal Temporal Event Type

- (0012,0083)               // Consent for Clinical Trial Use Sequence

// Clinical Trial Series IOD
- (0012,0060)               // Clinical Trial Coordinating Center Name

- (0012,0071)               // Clinical Trial Series ID

- (0012,0072)               // Clinical Trial Series Description


- (0040,0310)               // X : Comments on Radiation Dose

- +/(0040,0280)             // X : Comments on the Performed Procedure Step

- +/(300A,02EB)             // X : Compensator Description

(0020,9161) ?= hashUID[(0020,9161)] // U : Concatenation UID

+/(3010,000F) ?= ""         // Z : Conceptual Volume Combination Description

+/(3010,0017) ?= ""         // Z : Conceptual Volume Description

hashUIDList[+/(3010,0006)]  // U : Conceptual Volume UID

- (0040,3001)               // X : Confidentiality Constraint on Patient Data Description

hashUIDLIST[+/(3010,0013)]  // U : Constituent Conceptual Volume UID

(0008,009C) := ""           // Z : Consulting Physician's Name

- (0008,009D)               // X : Consulting Physician Identification Sequence

- +/(0050,001B)             // X : Container Component ID

- (0040,051A)               // X : Container Description

*/(0040,0512) ?= "ANONYMISED"    // D : Container Identifier

- */(0070,0086)             // X : Content Creator's Identification Code Sequence

*/(0070,0084) ?= "ANONYMISED"   // Z/D : Content Creator's Name

(0008,0023) ?= "19000101"       // Z/D : Content Date

// (0040,A730) ?= ""            // D : Content Sequence
                    // TODO I really don't know how to handle this one. It is Type 1
                    // but I have never come across an example and it appears to sit
                    // in the SR Document Directory Record Definition. We currently
                    // don't have good SR support within XNAT anyway.

(0008,0033) := "000000"         // Z/D : Content Time

+/(0008,0107) ?= "19000101000000"    // D : Context Group Local Version

+/(0008,0106) ?= "19000101000000"    // D : Context Group Version

(0018,0010) ?= "ANONYMISED"     // Z/D : Contrast/Bolus Agent

- (0018,1042)               // X : Contrast/Bolus Start Time

- (0018,1043)               // X : Contrast/Bolus Stop Time

- +/(0018,A003)             // X : Contribution Description

- (0010,2150)               // X : Country of Residence

- (2100,0050)               // X : Creation Date

- (2100,0040)               // X : Creation Time

- (0040,A307)               // X : Current Observer (Trial)

- (0038,0300)               // X : Current Patient Location

- (50X@,XXXX)               // X : Curve Data

- (0008,0025)               // X : Curve Date (Retired)

- (0008,0035)               // X : Curve Time (Retired)

- (0040,A07C)               // X : Custodial Organization Sequence

- (FFFC,FFFC)               // X : Data Set Trailing Padding

+/(0040,A121) ?= "19010101"       // D : Date (part of Document Content Marcro)

- (0040,A110)               // X : Date of Document or Verbal Transaction (Trial) (Retired)

- +/(0018,1200)             // X : Date of Last Calibration

- */(0018,700C)             // X/D : Date of Last Detector Calibration

- (0018,1012)               // X : Date of Secondary Capture

(0018,9701) ?= "19000101000000"         // D : Decay Correction DateTime

- +/(0018,937F)             // D : Decomposition Description

- +/(0008,2111)             // X : Derivation Description

+/(2100,0140) := "ANONYMISED"   // D : Destination AE

- */(0018,700A)             // X/D : Detector ID

*/(3010,001B) ?= ""           // Z : Device Alternate Identifier (Type 2 tag)

- +/(0050,0020)             // X : Device Description

(3010,002D) ?= "ANONYMISED"     // D : Device Label

(0018,1000) ?= "ANONYMISED"         // X/Z/Z : Device Serial Number

- (0016,004B)               // X : Device Setting Description

(0018,1002) ?= hashUID[(0018,1002)] // U : Device UID

- (FFFA,FFFA)               // X : Digital Signatures Sequence

hashUIDList[+/(0400,0100)]  // U : Digital Signature UID (I'm not sure why this is here when the sequence
                            // in which it is found has been removed above.)

(0020,9164) ?= hashUID[(0020,9164)] // U : Dimension Organization UID

- (0038,0030)               // X : Discharge Date (Retired)

- (0038,0040)               // X : Discharge Diagnosis Description (Retired)

- (0038,0032)               // X : Discharge Time (Retired)

- (300A,079A)               // X : Displacement Reference Label

- (4008,011A)               // X : Distribution Address

- (4008,0119)               // X : Distribution Name

- +/(300A,0016)             // X : Dose Reference Description

hashUIDList[*/(300A,0013)]  // U : Dose Reference UID

hashUIDList[*/(3010,006E)]  // Dosimetric Objective UID

*/(0068,6226) ?= "19000101000000"    // D : Effective DateTime

// (0042,0011) ?= "ANONYMISED"      // D : Encapsulated Document
                    // TODO I Don't know how to deal with this. 

(0018,9517) := "19000101000000"     // X/D : End Acquisition DateTime
    
- */(3010,0037)             // X : Entity Description

*/(3010,0035) ?= "ANONYMISED"     // D : Entity Label

*/(3010,0037) ?= "ANONYMISED"     // D : Entity Long Label

- */(3010,0036)             // X : Entity Name

- (300A,0676)               // X : Equipment Frame of Reference Description

// Ethics Committee Approval Effectiveness End Date  - see section on clinical trials modules above.
// Ethics Committee Approval Effectiveness Start Date

- (0010,2160)               // X : Ethnic Group

- (0040,4011)               // X : Expected Completion DateTime

hashUIDList[(0008,0058)]    // U : Failed SOP Instance UID List. Should work for VM > 1.

hashUIDList[*/(0070,031A)]  // Fiducial UID

*/(0040,2017) ?= ""         // Z : Filler Order Number / Imaging Service Request

- */(003A,032B)             // X : Filter Lookup Table Description

- (0040,A023)               // X : Findings Group Recording Date (Trial)

- (0040,A024)               // X : Findings Group Recording Time (Trial)

(3008,0054) ?= "18000101"   // X/D : First Treatment Date

- +/(300A,0196)             // X : Fixation Device Description

+/(0034,0002) ?= "ANONYMISED000000"   // D : Flow Identifier
                                      // Not really sure how to deal with this, anyway. The 2023b DICOM
                                      // standard says The Flow Identifier (0034,0002) is a Universally
                                      // Unique Identifier (UUID). The value is 128 bits long encoded in binary.

// (0034,0001)              // D : Flow Identifier Sequence
                            //  same problem as above; can't handle this in DE6.5
                            // This is a bit of an academic problem. I've never seen one of these
                            // "in the wild".

- +/(3010,007F)             // Z : Fractionation Notes
                            // No obvious reason why this should be Z rather than X, as this is Type 3.

- +/(300A,0072)             // X : Fraction Group Description

+/(0018,9074) ?= "19000101000000"     // D : Fraction Acquisition DateTime

- +/(0020,9158)             // X : Frame Comments

hashUIDList[*/(0020,0052)]  // U : Frame of Reference UID

*/(0034,0007) := "19000101000000"    // D : Frame Origin Timestamp

*/(0018,9151) := "19000101000000"    // D : Frame Reference DateTime

+/(0018,9623) := "19000101000000"    // D : Functional Sync Pulse

- (0018,1008)               // X : Gantry ID

- (0018,1005)               // X : Generator ID

- (0016,0076)               // X : GPS Altitude​

- (0016,0075)               // X : GPS Altitude​ Ref

- (0016,008C)               // X : GPS Area ​Information

- (0016,008D)               // X : GPS Date​ Stamp

- (0016,0088)               // X : GPS Dest ​Bearing

- (0016,0087)               // X : GPS Dest​ Bearing Ref

- (0016,008A)               // X : GPS Dest ​Distance

- (0016,0089)               // X : GPS Dest ​Distance Ref

- (0016,0084)               // X : GPS Dest​ Latitude

- (0016,0083)               // X : GPS Dest​ Latitude Ref

- (0016,0086)               // X : GPS Dest ​Longitude

- (0016,0085)               // X : GPS Dest ​Longitude Ref

- (0016,008E)               // X : GPS Differential

- (0016,007B)               // X : GPS DOP

- (0016,0081)               // X : GPS Img ​Direction

- (0016,0080)               // X : GPS Img​ Direction Ref

- (0016,0072)               // X : GPS Latitude​

- (0016,0071)               // X : GPS Latitude​ Ref

- (0016,0074)               // X : GPS Longitude

- (0016,0073)               // X : GPS Longitude Ref

- (0016,0082)               // X : GPS Map​ Datum

- (0016,007A)               // X : GPS Measure ​Mode

- (0016,008B)               // X : GPS Processing​ Method

- (0016,0078)               // X : GPS Satellites

- (0016,007D)               // X : GPS Speed​

- (0016,007C)               // X : GPS Speed​ Ref

- (0016,0079)               // X : GPS Status

- (0016,0077)               // X : GPS Time​ Stamp

- (0016,007F)               // X : GPS Track

- (0016,007E)               // X : GPS Track ​Ref

- (0016,0070)               // X : GPS Version ID

- (0070,0001)               // D : Graphic Annotation Sequence
                    // N.B. The action taken here will break DICOM presentation states, as this sequence is required.

- +/(0040,4037)             // X : Human Performer's Name

- +/(0040,4036)             // X : Human Performer's Organization

- (0088,0200)               // X : Icon Image Sequence

- (0008,4000)               // X : Identifying Comments

- (0020,4000)               // X : Image Comments

- (0028,4000)               // X : Image Presentation Comments

- (0040,2400)               // X : Imaging Service Request Comments

+/(003A,0314) ?= "19000101000000"    // D : Impedance Measurement DateTime

- (4008,0300)               // X : Impressions (Retired)

+/(0068,6270) ?= "19000101000000"    // D : Information Issue DateTime

- (0008,0015)               // X : Instance Coercion DateTime

(0008,0012) ?= "19000101"       // X/D : Instance Creation Date

(0008,0013) ?= "000000"         // X/D : Instance Creation Time

(0008,0014) ?= hashUID[(0008,0014)] // U : Instance Creator UID

- (0400,0600)               // X : Instance Origin Status

- (0008,0081)               // X : Institution Address

- (0008,1040)               // X : Institutional Department Name

- (0008,1041)               // X : Institutional Department Type Code Sequence

- (0008,0082)               // X/Z/D : Institution Code Sequence
                    // TODO This is complicated to do properly in a universal way, as the
                    // tag can be present both inside and outside modules and has different statis
                    // for different modules.

*/(0008,0080) ?= "ANONYMISED"     // X/Z/D : Institution Name

+/(0018,9919) ?= "19000101000000"    // Z/D : Instruction Performed DateTime

- (0010,1050)               // X : Insurance Plan Identification

- +/(3010,0085)             // X : Intended Fraction Start Time

+/(3010,004D) ?= "18000101"      // X/D : Intended Phase End Date (Type 2)

+/(3010,004C) ?= "18000101"      // X/D : Intended Phase Start Date (Type 2)

- (0040,1011)               // X : Intended Recipients of Results Identification Sequence

+/(300A,0741) ?= "19000101000000"     // D : Interlock DateTime

+/(300A,0742) ?= "ANONYMISED"     // D : Interlock Description

+/(300A,0783) ?= "ANONYMISED"     // D : Interlock Origin Description

- (4008,0112)               // X : Interpretation Approval Date

- (4008,0113)               // X : Interpretation Approval Time

- (4008,0111)               // X : Interpretation Approver Sequence

- (4008,010C)               // X : Interpretation Author

- (4008,0115)               // X : Interpretation Diagnosis Description

- (4008,0200)               // X : Interpretation ID

- (4008,0202)               // X : Interpretation ID Issuer

- (4008,0100)               // X : Interpretation Recorded Date

- (4008,0101)               // X : Interpretation Recorded Time

- (4008,0102)               // X : Interpretation Recorder

- (4008,010B)               // X : Interpretation Text

- (4008,010A)               // X : Interpretation Transcriber

- (4008,0108)               // X : Interpretation Transcription Date

- (4008,0109)               // X : Interpretation Transcription Time

- +/(0018,0035)             // X : Intervention Drug Start Time

- +/(0018,0027)             // X : Intervention Drug Stop Time

(0008,3010) := hashUID[(0008,3010)] // U : Irradiation Event UID

- */(0040,2004)             // X : Issue Date of Imaging Service Resquest

- (0038,0011)               // X : Issuer of Admission ID

- (0038,0014)               // X : Issuer of Admission ID Sequence

- */(0010,0021)             // X : Issuer of Patient ID

- (0038,0061)               // X : Issuer of Service Episode ID

- (0038,0064)               // X : Issuer of Service Episode ID Sequence

(0040,0513) ?= ""           // Z : Issuer of the Container Identifier Sequence

+/(0040,0562) ?= ""           // Z : Issuer of the Specimen Identifier Sequence

- (0040,2005)               // X : Issue Time of Imaging Service Request

(2200,0002) ?= ""           // X/Z : Label Text

(0028,1214) := hashUID[(0028,1214)] // Large Palette Color Lookup Table UID

- (0010,21D0)               // X : Last Menstrual Date

- (0016,004F)               // X : Lens Make

- (0016,0050)               // X : Lens Model

- (0016,0051)               // X : Lens Serial Number

- (0016,004E)               // X : Lens Specification

- +/(0050,0021)             // X : Long Device Description

+/(0400,0404) ?= ""         // X : MAC (Type 1) Not clear why this is X in the standard because it is Type 1.

- (0016,002B)               // X : Maker Note

(0018,100B) ?= hashUID[(0018,100B)] // U : Manufacturer's Device Class UID

+/(3010,0043) ?= ""         // Z : Manufacturer's Device Identifier

(0002,0003) := hashUID[(0002,0003)]     // U : Media Storage SOP Instance UID

- (0010,2000)               // X : Medical Alerts

- (0010,1090)               // X : Medical Record Locator (Retired)

- (0010,1080)               // X : Military Rank

- +/(0400,0550)             // X : Modified Attributes Sequence

- (0020,3403)               // X : Modified Image Date

- (0020,3406)               // X : Modified Image Description

- (0020,3405)               // X : Modified Image Time

- (0020,3401)               // X : Modifying Device ID

- +/(0400,0563)             // X : Modifying System
                    // This should get deleted anyway because it is part of the Original
                    // Attributes Sequence.

(3008,0056) := "19000101"       // X : Most Recent Treatment Date

- (0018,937B)               // X : Multi-energy Acquisition Description

hashUIDList[+/(003A,0310)]  // U : Multiplex Group UID

- (0008,1060)               // X : Name of Physician(s) Reading Study

- */(0040,1010)             // X : Names of Intended Recipients of Results

- (0008,1000)               // X : Network ID (Retired)

- */(0400,0552)             // X : Nonconforming Data Element Value

- */(0400,0551)             // X : Nonconforming Modified Attributes Sequence

- (0040,A192)               // X : Observation Date (Trial) (Retired)

*/(0040,A032) ?= "19000101000000"    // X/D : Observation DateTime
  
hashUIDList[*/(0040,A402)]  // U : Observation Subject UID (Trial) (Retired)

- (0040,A193)               // X : Observation Time (Trial) (Retired)

hashUIDList[*/(0040,A171)]  // U : Observation UID

- (0010,2180)               // X : Occupation

- */(0008,1072)             // X/D : Operator Identification Sequence

(0008,1070) ?= "ANONYMISED"     // X/Z/D : Operators' Name

- (0040,2010)               // X : Order Callback Phone Number

- (0040,2011)               // X : Order Callback Telecom Information

- (0040,2008)               // X : Order Entered By

- (0040,2009)               // X : Order Enterer's Location

- (0400,0561)               // X : Original Attributes Sequence

- (2100,0070)               // X : Originator

- (0010,1000)               // X : Other Patient IDs (Retired)

- (0010,1002)               // X : Other Patient IDs Sequence

- (0010,1001)               // X : Other Patient Names

// Only the 3000 and 4000 components of the overlay are mandated to be removed
// by the standard. However, it seems to me that, since these are mandatory fields,
// removal of these, whilst leaving the rest of the Overlay Plane Module intact could
// lead to invalid DICOM. So, much better just to remove every element of the overlay
// plane.
- (60X@,0051)               // Image Frame Origin

- (60X@,0100)               // Overlay Bits Allocated

- (60X@,0102)               // Overlay Bit Position

- (60X@,0011)               // Overlay Columns

- (60X@,4000)               // X : Overlay Comments

- (60X@,3000)               // X : Overlay Data

- (60X@,0022)               // Overlay Description

- (60X@,1500)               // Overlay Label

- (60X@,0015)               // Number of Frames in Overlay

- (60X@,0050)               // Overlay Origin

- (60X@,1301)               // Overlay ROI Area

- (60X@,1302)               // Overlay ROI Mean

- (60X@,0010)               // Overlay Rows

- (60X@,0045)               // Overlay Subtype

- (60X@,0040)               // Overlay Type

- (0008,0024)               // Overlay Date

- (0008,0034)               // Overlay Time

+/(300A,0760) ?= "19000101000000"     // Override DateTime

hashUIDList[*/(0028,1199)]  // U :Palette Color Lookup Table UID

- (0040,A07A)               // X : Participant Sequence

+/(0040,A082) := "19000101000000"      // Z : Participation DateTime

- (0010,1040)               // X : Patient's Address

- (0010,1010)               // Z : Patient's Age

(0010,0030) := ""           // Z : Patient's Birth Date

- (0010,1005)               // X : Patient's Birth Name

- (0010,0032)               // X : Patient's Birth Time

- (0038,0400)               // X : Patient's Institution Residence

- (0010,0050)               // X : Patient's Insurance Plan Code Sequence

- (0010,1060)               // X : Patient's Mother's Birth Name

(0010,0010) := subject          // Patient's Name (pseudonymisation code for use with XNAT)
// (0010,0010) := ""            // Z : Patient's Name (the DICOM Standard Basic Confidentiality Profile)

- (0010,0101)               // X : Patient's Primary Language Code Sequence

- (0010,0102)               // X : Patient's Primary Language Modifier Code Sequence

- (0010,21F0)               // X : Patient's Religious Preference

(0010,0040) ?= ""           // Z : Patient's Sex

(0010,2203) ?= ""           // X/Z : Patient's Sex Neutered

- (0010,1020)               // X : Patient's Size

- (0010,2155)               // X : Patient's Telecom Information

- (0010,2154)               // X : Patient's Telephone Numbers

- (0010,1030)               // X : Patient's Weight

- (0010,4000)               // X : Patient Comments
                    // Disable this setting if the upload method needs this for XNAT routing.

(0010,0020) := DicomPatientID       // Patient ID (using ICR anonymisation tool for XNAT)
// (0010,0020) := ""            // X : Patient ID (the DICOM Standard Basic Confidentiality Profile)
// (0010,0020) := subject           // Patient ID (automatically set ID to be the same as the pseudonymisation code)

- (300A, 0794)              // X : Patient Setup Photo Description

(300A,0650) ?= hashUID[(300A,0650)] // U : Patient Setup UID

- (0038,0500)               // X : Patient State

- (0040,1004)               // X : Patient Transport Arrangements

- (0040,0243)               // X : Performed Location

- (0040,0254)               // X : Performed Procedure Step Description

- (0040,0250)               // X : Performed Procedure Step End Date

- (0040,4051)               // X : Performed Procedure Step End DateTime

- (0040,0251)               // X : Performed Procedure Step End Time

- (0040,0253)               // X : Performed Procedure Step ID

- (0040,0244)               // X : Performed Procedure Step Start Date

- (0040,4050)               // X : Performed Procedure Step Start DateTime

- (0040,0245)               // X : Performed Procedure Step Start Time

- (0040,0241)               // X : Performed Station AE Title

- (0040,4030)               // X : Performed Station Geographic Location Code Sequence

- (0040,0242)               // X : Performed Station Name

- (0040,4028)               // X : Performed Station Name Code Sequence

- (0008,1050)               // X : Performing Physician's Name

- (0008,1052)               // X : Performing Physician Identification Sequence

- */(0040,1102)             // X : Person's Address

- */(0040,1104)             // X : Person's Telecom Information

- */(0040,1103)             // X : Person's Telephone Numbers

- */(0040,1101)             // D : Person Identification Code Sequence (Type 1)
                    // This is problematic. The correct thing to do would be to
                    // include a code sequence with one null element (itself including
                    // all relevant mandatory tags) at each position where the
                    // (0040,1101) tag is found.
                    // TODO same problem as above; can't handle this in DE6.5

*/(0040,A123) ?= "ANONYMISED"     // D : Person Name

- (0008,1048)               // X : Physician(s) of Record

- (0008,1049)               // X : Physician(s) of Record Identification Sequence

- (0008,1062)               // X : Physician(s) Reading Study Identification Sequence

- (4008,0114)               // X : Physician Approving Interpretation

*/(0040,2016) ?= ""         // Z : Placer Order Number / Imaging Service Request

- (0018,1004)               // X : Plate ID

- +/(3002,0123)             // X : Position Acquisition Template Description
                            // Not sure why this is X when it appears to be a Type 2 field.

- (3002,0121)               // X : Position Acquisition Template Name

- (0010,21C0)               // X : Pregnancy Status

- +/(0040,0012)             // X : Pre-Medication

- (300A,000E)               // X : Prescription Description

- +/(3010,007B)             // Z : Prescription Notes
                            // Not clear why this is Z, because it is a Type 3 field

- +/(3010,0081)             // Z : Prescription Notes Sequence
                            // Not clear why this is Z, because it is a Type 3 field

- +/(0070,0082)             // X : Presentation Creation Date

- +/(0070,0083)             // X : Presentation Creation Time

(0070,1101) ?= hashUID[(0070,1101)] // U : Presentation Display Collection UID

(0070,1102) ?= hashUID[(0070,1102)] // U : Presentation Sequence Collection UID

- +/(3010,0061)             // X : Prior Treatment Dose Description (Type 2)
                            // Not sure why this is X when it appears to be a Type 2 field.

- +/(0040,4052)             // X : Procedure Step Cancellation DateTime

- */(0044,000B)             // X : Product Expiration DateTime

(0018,1030) ?= "ANONYMISED"     // X/D : Protocol Name

- (0008,1088)               // X : Pyramid Description

- (0020,0027)               // X : Pyramid Label

(0008,0019) ?= hashUID[(0008,0019)] // U : Pyramid UID

+/(300A,0619) ?= "ANONYMISED"     // D : Radiation Dose Identification Label

(300A,0623) ?= "ANONYMISED" // Radiation Dose In-Vivo Measurement Label
(300A,067D) ?= ""       // Radiation Generation Mode Description
(300A,067C) ?= "ANONYMISED" // Radiation Generation Mode Label
- (300C,0113)           // Reason for Omission Description
- (0040,100A)           // Reason for Requested Procedure Code Sequence
- (0032,1030)           // Reason for Study
(3010,005C) ?= ""       // Reason for Superseding
- (0040,2001)           // Reason for the Imaging Service Request
- (0040,1002)           // Reason for the Requested Procedure
- (0032,1066)           // Reason for Visit
- (0032,1067)           // Reason for Visit Code Sequence

// (300A,073A) := "ANONYMISED"  // Recorded RT Control Point DateTime
// (3010,000B) := hashUID[(3010,000B)] // Referenced Conceptual Volume UID

- (0400,0402)           // Referenced Digital Signature Sequence

// (300A,0083) := hashUID[(300A,0083)] // Referenced Dose Reference UID
// (3010,006F) := hashUID[(3010,006F)] // Referenced Dosimetric Objective UID
// (3010,0031) := hashUID[(3010,0031)] // Referenced Fiducials UID
// (3006,0024) := hashUID[(3006,0024)] // Referenced Frame of Reference UID
// (0040,4023) := hashUID[(0040,4023)] // Referenced General Purpose Scheduled Procedure Step Transaction UID
// (0008,1140) := ""        // Referenced Image Sequence
// (0040,A172) := hashUID[(0040,A172)] // Referenced Observation UID (Trial)

- (0038,0004)           // Referenced Patient Alias Sequence
- (0010,1100)           // Referenced Patient Photo Sequence
- (0008,1120)           // Referenced Patient Sequence

- (0008,1111)           // Referenced Performed Procedure Step Sequence
- (0400,0403)           // Referenced SOP Instance MAC Sequence

// (0008,1155) := hashUID[(0008,1155)] // Referenced SOP Instance UID
// (0004,1511) := hashUID[(0004,1511)] // Referenced SOP Instance UID in File

// The Reference Study Sequence should be retained for the specified Retain UIDs option of this file.
// However, I am currently facing the issue of a Referenced Study Sequence that is broken. Some studies arrived with
// the elements (0008,1150) and (0008,1155) null, which makes the whole DICOM file invalid. This needs further
// investigation, but for the present application, it's sufficient to delete the sequence.
//This is what the line should ideally be: commented out for this option
// (0008,1110) := ""        // Referenced Study Sequence   

// This is what I actually need to do.
sopclassuid := (0008,1110)[0]/(0008,1155)
if (sopclassuid = "") {
    - (0008,1110)
}


- (0008,0092)           // Referring Physician's Address
(0008,0090) := ""       // Referring Physician's Name
- (0008,0094)           // Referring Physician's Telephone Numbers
- (0008,0096)           // Referring Physician Identification Sequence
- (0010,2152)           // Region of Residence

// (3006,00C2) := hashUID[(3006,00C2)] // Related Frame of Reference UID

- (0040,0275)           // Request Attributes Sequence
- (0032,1070)           // Requested Contrast Agent
- (0032,1064)           // Requested Procedure Code Sequence
- (0040,1400)           // Requested Procedure Comments
(0032,1060) := ""       // Requested Procedure Description
- (0040,1001)           // Requested Procedure ID
- (0040,1005)           // Requested Procedure Location

// (0000,1001) := hashUID[(0000,1001)] // Requested SOP Instance UID

- (0032,1032)           // Requesting Physician
- (0032,1033)           // Requesting Service
- (0018,9185)           // Respiratory Motion Compensation Technique Description
- (0010,2299)           // Responsible Organization
- (0010,2297)           // Responsible Person
- (4008,4000)           // Results Comments
- (4008,0118)           // Results Distribution List Sequence
- (4008,0042)           // Results ID Issuer
(300E,0008) ?= ""       // Reviewer Name
(300A,0615) ?= ""       // RT Accessory Device Slot ID
(300A,0611) ?= ""       // RT Accessory Holder Slot ID
(3010,005A) ?= ""       // RT Physician Intent Narrative

// (300A,0006) := "18000101"    // RT Plan Date

- (300A,0004)           // RT Plan Description
(300A,0002) ?= "ANONYMISED" // RT Plan Label

- (300A,0003)           // RT Plan Name

// (300A,0007) := "000000"  // RT Plan Time

(3010,0054) ?= "ANONYMISED" // RT Prescription Label
(300A,062A) ?= "ANONYMISED" // RT Tolerance Set Label
(3010,0056) ?= "ANONYMISED" // RT Treatment Approach Label

// (3010,003B) := hashUID[(3010,003B)] // RT Treatment Phase UID

- (0040,4034)           // Scheduled Human Performers Sequence
- (0038,001E)           // Scheduled Patient Institution Residence
- (0040,0006)           // Scheduled Performing Physician's Name
- (0040,000B)           // Scheduled Performing Physician Identification Sequence
- (0040,0007)           // Scheduled Procedure Step Description

// - (0040,0004)            // Scheduled Procedure Step End Date
// - (0040,0005)            // Scheduled Procedure Step End Time
// - (0040,4008)            // Scheduled Procedure Step Expiration DateTime

- (0040,0011)           // Scheduled Procedure Step Location

// - (0040,4010)            // Scheduled Procedure Step Modification DateTime
// - (0040,0002)            // Scheduled Procedure Step Start Date
// - (0040,4005)            // Scheduled Procedure Step Start DateTime
// - (0040,0003)            // Scheduled Procedure Step Start Time

- (0040,0001)           // Scheduled Station AE Title
- (0040,4027)           // Scheduled Station Geographic Location Code Sequence
- (0040,0010)           // Scheduled Station Name
- (0040,4025)           // Scheduled Station Name Code Sequence
- (0032,1020)           // Scheduled Study Location
- (0032,1021)           // Scheduled Study Location AE Title

// (0008,0021) := "18000101"    // Series Date

//- (0008,103E)         // Series Description

// (0020,000E) := hashUID[(0020,000E)] // Series Instance UID
// (0008,0031) := "000000"  // Series Time

- (0038,0062)           // Service Episode Description
- (0038,0060)           // Service Episode ID
- (300A,01B2)           // Setup Technique Description
- (300A,01A6)           // Shielding Device Description
- (0040,06FA)           // Slide Identifier

// - (0010,21A0)            // Smoking Status
// (0008,0018) := hashUID[(0008,0018)] // SOP Instance UID
// (3010,0015) := hashUID[(3010,0015)] // Source Conceptual Volume UID
// (0018,936A) := "18000101000000"  // Source End DateTime

(0034,0005) ?= "ANONYMISED" // Source Identifier

// (0008,2112) := ""        // Source Image Sequence

- (300A,0216) // Source Manufacturer
(3008,0105) := "" // Source Serial Number

// (0018,9369) := "18000101000000"  // Source Start DateTime

//- (0038,0050)         // Special Needs

- (0040,050A)           // Specimen Accession Number
- (0040,0602)           // Specimen Detailed Description
(0040,0551) ?= "ANONYMISED" // Specimen Identifier
(0040,0610) ?= ""       // Specimen Preparation Sequence
- (0040,0600)           // Specimen Short Description

// (0040,0554) := hashUID[(0040,0554)] // Specimen UID
// (0018,9516) := "18000101000000"  // Start Acquisition DateTime

(0008,1010) ?= "ANONYMISED" // Station Name

// (0088,0140) := hashUID[(0088,0140)] // Storage Media File-set UID
// (3006,0008) := ""        // Structure Set Date

//- (3006,0006)         // Structure Set Description
//(3006,0002) ?= "ANONYMISED"   // Structure Set Label
//- (3006,0004)         // Structure Set Name
// (3006,0009) := ""        // Structure Set Time

- (0032,4000)           // Study Comments

// (0008,0020) := "18000101"    // Study Date

- (0008,1030)           // Study Description
(0020,0010) := "ANONYMISED"     // Study ID
- (0032,0012)           // Study ID Issuer

// (0020,000D) := hashUID[(0020,000D)] // Study Instance UID
// (0008,0030) := "000000"  // Study Time
// (0020,0200) := hashUID[(0020,0200)] // Synchronization Frame of Reference UID
// (0018,2042) := hashUID[(0018,2042)] // Target UID

- (0040,A354)           // Telephone Number (Trial)

// (0040,DB0D) := hashUID[(0040,DB0D)] // Template Extension Creator UID
// (0040,DB0C) := hashUID[(0040,DB0C)] // Template Extension Organization UID

- (4000,4000)           // Text Comments
- (2030,0020)           // Text String

// - (0008,0201)            // Timezone Offset From UTC

- (0088,0910)           // Topic Author
- (0088,0912)           // Topic Keywords
- (0088,0906)           // Topic Subject
- (0088,0904)           // Topic Title

// (0062,0021) := hashUID[(0062,0021)] // Tracking UID
// (0008,1195) := hashUID[(0008,1195)] // Transaction UID

- (0018,5011)           // Transducer Identification Sequence

// (3008,0250) := "18000101" // Treatment Date

- (300A,00B2)           // Treatment Machine Name
(300A,0608) ?= "ANONYMISED" // Treatment Position Group Label

// (300A,0609) := hashUID[(300A,0609)] // Treatment Position Group UID
// (300A,0700) := hashUID[(300A,0700)] // Treatment Session UID

(3010,0077) ?= "ANONYMISED" // Treatment Site
(3010,007A) ?= ""       // Treatment Technique Notes

// (3008,0251) := "000000"  // Treatment Time
// (300A,0736) := "18000101000000"  // Treatment Tolerance Violation DateTime

(300A,0734) ?= "ANONYMISED" // Treatment Tolerance Violation Description
- (0018,100A)           // UDI Sequence

// (0040,A124) := hashUID[(0040,A124)] // UID

- (0018,1009)           // Unique Device Identifier
(3010,0033) ?= "ANONYMISED" // User Content Label
(3010,0034) ?= "ANONYMISED" // User Content Long Label
- (0040,A352)           // Verbal Source (Trial)
- (0040,A358)           // Verbal Source Identifier Code Sequence (Trial)

(0040,A088) ?= ""       // Verifying Observer Identification Code Sequence
(0040,A075) ?= "ANONYMISED" // Verifying Observer Name
(0040,A073) ?= ""       // Verifying Observer Sequence
(0040,A027) ?= "ANONYMISED" // Verifying Organization
- (0038,4000)           // Visit Comments
(0018,9371) ?= "ANONYMISED" // X-Ray Detector ID
- (0018,9373)           // X-Ray Detector Label
(0018,9367) := "ANONYMISED" // X-Ray Source ID


(0012,0062) := "YES" // Patient Identity Removed
(0012,0063) := "DicomEdit 6.3 NCITA Anon Script" // De-identification Method Attribute. Note: this field is limited in length to 64 characters.
(0012,0064)[0]/(0008,0100) := "113100"
(0012,0064)[0]/(0008,0102) := "DCM"
(0012,0064)[0]/(0008,0104) := "Basic Application Confidentiality Profile"
(0012,0064)[1]/(0008,0100) := "113110"
(0012,0064)[1]/(0008,0102) := "DCM"
(0012,0064)[1]/(0008,0104) := "Retain UIDs Option"
//(0012,0064)[2]/(0008,0100) := "113112"
//(0012,0064)[2]/(0008,0102) := "DCM"
//(0012,0064)[2]/(0008,0104) := "Retain Institution Identity Option"
(0012,0064)[2]/(0008,0100) := "113108"
(0012,0064)[2]/(0008,0102) := "DCM"
(0012,0064)[2]/(0008,0104) := "Retain Patient Characteristics Option"
(0012,0064)[3]/(0008,0100) := "113106"
(0012,0064)[3]/(0008,0102) := "DCM"
(0012,0064)[3]/(0008,0104) := "Retain Longitudinal Temporal Information Full Dates Option"

