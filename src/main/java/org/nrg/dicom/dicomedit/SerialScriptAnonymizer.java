/*
 * DicomEdit: org.nrg.dicom.dicomedit.ScriptRunner
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

import org.nrg.dicom.dicomedit.functions.LookupManager;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * An app to quickly apply specified scripts to specified data.
 *
 * First argument is path to the anon script.
 * Second argument is path to directory of DICOM objects to which the script will be applied.
 * Third argument is root path to output directory.
 *
 * Modified DICOM objects will be written in the output directory with the same naming structure.
 *
 */
public class SerialScriptAnonymizer {
    private List<DE6Script> scripts;
    private Path inRootPath;
    private Path outRootPath;
    private PathMapper mapper;

    private static final Logger logger = LoggerFactory.getLogger(SerialScriptAnonymizer.class);

    public SerialScriptAnonymizer(List<ScriptSpec> scriptSpecs, Path inRootPath, Path outRootPath) throws MizerException {
        for( ScriptSpec spec: scriptSpecs) {
            try {
                scripts.add( new DE6Script( new FileReader( spec.scriptPath.toFile()), new FileReader( spec.lookupTablePath.toFile())));
            } catch (FileNotFoundException e) {
                throw new MizerException("Error creating dicom edit script.", e);
            }
        }
        this.inRootPath = inRootPath;
        this.outRootPath = outRootPath;
        this.mapper = new PathMapper( inRootPath.toFile(), outRootPath.toFile());
    }

    public static void main(String[] args) {
        List<ScriptSpec> scriptSpecs = new ArrayList<>();
        Path inRootPath = null;
        Path outRootPath = null;

        int iarg = 0;
        while( iarg < args.length) {
            switch( args[ iarg]) {
                case "-s":
                    String scriptPath = nextArg( args, ++iarg);
                    if( scriptPath == null) {
                        String msg = "Missing scriptPath argument for flag -s";
                        System.out.println(msg);
                        System.exit(1);
                    }
                    ScriptSpec scriptSpec = new ScriptSpec();
                    String[] tokens = scriptPath.split(",");
                    scriptSpec.scriptPath = Paths.get(tokens[0].trim());
                    scriptSpec.lookupTablePath = (tokens.length > 1)? Paths.get(tokens[1].trim()): null;
                    scriptSpecs.add( scriptSpec);
                    iarg++;
                    break;
                case "-i":
                    String inRootString = nextArg( args, ++iarg);
                    if( inRootString == null) {
                        String msg = "Missing inpuut root path argument for flag -i";
                        System.out.println(msg);
                        System.exit(1);
                    }
                    inRootPath = Paths.get(inRootString);
                    iarg++;
                    break;
                case "-o":
                    String outRootString = nextArg( args, ++iarg);
                    if( outRootString == null) {
                        String msg = "Missing output root path argument for flag -i";
                        System.out.println(msg);
                        System.exit(1);
                    }
                    outRootPath = Paths.get( outRootString);
                    iarg++;
                    break;
                default:
                    System.out.println("Unknown argument: " + args[iarg]);
                    printUsage();
                    System.exit(1);
            }
        }

        if( ! scriptSpecs.isEmpty()) {
            for( ScriptSpec spec: scriptSpecs) {
                if( ! spec.scriptPath.toFile().exists()) {
                    System.out.println("Script file not found: " + spec.scriptPath);
                    System.exit(1);
                }
                if( spec.lookupTablePath != null && ! spec.lookupTablePath.toFile().exists()) {
                    System.out.println("Lookup table file not found: " + spec.lookupTablePath);
                    System.exit(1);
                }
            }
        }
        else {
            System.out.println("No scripts were specified.");
            printUsage();
            System.exit(1);
        }

        if( inRootPath == null) {
            System.out.println("No input path was specified.");
            printUsage();
            System.exit(1);
        }

        if( outRootPath == null) {
            System.out.println("No output path was specified.");
            printUsage();
            System.exit(1);
        }

        try {
            SerialScriptAnonymizer anonymizer = new SerialScriptAnonymizer( scriptSpecs, inRootPath, outRootPath);
            anonymizer.anon();

        } catch (MizerException | IOException e) {
            e.printStackTrace();
        }
    }

    private static class ScriptSpec {
        Path scriptPath;
        Path lookupTablePath;

        public boolean exists() {
            boolean scriptExists = scriptPath.toFile().exists();
            boolean lookupExists = (lookupTablePath != null)? lookupTablePath.toFile().exists(): true;
            return scriptExists && lookupExists;
        }

        public String toString() {
            String lookup = ((lookupTablePath != null)? lookupTablePath.toString(): "none");
            return "script file: " + scriptPath + ", lookup table file: " + lookup;
        }
    }

    private static String nextArg( String[] args, int iarg) {
        return (iarg < args.length)? args[iarg]: null;
    }

    private static void printUsage() {
        System.out.println("anon -s <script-file>[,<lookup-file>] [-s <script-file>[,<lookup-file> ...] -i <path to input dicom file or dir> -o <path to output dir>");
        System.out.println("\tScripts will be processed in the order specified.");
        System.out.println("\tEach script may optionally reference a lookup table.");
        System.out.println();
    }


    public void anon() throws IOException, MizerException {
        final List<SerialScriptApplicator> applicators = new ArrayList<>();
        final SerialScriptApplicator applicator;

        applicator = new SerialScriptApplicator( scripts);

        File inFile = inRootPath.toFile();
        File outFile = outRootPath.toFile();
        mapper = new PathMapper( inFile, outFile);
        anonymize( applicator, inFile, mapper.map( inFile));
    }

    protected void anonymize( SerialScriptApplicator applicator, File inFile, File outFile) throws MizerException {
        try {
            if (inFile.isDirectory()) {
                for (File f : inFile.listFiles()) {
                    anonymize(applicator, f, mapper.map(f));
                }
            } else {
                DicomObjectI outObj = applicator.apply(inFile);
                File parent = outFile.getAbsoluteFile().getParentFile();
                if (!parent.exists()) {
                    Files.createDirectories(parent.toPath());
                }
                try (FileOutputStream out = new FileOutputStream(outFile)) {
                    outObj.write(out);
                }
            }
        }
        catch( Exception e) {
            String format = "Error processing input = {0}, \noutput = {1}\n";
            String msg = MessageFormat.format(format, inFile, outFile);
            logger.error( MessageFormat.format(format, inFile, outFile), e);
            throw new MizerException(msg, e);
        }
    }

    protected class PathMapper {
        Path inRootPath;
        Path outRootPath;

        public PathMapper( File inFile, File outFile) {
            if( inFile.isDirectory() && outFile.isFile()) {
                throw new IllegalArgumentException( MessageFormat.format("Can not map input directory '{0}' to file '{1}'.", inFile, outFile));
            }
            if( inFile.isDirectory()) {
                inRootPath = inFile.getAbsoluteFile().toPath().toAbsolutePath();
            }
            else {
                inRootPath = inFile.getAbsoluteFile().getParentFile().toPath().toAbsolutePath();
            }
            if( (! outFile.exists()) || outFile.isDirectory()) {
                outRootPath = outFile.getAbsoluteFile().toPath().toAbsolutePath();
            }
            else {
                outRootPath = outFile.getAbsoluteFile().getParentFile().toPath().toAbsolutePath();
            }
        }

        public File map( File inFile) throws IOException {
            Path inFilePath = inFile.toPath().toAbsolutePath();
            logger.debug( "inRootPath: " + inRootPath.toString());
            logger.debug( "inFilePath: " + inFilePath.toString());
            File outFile = outRootPath.resolve( inRootPath.relativize( inFilePath)).toFile();
//            File parent = outFile.getAbsoluteFile().getParentFile();
//            if( ! parent.exists()) {
//                Files.createDirectories( parent.toPath());
//            }
            return outFile;
        }
    }

}
