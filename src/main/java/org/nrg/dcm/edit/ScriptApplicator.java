package org.nrg.dcm.edit;

import org.nrg.dcm.edit.dicomObject.dcm4che2.DicomObject;
import org.antlr.v4.runtime.ANTLRInputStream;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.TokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class ScriptApplicator {
    private MyParseTreeVisitor visitor;
    private ParseTree tree;

    public ScriptApplicator(InputStream in) throws IOException {

        DE6Lexer lexer;
        try {
            ANTLRInputStream ais = new ANTLRInputStream(in);
            lexer = new DE6Lexer( ais);
        }
        finally {
            if( in != null) in.close();
        }

        TokenStream tokenStream = new CommonTokenStream(lexer);
        DE6Parser parser = new DE6Parser(tokenStream);
        parser.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine, String msg, RecognitionException e) {
                throw new IllegalStateException("failed to parse at line " + line + " due to " + msg, e);
            }
        });

        visitor = new MyParseTreeVisitor();
        tree = parser.script();
        System.out.println("parse ok");
    }

    public DicomObject apply( File file) throws IOException {
        DicomObject dicomObject = new DicomObject( file);
        return apply( dicomObject);
    }

    public DicomObject apply( InputStream is) throws IOException {
        DicomObject dicomObject = new DicomObject( is);
        return apply( dicomObject);
    }

    public DicomObject apply( DicomObject dicomObject) {

        visitor.setDicomObject( dicomObject);
        visitor.visit(tree);
        return dicomObject;
    }

    private static File mapFileName(File f) {
        final String presuffix = "-mod";
        final File dir = f.getParentFile();
        final StringBuilder name = new StringBuilder(f.getName());
        final int presuffixLoc = name.lastIndexOf(".");
        if (presuffixLoc < 0) {
            name.append(presuffix);
        } else {
            name.insert(presuffixLoc, presuffix);
        }
        return new File(dir, name.toString());
    }

    public Value getVariable( String name) {
        Variable variable = visitor.getVariable( name);
        return (variable == null)? null: variable.getValue();
    }

    /**
     * Maximum tag value potentially required for or modified by this operation.
     *
     * Punt for now and assume everything up to Pixel Data is allowed.
     *
     * @return
     */
    public long getTopTag() {
        return 0x7FE00010 - 1;
    }

    /**
     * Apply the script to the provided dcm4che2 dicom object.
     *
     * This is for backwards compatibility with anonymize package.
     * @param matchFile  TODO:  What is this? Ignored for now.
     * @param dicomObject
     * @throws IOException
     */
    public void apply( File matchFile, org.dcm4che2.data.DicomObject dicomObject) throws IOException {
//        try (FileInputStream fis = new FileInputStream( scriptFile)) {
//            ScriptApplicator applicator = new ScriptApplicator( fis);
//            DicomObject de_dobj = new DicomObject( dicomObject);
//            applicator.apply( de_dobj);
//        }
            DicomObject de_dobj = new DicomObject( dicomObject);
            apply( de_dobj);
    }

    /**
     * Return a map with variables.
     *
     * For compatibility with anonymize package which hardcodes use of dcm4che2.
     *
     * @return
     */
    public Map<String, Variable> getVariables() {
        return visitor.getVariables();
//        Map<String, Variable> map = new HashMap<>();
//
//        for( String name: visitor.getVariables().keySet()) {
//            Value value = visitor.getVariable(name);
//            Variable variable = new ScriptReferencedVariable(name);
//            map.put(name, variable);
//        }
//        return map;
    }

    /**
     * Set a variable.
     *
     * TODO: will want a "Variable" version too?
     *
     * @param name
     * @param value
     */
    public void setVariable( String name, String value) {
        visitor.setVariable( name, new Value( value));
    }

    public static void main(final String args[]) {
        final ScriptApplicator applicator;

        try {
            try (InputStream is = (0 == args.length || "-".equals(args[0]) ? System.in : new FileInputStream(args[0]))) {
//            try (InputStream is = new ByteArrayInputStream("(0080,1110)/(0010,0010)/(0019,[SIEMENS]10) := (0010,0020)\n".getBytes())) {
//            try (InputStream is = new ByteArrayInputStream("(0080,1110)[0]/(0010,0010)[0]/(0019,[SIEMENS]10) := (0010,0020)\n".getBytes())) {
//            try (InputStream is = new ByteArrayInputStream("(0080,1110)[0]/(0010,0010)[0]/(0019,[SIEMENS]10) := (0054,0410)[0]/(0054,0412)[0]/(0008,0105)\n".getBytes())) {
//            try (InputStream is = new ByteArrayInputStream("(0008,0020) ~ \"20\\\\d\\\\d\\\\d\\\\d\\\\d\\\\d\" : (0010,4000) := \"Session 20XX\"\n".getBytes())) {
                applicator = new ScriptApplicator(is);
            }

            for (int i = 1; i < args.length; i++) {
                final File f = new File(args[i]);
                try (FileOutputStream out = new FileOutputStream(mapFileName(f))) {
                    applicator.apply( f).write(out);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
