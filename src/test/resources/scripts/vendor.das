version "6.6"

// "injected"
patientID := "new patientID"
accessionNumber := "new accession"
dateOffset := -1

tagsToRemove := {
    (0040,0555),    //  AcquisitionContextSequence
    (0010,21B0),    //  AdditionalPatientHistory
    (0038,0010),    //  AdmissionID
    (0008,1080),    //  AdmittingDiagnosesDescription
    (0010,2110),    //  Allergies
    (0010,1081),    //  BranchOfService
    (0018,1007),    //  CassetteID
    (0020,9161),    //  ConcatenationUID
    (0008,009C),    //  ConsultingPhysicianName
    (0070,0084),    //  ContentCreatorName
    (0018,A001),    //  ContributingEquipmentSequence
    (0010,2150),    //  CountryOfResidence
    (0008,0025),    //  CurveDate
    (0008,0035),    //  CurveTime
    (0008,2111),    //  DerivationDescription
    (0018,700A),    //  DetectorID
    (0018,1000),    //  DeviceSerialNumber
    (FFFA,FFFA),    //  DigitalSignaturesSequence
    (0020,9222),    //  DimensionIndexSequence
    (0020,9221),    //  DimensionOrganizationSequence
    (0018,1008),    //  GantryID
    (0018,1005),    //  GeneratorID
    (0010,0027),    //  GroupOfPatientsIdentificationSequence
    (0088,0200),    //  IconImageSequence
    (0020,4000),    //  ImageComments
    (0008,0081),    //  InstitutionAddress
    (0008,1040),    //  InstitutionalDepartmentName
    (0008,0080),    //  InstitutionName
    (0010,1050),    //  InsurancePlanIdentification
    (0008,0051),    //  IssuerOfAccessionNumberSequence
    (0038,0011),    //  IssuerOfAdmissionID
    (0038,0014),    //  IssuerOfAdmissionIDSequence
    (0010,0024),    //  IssuerOfPatientIDQualifiersSequence
    (0038,0061),    //  IssuerOfServiceEpisodeID
    (0038,0064),    //  IssuerOfServiceEpisodeIDSequence
    (0010,21D0),    //  LastMenstrualDate
    (0010,2000),    //  MedicalAlerts
    (0010,1090),    //  MedicalRecordLocator
    (0010,1080),    //  MilitaryRank
    (0008,1060),    //  NameOfPhysiciansReadingStudy
    (0010,2180),    //  Occupation
    (0008,1072),    //  OperatorIdentificationSequence
    (0008,1070),    //  OperatorsName
    (0400,0561),    //  OriginalAttributesSequence
    (0010,1000),    //  OtherPatientIDs
    (0010,1002),    //  OtherPatientIDsSequence
    (0010,1001),    //  OtherPatientNames
    (60xx,xxxx),    //  Overlays
    (0010,1040),    //  PatientAddress
    (0010,1005),    //  PatientBirthName
    (0010,0032),    //  PatientBirthTime
    (0010,4000),    //  PatientComments
    (0010,0050),    //  PatientInsurancePlanCodeSequence
    (0010,1060),    //  PatientMotherBirthName
    (0010,0010),    //  PatientName
    (0010,0101),    //  PatientPrimaryLanguageCodeSequence
    (0010,21F0),    //  PatientReligiousPreference
    (0010,2203),    //  PatientSexNeutered
    (0038,0500),    //  PatientState
    (0010,2155),    //  PatientTelecomInformation
    (0010,2154),    //  PatientTelephoneNumbers
    (0040,0254),    //  PerformedProcedureStepDescription
    (0040,0253),    //  PerformedProcedureStepID
    (0008,1050),    //  PerformingPhysicianName
    (0040,1103),    //  PersonTelephoneNumbers
    (0008,1048),    //  PhysiciansOfRecord
    (0018,1004),    //  PlateID
    (0010,21C0),    //  PregnancyStatus
    (0008,1140),    //  ReferencedImageSequence
    (0010,1100),    //  ReferencedPatientPhotoSequence
    (0008,1120),    //  ReferencedPatientSequence
    (0008,1115),    //  ReferencedSeriesSequence
    (0008,1110),    //  ReferencedStudySequence
    (0008,0092),    //  ReferringPhysicianAddress
    (0008,0096),    //  ReferringPhysicianIdentificationSequence
    (0008,0090),    //  ReferringPhysicianName
    (0008,0094),    //  ReferringPhysicianTelephone
    (0010,2152),    //  RegionOfResidence
    (0008,1250),    //  RelatedSeriesSequence
    (0040,0275),    //  RequestAttributesSequence
    (0032,1060),    //  RequestedProcedureDescription
    (0040,1001),    //  RequestedProcedureID
    (0032,1032),    //  RequestingPhysician
    (0032,1033),    //  RequestingService
    (0010,2299),    //  ResponsibleOrganization
    (0010,2297),    //  ResponsiblePerson
    (0040,E010),    //  RetrieveURI
    (0040,0006),    //  ScheduledPerformingPhysicianName
    (0038,0062),    //  ServiceEpisodeDescription
    (0038,0060),    //  ServiceEpisodeID
    (0008,2112),    //  SourceImageSequence
    (0008,1010),    //  StationName
    (0020,0200)     //  SynchronizationFrameOfReferenceUID
}

 tagsToHashUID := {
    (0008,0014),    // InstanceCreatorUID
    (0008,0018),    // SOPInstanceUID
    (0008,1155),    // ReferencedSOPInstanceUID
    (0020,000E),    // SeriesInstanceUID
    (0020,000D)     // StudyInstanceUID
}

tagsToOffsetDateTime := {
    (0008,0020),    // StudyDate
    (0008,0012),    // InstanceCreationDate
    (0008,0021),    // SeriesDate
    (0008,0022),    // AcquisitionDate
    (0008,0023),    // ContentDate
    (0008,002A),    // AcquisitionDateTime
    (0010,0030)     // PatientBirthDate
}

// tagsWithValuesToHunt are tags whose values contain PHI.
tagsWithValuesToHunt := {
    (0008,0050),  // AccessionNumber
    (0008,0080),  // InstitutionName
    (0008,0090),  // ReferringPhysicianName
    (0010,0010),  // PatientName
    (0010,0020),  // PatientID
    (0010,0021)   // IssuerOfPatientID
}

knownPHI := collectValues[ tagsToRemove, tagsWithValuesToHunt]
// blankKnownPHI[ tagsToRemove, tagsWithValuesToHunt]

// accessionNumber is injected
(0008,0050) := accessionNumber

// patientName is patientID.
(0010,0010) := patientID

// patientID is injected
(0010,0020) := patientID

// IssuerOfPatientID
(0010,0021) ?= "PIDIssuer"

// timezoneOffsetFromUTC ?= "-0500"
(0008,0201)  ?= "-0500"

// ReferringPhysicianName
(0008,0090) ?= ""

// PatientIdentityRemoved
(0012,0062) := "YES"

// StudyID
(0020,0010) ?= accessionNumber

removeTags[ tagsToRemove]
hashUIDList[ tagsToHashUID]
shiftDateTimeListByIncrement[ tagsToOffsetDateTime, dateOffset, "days"]

(0008,1030) := normalizeString[(0008,1030)]
(0008,103E) := normalizeString[(0008,103E)]

// velocity encoding private tags to be preserved for CVI42 Flow analysis
// GE private tags for CVI42 "Flow 2D" application: models "GENESIS_SIGNA", "Signa HDxt"
privateTagsToRetain := {
    (0019, {GE_19}CC),   //  velocity_encoding
    (0019, {GE_19}E2),   //  velocity_encode_scale
    (0043, {GE_43}30),   //  vas_collapse_flag
    (0043, {GE_43}32)    //  vas_flag
}

retainPrivateTags[ privateTagsToRetain]

scalePatientAgeAndDobFromStudyDate[]

blankValues[ knownPHI]
