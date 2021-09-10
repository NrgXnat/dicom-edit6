/*
 * DicomEdit: org.nrg.dicom.dicomedit.ScriptRunner
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

import org.nrg.anonscriptprovider.clients.XnatAnonScriptServiceClient;
import org.nrg.anonscriptprovider.clients.impl.DefaultXnatAnonScriptServiceClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.stream.Collectors;

/**
 * An app to upload scripts to XNAT script provider service.
 *
 */
public class ScriptUploader {
    private final XnatAnonScriptServiceClient client;
    private static final Logger logger = LoggerFactory.getLogger(ScriptUploader.class);

    public ScriptUploader() {
        this.client = new DefaultXnatAnonScriptServiceClient();
    }

    public static void main(String[] args) {
        final ScriptUploader uploader = new ScriptUploader();
        String content = null;
        String label = null;
        String version = null;
        String description = null;
        String hostName = null;
        String userCredentials = "admin:admin";

        int iarg = 0;
        while( iarg < args.length) {
            switch( args[ iarg]) {
                case "-s":
                    String scriptPathArg = nextArg( args, ++iarg);
                    if( scriptPathArg == null) {
                        String msg = "Missing script-source argument for flag -s";
                        System.out.println(msg);
                        System.exit(1);
                    }

                    try( BufferedReader reader = new BufferedReader (new FileReader( scriptPathArg))) {
                        content = reader.lines().collect(Collectors.joining("\n"));
                    }
                    catch( Exception e) {
                        String msg = String.format("Error reading script %s: %s", scriptPathArg, e.getMessage());
                        System.out.println(msg);
                        System.exit(1);
                    }
                    iarg++;
                    break;
                case "-l":
                    label = nextArg( args, ++iarg);
                    if( label == null) {
                        String msg = "Missing label argument for flag -l";
                        System.out.println(msg);
                        System.exit(1);
                    }
                    iarg++;
                    break;
                case "-v":
                    version = nextArg( args, ++iarg);
                    if( version == null) {
                        String msg = "Missing version argument for flag -v";
                        System.out.println(msg);
                        System.exit(1);
                    }
                    iarg++;
                    break;
                case "-d":
                    description = nextArg( args, ++iarg);
                    if( description == null) {
                        String msg = "Missing description argument for flag -d";
                        System.out.println(msg);
                        System.exit(1);
                    }
                    iarg++;
                    break;
                case "-u":
                    userCredentials = nextArg( args, ++iarg);
                    if( description == null) {
                        String msg = "Missing user credential argument for flag -u";
                        System.out.println(msg);
                        System.exit(1);
                    }
                    iarg++;
                    break;
                case "-h":
                    hostName = nextArg( args, ++iarg);
                    if( hostName == null) {
                        String msg = "Missing host name argument for flag -h";
                        System.out.println(msg);
                        System.exit(1);
                    }
                    iarg++;
                    break;
                default:
                    System.out.println("Unknown argument: " + args[iarg]);
                    printUsage();
                    System.exit(1);
            }
        }

        if( content == null) {
            System.out.println("Script not specified.");
            printUsage();
            System.exit(1);
        }

        if( label == null) {
            System.out.println("Script label not specified.");
            printUsage();
            System.exit(1);
        }

        if( version == null) {
            System.out.println("Script version not specified.");
            printUsage();
            System.exit(1);
        }

        if( hostName == null) {
            System.out.println("Host name not specified.");
            printUsage();
            System.exit(1);
        }

        try {
            int responseCode = uploader.upload( label, version, description, content, hostName, userCredentials);
            System.out.println( String.format( "Response code: %d", responseCode));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String nextArg( String[] args, int iarg) {
        return (iarg < args.length)? args[iarg]: null;
    }

    private static void printUsage() {
        System.out.println("uploadScript -h <host-name or IP> -s <path-to-script-file> -l <script's label> -v <script's version> [-d <script's description>] [-u <user-credentials]");
        System.out.println("\t<user-credentials> are formatted user:password. Default is admin:admin");
        System.out.println();
    }

    public int upload( String label, String version, String description, String content, String hostName, String userCredentials) throws IOException {
        return client.upload( label, version, description, content, hostName, userCredentials);
    }

}
