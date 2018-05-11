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

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.MessageFormat;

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
public class Anonymizer {
    private String anonScriptFileString;
    private String lookupTablePathString;
    private String inRootFileString;
    private String outRootFileString;
    private PathMapper mapper;

    public Anonymizer( String anonScriptFileString, String lookupTablePathString, String inRootFileString, String outRootFileString) {
        this.anonScriptFileString = anonScriptFileString;
        this.lookupTablePathString = lookupTablePathString;
        this.inRootFileString = inRootFileString;
        this.outRootFileString = outRootFileString;
        this.mapper = new PathMapper( Paths.get(inRootFileString), Paths.get(outRootFileString));
    }

    public static void main(String[] args) {
        if( args.length == 3 ) {
            Anonymizer anonymizer= new Anonymizer(args[0], args[1], args[2], null);
            anonymizer.anon();
        }
        else if( args.length == 4) {
            Anonymizer anonymizer= new Anonymizer(args[0], args[1], args[2], args[3]);
            anonymizer.anon();
        }
        else {
            System.out.println("Usage: Anonymizer <path-to-script> <path-to-input-root> <path-to-output-root> [<path-to-lookupTable>]");
        }
    }

    public void anon() {
        final ScriptApplicator applicator;

        try {
            try (InputStream is = new FileInputStream( anonScriptFileString)) {
                applicator = new ScriptApplicator(is);
            }

            Path inPath = Paths.get( inRootFileString);
            Path outPath = Paths.get( outRootFileString);
            if( lookupTablePathString != null) {
                LookupManager.getInstance().load( Paths.get( lookupTablePathString).toFile());
            }
            PathMapper mapper = new PathMapper( inPath, outPath);
            anonymize( applicator, inPath.toFile(), mapper.map( inPath));

        } catch (Exception e) {
            String format = "Error processing \nscript = {0}, \ninputRoot = {1}, \noutputRoot = {2}\n";
            System.out.println( MessageFormat.format(format, anonScriptFileString, inRootFileString, outRootFileString));
            e.printStackTrace();
        }
    }

    protected void anonymize( ScriptApplicator applicator, File inFile, File outFile)  {
        try {
            if (inFile.isDirectory()) {
                for (File f : inFile.listFiles()) {
                    anonymize(applicator, f, mapper.map(f.toPath()));
                }
            } else {
                try (FileOutputStream out = new FileOutputStream(outFile)) {
                    applicator.apply(inFile).write(out);
                }
            }
        }
        catch( Exception e) {
            String format = "Error processing \nscript = {0}, \ninput = {1}, \noutput = {2}\n";
            System.out.println( MessageFormat.format(format, anonScriptFileString, inFile.getAbsolutePath(), outFile.getAbsolutePath()));
            e.printStackTrace();
        }
    }

    protected class PathMapper {
        Path inRootPath;
        Path outRootPath;

        public PathMapper( Path inRoot, Path outRoot) {
            this.inRootPath = inRoot;
            this.outRootPath = outRoot;
        }

        public File map( Path inFilePath) throws IOException {
            File outFile = outRootPath.resolve( inRootPath.relativize( inFilePath)).toFile();
            File parent = outFile.getParentFile();
            if( ! parent.exists()) {
                Files.createDirectories( parent.toPath());
            }
            return outFile;
        }
    }

}
