version "6.6"

// DicomEdit anonymisation script
// Safe Harbor method with re-identification.
// Version 0.1

// Adapted from U.S. Department of Health and Human Services, Guidance Regarding Methods for 
// De-identification of Protected Health Information in Accordance with the 
// Health Insurance Portability and Accountability Act (HIPAA) Privacy Rule.

/////////////////////////////////////

// The following identifiers of the individual or of relatives, employers, or household members of the individual, are removed:
// Names
// Geographic
// Dates
// Telephone numbers
// Vehicle identifiers and serial numbers, including license plate numbers
// Fax numbers
// Device identifiers and serial numbers
// Email addresses
// Web Universal Resource Locators (URLs)
// Social security numbers
// Internet Protocol (IP) addresses
// Medical record numbers
// Biometric identifiers, including finger and voice prints
// Health plan beneficiary numbers
// Full-face photographs and any comparable images
// Account numbers
// Certificate/license numbers
// Any other unique identifying number, characteristic, or code

// XNAT re-identification

(0010,0010) := subject          // Patient's Name (pseudonymisation code for use with XNAT)
(0010,0020) := session          // Patient ID (automatically set ID to be the same as the pseudonymisation code)

scalePatientAgeAndDobFromStudyDate[]    //(0010,0030), PatientBirthDate; (0010,1010), PatientAge

- (0010,0032)       // PatientBirthTime
- (0010,0050)       // PatientInsurancePlanCodeSequence
- (0010,0101)       // PatientPrimaryLanguageCodeSequence
- (0010,0102)       // PatientPrimaryLanguageModifierCodeSequence
- (0010,1000)       // OtherPatientIDs
- (0010,1001)       // OtherPatientNames
- (0010,1002)       // OtherPatientIDsSequence
- (0010,1005)       // PatientBirthName
- (0010,1040)       // PatientAddress
- (0010,1050)       // InsurancePlanIdentification
- (0010,1060)       // PatientMotherBirthName
- (0010,1080)       // MilitaryRank
- (0010,1081)       // BranchOfService
- (0010,1090)       // MedicalRecordLocator
- (0010,1100)       // ReferencedPatientPhotoSequence
- (0010,2000)       // MedicalAlerts
- (0010,2110)       // Allergies
- (0010,2150)       // CountryOfResidence
- (0010,2152)       // RegionOfResidence
- (0010,2154)       // PatientTelephoneNumbers
- (0010,2155)       // PatientTelecomInformation
- (0010,2160)       // EthnicGroup
- (0010,2180)       // Occupation
- (0010,21A0)       // SmokingStatus
- (0010,21B0)       // AdditionalPatientHistory
- (0010,21C0)       // PregnancyStatus
- (0010,21D0)       // LastMenstrualDate
- (0010,21F0)       // PatientReligiousPreference
- (0040,1004)       // PatientTransportArrangements
- (0040,1005)       // RequestedProcedureLocation
- (0040,1010)       // NamesOfIntendedRecipientsOfResults
- (0040,1011)       // IntendedRecipientsOfResultsIdentificationSequence
- (0040,1101)       // PersonIdentificationCodeSequence
- (0040,1102)       // PersonAddress
- (0040,1103)       // PersonTelephoneNumbers
- (0040,A123)       // PersonName

- (0008,0022)                       //  Acquisition Date
- (0008,002A)                       //  Acquisition DateTime
- (0038,0020)                       //  Admitting Date
- (0044,0004)                       //  Approval Status DateTime
+/(0044,0104) ?= "19000101000000"   //  Assertion DateTime
- +/(0044,0104)                     //  Assertion Expiration DateTime
+/(0400,0562) ?= "19000101000000"   //  Attribute Modification DateTime
+/(300C,0127) := "19000101000000"   //  Beam Hold Transition DateTime
- (0014,407E)                       //  Calibration Date
+/(0018,1203) ?= "19000101000000"   //  Calibration DateTime (Type 2 tag)
- (0014, 407C)                      //  Calibration Time
(0008,0023) ?= "19000101"           //  Content Date
- (2100,0050)                       //  Creation Date
- (2100,0040)                       //  Creation Time
- (0008,0025)                       //  Curve Date (Retired)
+/(0040,A121) ?= "19010101"         //  Date (part of Document Content Marcro)
- (0040,A110)                       //  Date of Document or Verbal Transaction (Trial) (Retired)
- +/(0018,1200)                     //  Date of Last Calibration
- */(0018,700C)                     //  Date of Last Detector Calibration
- (0018,1012)                       //  Date of Secondary Capture
(0018,9701) ?= "19000101000000"     //  Decay Correction DateTime
- (0038,0030)                       //  Discharge Date (Retired)
*/(0068,6226) ?= "19000101000000"   //  Effective DateTime
(0018,9517) := "19000101000000"     //  End Acquisition DateTime
- (0040,4011)                       //  Expected Completion DateTime
- (0040,A023)                       //  Findings Group Recording Date (Trial)
- (0040,A024)                       //  Findings Group Recording Time (Trial)
- (3008,0054) := "18000101"         //  First Treatment Date
+/(0018,9074) ?= "19000101000000"   //  Fraction Acquisition DateTime
*/(0018,9151) := "19000101000000"   //  Frame Reference DateTime
- (0016,008D)                       //  GPS Date​ Stamp
+/(003A,0314) ?= "19000101000000"   //  Impedance Measurement DateTime
+/(0068,6270) ?= "19000101000000"   //  Information Issue DateTime
- (0008,0015)                       //  Instance Coercion DateTime
(0008,0012) ?= "19000101"           //  Instance Creation Date
(0008,0013) ?= "000000"             //  Instance Creation Time
+/(0018,9919) ?= "19000101000000"   //  Instruction Performed DateTime
+/(3010,004D) ?= "18000101"         //  Intended Phase End Date (Type 2)
+/(3010,004C) ?= "18000101"         //  Intended Phase Start Date (Type 2)
+/(300A,0741) ?= "19000101000000"   //  Interlock DateTime
- (4008,0112)                       //  Interpretation Approval Date
- (4008,0100)                       //  Interpretation Recorded Date
- (4008,0101)                       //  Interpretation Recorded Time
- (4008,0108)                       //  Interpretation Transcription Date
- (4008,0109)                       //  Interpretation Transcription Time
- */(0040,2004)                     //  Issue Date of Imaging Service Resquest
- (0010,21D0)                       //  Last Menstrual Date
- (0020,3403)                       //  Modified Image Date
(3008,0056) := "19000101"           //  Most Recent Treatment Date
- (0040,A192)                       //  Observation Date (Trial) (Retired)
*/(0040,A032) ?= "19000101000000"   //  Observation DateTime
- (0008,0024)                       // Overlay Date
- (0008,0034)                       // Overlay Time
+/(300A,0760) ?= "19000101000000"   // Override DateTime
+/(0040,A082) := "19000101000000"   //  Participation DateTime
- (0040,0250)                       //  Performed Procedure Step End Date
- (0040,4051)                       //  Performed Procedure Step End DateTime
- (0040,0244)                       //  Performed Procedure Step Start Date
- (0040,4050)                       //  Performed Procedure Step Start DateTime
- +/(0070,0082)                     //  Presentation Creation Date
- +/(0070,0083)                     //  Presentation Creation Time
- +/(0040,4052)                     //  Procedure Step Cancellation DateTime
- */(0044,000B)                     //  Product Expiration DateTime
(300A,073A) := "ANONYMISED"         // Recorded RT Control Point DateTime
(300A,0006) := "18000101"           // RT Plan Date
- (0040,0004)                       // Scheduled Procedure Step End Date
- (0040,0005)                       // Scheduled Procedure Step End Time
- (0040,4008)                       // Scheduled Procedure Step Expiration DateTime
(0008,0021) := "18000101"           // Series Date
(0018,936A) := "18000101000000"     // Source End DateTime
(0018,9369) := "18000101000000"     // Source Start DateTime
(0018,9516) := "18000101000000"     // Start Acquisition DateTime
(3006,0008) := ""                   // Structure Set Date
(0008,0020) := "18000101"           // Study Date
(3008,0250) := "18000101"           // Treatment Date
(300A,0736) := "18000101000000"     // Treatment Tolerance Violation DateTime

- (0016,004D)                       //  Camera Owner Name
(0008,009C) := ""                   //  Consulting Physician's Name
*/(0070,0084) ?= "ANONYMISED".      //  Content Creator's Name
- (4008,0119)                       //  Distribution Name
- */(3010,0036)                     //  Entity Name
- +/(0040,4037)                     //  Human Performer's Name
- (0008,0081)                       //  Institution Address
- (0008,1040)                       //  Institutional Department Name
- (0008,1041)                       //  Institutional Department Type Code Sequence
*/(0008,0080) ?= "ANONYMISED"       //  Institution Name
- (0008,1060)                       //  Name of Physician(s) Reading Study
- */(0040,1010)                     //  Names of Intended Recipients of Results
(0008,1070) ?= "ANONYMISED"         //  Operators' Name
- (0040,0242)                       //  Performed Station Name
- (0040,4028)                       //  Performed Station Name Code Sequence
- (0008,1050)                       //  Performing Physician's Name
- (0008,0092)                       //  Referring Physician's Address
(0008,0090) := ""                   //  Referring Physician's Name
- (0008,0094)                       //  Referring Physician's Telephone Numbers
- (0008,0096)                       //  Referring Physician Identification Sequence
(300E,0008) ?= ""                   //  Reviewer Name
- (0038,001E)                       //  Scheduled Patient Institution Residence
- (0040,0006)                       //  Scheduled Performing Physician's Name
- (0040,000B)                       //  Scheduled Performing Physician Identification Sequence
- (0040,0001)                       //  Scheduled Station AE Title
- (0040,4027)                       //  Scheduled Station Geographic Location Code Sequence
- (0040,0010)                       //  Scheduled Station Name
- (0040,4025)                       //  Scheduled Station Name Code Sequence
- (0032,1020)                       //  Scheduled Study Location
- (0032,1021)                       //  Scheduled Study Location AE Title
(0008,1010) ?= "ANONYMISED"         //  Station Name
(0040,A088) ?= ""                   //  Verifying Observer Identification Code Sequence
(0040,A075) ?= "ANONYMISED"         //  Verifying Observer Name
(0040,A073) ?= ""                   //  Verifying Observer Sequence
(0040,A027) ?= "ANONYMISED"         //  Verifying Organization

