Developer-focused documentation for DicomEdit 6
================================

The DICOM Edit 6 library provides support for extracting and modifying DICOM header metadata 
and image-pixel values in DICOM file sets.

Document Version
----------------

2024-02-28: Based on DicomEdit 6.6, first deployed in XNAT 1.8.10

Overview
--------

This document provides an overview of the implementation of DicomEdit 6. It is not intended to be 100% comprehensive
or even guaranteed to be 100% accurate. Documentation is always the last thing to reflect changes. When in doubt, trust the code.

DicomEdit6 is spread across two primary repositories, [Mizer](https://bitbucket.org/xnatdcm/mizer/src/master/), and [DicomEdit6](https://bitbucket.org/xnatdcm/dicom-edi6/src/master/).
Mizer (as in anonyMIZER) implements an anonymization service utilized by XNAT.
This service delegates to implementations of the `Mizer` interface to do the actual work.
DicomEdit6 provides one-such implementation. Although the Mizer implementaion is the main
focus of the DicomEdit6 library, it is possible to use the library stand-alone as a 
command-line-interface tool. Builds of the library include a jar-with-dependencies that can 
be run from the command line. See [README](README.md).

The `MizerService` is given, or creates, a `MizerContext`. The `MizerService` finds an instance of `Mizer` that
can handle the context and delegates the processing of the context to that instance. The `MizerContext`
is designed to be general purpose, but the central component of a context is a `MizerScript`.
DicomEdit6's implementation of the `Mizer` is [DE6Mizer](src/main/java/org/nrg/dicom/dicomedit/mizer/DE6Mizer.java).
The `MizerScript` implementation is [DE6Script](src/main/java/org/nrg/dicom/dicomedit/DE6Script.java).
The central feature of the DE6Mizer is that it is given a script and a DICOM object. DE6Mizer will
apply the instructions in the script to the DICOM object.

DICOM Objects
-------------
DICOM objects are modeled with an implementation of the `DicomObjectI` interface. The DicomEdit6 implementation 
is an inner class in `DicomObjectFactory`. The intent is to encapsulate DICOM objects
in the interface to insulate DicomEdit6 from the choice of underlying DICOM library.

Scripts
-------
A script is a list of strings written in DicomEdit6's domain-specific language. [DicomEdit6 language reference]()
documents the language syntax and semantics. This document focuses on how the language is implemented. The
[DE6Script](src/main/java/org/nrg/dicom/dicomedit/DE6Script.java) object holds an ANTLR `ParseTree` representation of
the script, and an associated [LookupTable](src/main/java/org/nrg/dicom/dicomedit/LookupTable.java) if present. Lookup tables are only supported in the command-line tool
due to no support in XNAT for managing them.

The language is implemented using the [ANTLR4](https://www.antlr.org/) toolset. The ANTLR inputs are 
the token definitions, [DE6Lexer.g4](src/main/antlr4/org/nrg/dicom/dicomedit/DE6Lexer.g4), and 
the grammar-rule definitions, [DE6Parser.g4](src/main/antlr4/org/nrg/dicom/dicomedit/DE6Parser.g4).
The antlr4-maven-plugin is used during builds to generate DE6Parser.java and DE6ParserBaseVisitor.java.
`DE6Parser` is used to take a script and break it down into the language's elements represented as tokens in
a `ParseTree`. The `DE6ParserBaseVisitor` takes parse trees as input, traversing the tree and calling
methods, or "visitors", on the different language elements as they are encountered. The `DE6ParserBaseVisitor`
is an empty implementation that does nothing when each element is visited. It is up to the developer to 
extend this base class and provide meaningful implementations to the visitor methods. Three visitors have
been developed, `DicomEditParseTreeVisitor`, `DiscoverReferencedTagsTreeVisitor`, and `DiscoverVariablesTreeVisitor`.
The most crucial is [DicomEditParseTreeVisitor](src/main/java/org/nrg/dicom/dicomedit/DicomEditParseTreeVisitor.java). 
This method implements the meaning behind all the language's syntax. This is where actions are implemented for
language tokens as they are encountered.

ScriptFactory
-------------

The [DE6ScriptFactory](src/main/java/org/nrg/dicom/dicomedit/DE6ScriptFactory.java) is a later addition that 
provides a place for additional processing to be done to scripts beyond parsing statements. The
[DE6ScriptFactory](src/main/java/org/nrg/dicom/dicomedit/DE6ScriptFactory.java) keeps a list 
of [ScriptPreProcessor](src/main/java/org/nrg/dicom/dicomedit/ScriptPreProcessor.java) which are applied 
to the script statements prior to parsing. This provides a programmatic way to alter scripts. All `DE6Script`s
should be created via the script factory. The [ScriptProcessorRemoveEscNewline](src/main/java/org/nrg/dicom/dicomedit/ScriptProcessorRemoveEscNewline.java)
and [ScriptProcessorRemoveEndLineComments](src/main/java/org/nrg/dicom/dicomedit/ScriptProcessorRemoveEndLineComments.java)
processors have become integral to parsing the language syntax. Valid scripts may not parse if these preprocessing steps
are not run.

ScriptApplicator
----------------

This is where the transformation of DICOM objects is carried out.
Implementations of [ScriptApplicatorI](src/main/java/org/nrg/dicom/dicomedit/ScriptApplicatorI.java) take scripts
and apply them to DICOM objects. [ScriptApplicatorBase](src/main/java/org/nrg/dicom/dicomedit/ScriptApplicatorBase.java)
is used by `DE6Mizer`. [SerialScriptApplicator](src/main/java/org/nrg/dicom/dicomedit/SerialScriptApplicator.java) is used 
by the command-line application.

AnonymizationResult
-------------------

All `ScriptApplicatorI.apply` methods return an `AnonymizationResult`.  ScriptApplicators no longer throw exceptions related
to runtime errors generated during anonymization starting with version 6.6. The following subclasses are available:
`AnonymizationResultNoOp`, `AnonymizationResultSuccess`, `AnonymizationResultSuccessWithWarning`, `AnonymizationResultReject`,
`AnonymizationResultError`. However, `AnonymizationResultSuccessWithWarning` is not utilized. It is up to users to
respond to these results as appropriate.

Another Type of Visitor: DicomObjectTagVisitor
-----------------------

[DicomObjectTagVisitor](src/main/java/org/nrg/dicom/dicomedit/DicomObjectTagVisitor.java) is a base class implementing
an iterator through all the attributes in a DICOM instance. This class is important to point out due to its frequent use.
It is extended numerous times to implement requirements requiring sifting through the DICOM dataset. Examples include
[DeleteEmptyPrivateItemsVisitor](src/main/java/org/nrg/dicom/dicomedit/DeleteEmptyPrivateItemsVisitor.java) and
[TagPathValueCollector](src/main/java/org/nrg/dicom/dicomedit/TagPathValueCollector.java) to name two. These types of
visitors are distinct from parse-tree visitors that visit the nodes of parsed scripts.

This area of the code needs significant clean up. There is a near-duplicate implementation in Mizer called `DicomObjectVisitor`
that is redundant and just confusing to have both.

Script Functions
----------------

The language has a large number of built-in functions. Script functions are implemented as extensions of 
[BaseFunction](src/main/java/org/nrg/dicom/dicomedit/functions/BaseFunction.java) and they must be registered with
the [FunctionManager](src/main/java/org/nrg/dicom/dicomedit/functions/FunctionManager.java). Note that functions return
`Value`s.

Value
-----

The `Value` class encapsulates the set of objects generated by manipulating DICOM objects.

Custom Script Functions
-----------------------

The [DicomEditFunction](src/main/java/org/nrg/dicom/dicomedit/annotation/DicomEditFunction.java) annotation is defined
to simplify the creation and deployment of functions developed outside of the main code base. The annotation creates property
files with sufficient info for the [FunctionManager](src/main/java/org/nrg/dicom/dicomedit/functions/FunctionManager.java) to 
use Spring's resolver, PathMatchingResourcePatternResolver, to find and instantiate the function.

There is a chicken-and-egg type problem if using this annotation within the core code base. The code base defines the 
annotation procecessor, [DEFAnnotationProcessor](src/main/java/org/nrg/dicom/dicomedit/annotation/DEFAnnotationProcessor.java),
but the build also needs the annotation to be known pre-compile time to apply the annotation where it is used. A clean
build will fail to find annotated functions for this reason. A partial build can sometime succeed if the annotation
processor has been compiled in a previous build. It is recommended that functions in the core code be registered
explicitly in the [FunctionManager](src/main/java/org/nrg/dicom/dicomedit/functions/FunctionManager.java) for this reason.

Useful Hints
-----------------------

Working with ANTLR: 
You will come to love the ANTLR-tool output if you do any work with the grammars. The integration into IntelliJ IDEA
is invaluable. In particular, the ANTLR-IntelliJ plugin allows individual parser rules to be tested quickly and in isolation.
For example, in the Project View, select [DE6Parser.g4](src/main/antlr4/org/nrg/dicom/dicomedit/DE6Parser.g4). The Structure
View will now show all the parser rules defined in this file. Right click on one of the rules to bring up a drop-down menu.
Select the "Test Rule" menu item. This will open an "ANTLR Preview" window that will let you enter test strings and will 
show you how it will be parsed by the rule. Sweetness! The ANTLR tools exist in other environments. You'll want them 
in whatever environment you are using.

Stack Trace
-----------

The following is a stack trace illustrating some of the structure of the code. The compressed uploader was used to 
upload some images to a project in an XNAT with site-wide anonymization enabled. In line 14, the GradualDicomImporter
has determined that site-wide anonymization is enabled and the anonymization service is called to carry it out. The
BaseMizerService creates the MizerContext in line 13 and calls the BaseMizerService to find a Mizer implementation to
handle the context. In line 12, the BaseMizerService has found a Mizer instance and wrapped the execution in a transaction
meant to facilitate rollback in the event of an error. In lines 6 and 5 it can be seen that `DE6Mizer` was found and 
that `DE6Mizer` delegates to `ScriptApplicatorBase` to perform the anonymization. Lines 2 and 1 show the 
`DicomEditParseTreeVisitor` being used to process the ParseTree representation of the script and that a `script` token 
has been encountered and is being handled by `visitScript`.

1. visitScript:72, DicomEditParseTreeVisitor (org.nrg.dicom.dicomedit)
2. visitScript:39, DicomEditParseTreeVisitor (org.nrg.dicom.dicomedit)
3. accept:144, DE6Parser$ScriptContext (org.nrg.dicom.dicomedit)
4. visit:18, AbstractParseTreeVisitor (org.antlr.v4.runtime.tree)
5. apply:113, ScriptApplicatorBase (org.nrg.dicom.dicomedit)
6. anonymizeImpl:111, DE6Mizer (org.nrg.dicom.dicomedit.mizer)
7. anonymize:89, AbstractMizer (org.nrg.dicom.mizer.service.impl)
8. call:51, AnonymizeCallOnFileWithPixels (org.nrg.dicom.mizer.service.impl)
9. call:30, AnonymizeCallOnFileWithPixels (org.nrg.dicom.mizer.service.impl)
10. run:32, WorkOnCopyOp (org.nrg.transaction.operations)
11. runTransaction:18, TransactionRunner (org.nrg.transaction)
12. anonymize:273, BaseMizerService (org.nrg.dicom.mizer.service.impl)
13. anonymize:227, BaseMizerService (org.nrg.dicom.mizer.service.impl)
14. call:395, GradualDicomImporter (org.nrg.xnat.archive)
15. importEntry:293, DicomZipImporter (org.nrg.xnat.archive)
16. importZipFile:172, DicomZipImporter (org.nrg.xnat.archive)
17. importCompressedFile:146, DicomZipImporter (org.nrg.xnat.archive)
18. call:110, DicomZipImporter (org.nrg.xnat.archive)
19. call:63, DicomZipImporter (org.nrg.xnat.archive)
20. run:266, FutureTask (java.util.concurrent)
21. runWorker:1149, ThreadPoolExecutor (java.util.concurrent)
22. run:624, ThreadPoolExecutor$Worker (java.util.concurrent)
23. run:750, Thread (java.lang)
