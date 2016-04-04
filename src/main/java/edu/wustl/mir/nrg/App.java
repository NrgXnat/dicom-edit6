package edu.wustl.mir.nrg;

import org.antlr.v4.runtime.ANTLRInputStream;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.TokenStream;
import org.antlr.v4.runtime.misc.ParseCancellationException;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.dcm4che2.data.DicomObject;
import org.dcm4che2.io.DicomInputStream;

import java.io.File;
import java.io.IOException;

public class App
{
    public static void main(String[] args) throws RecognitionException, IOException {
//        CharStream stream =
//                new ANTLRStringStream("program XLSample1 =\r\n" +
//                        "/*\r\n" +
//                        "	constant one : Integer := 1;\r\n" +
//                        "	constant two : Integer := 2 * 3;\r\n" +
//                        "	var x,         y, z : Integer := 42;\r\n" +
//                        "*/\r\n" +
//                        "\r\n" +
//                        "	procedure foo() =\r\n" +
//                        "		var x : Integer := 2;\r\n" +
//                        "	begin\r\n" +
//                        "	end foo.\r\n" +
//                        "	procedure fee(y : Integer) =\r\n" +
//                        "		var x : Integer := 2;\r\n" +
//                        "	begin\r\n" +
//                        "	end fee.\r\n" +
//                        "	function fie(y : Integer) : Integer =\r\n" +
//                        "		var x : Integer := 2;\r\n" +
//                        "	begin\r\n" +
//                        "		return y;\r\n" +
//                        "	end fie.\r\n" +
//                        "begin\r\n" +
//                        "end XLSample1.");
        DE4Lexer lexer = new DE4Lexer(new ANTLRInputStream(App.class.getClassLoader().getResourceAsStream("dicomedit.script.example")));
//        TLexer lexer = new TLexer(stream);
        TokenStream tokenStream = new CommonTokenStream(lexer);
        DE4Parser parser = new DE4Parser(tokenStream);
        parser.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine, String msg, RecognitionException e) {
                throw new IllegalStateException("failed to parse at line " + line + " due to " + msg, e);
            }
        });

        ParseTreeWalker walker = new ParseTreeWalker();
        MyParseTreeVisitor visitor = new MyParseTreeVisitor();
        ParseTree tree = parser.script();
        System.out.println("parse ok");

        try {
            DicomInputStream dis = new DicomInputStream( App.class.getClassLoader().getResourceAsStream("data/242.dcm"));
            DicomObject dicomObject = dis.readDicomObject();
            visitor.setDicomObject( dicomObject);
            visitor.visit(tree);
        }
        catch (ParseCancellationException e) {
            System.out.println("We choked with " + e.getMessage());
            e.printStackTrace();;
        }

    }
}
