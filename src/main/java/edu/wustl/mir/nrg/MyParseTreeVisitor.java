package edu.wustl.mir.nrg;

import edu.wustl.mir.nrg.dicomObject.dcm4che2.DicomObject;
import org.antlr.v4.runtime.misc.ParseCancellationException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by drm on 12/6/15.
 */
public class MyParseTreeVisitor extends DE4BaseVisitor<Value> {

    private Map<String, Value> variables = new HashMap<String, Value>();
    private Map<String, String> pvtCreators = new HashMap<String, String>();
    private DicomObject dicomObject;

    public void setDicomObject( DicomObject dicomObject) {
        this.dicomObject = dicomObject;
    }

    @Override
    public Value visitScript(DE4Parser.ScriptContext ctx) {
        System.out.println("Encountered script.");
        for( int i = 0; i < ctx.statement().size(); i++) {
            System.out.println("visit statement " + i + ": " + ctx.statement(i));
            this.visit(ctx.statement(i));
        }
        return new Value(null);
    }

    @Override
    public Value visitStatement(DE4Parser.StatementContext ctx) {
        System.out.println("Encountered statement.");
        this.visit(ctx.getChild(0));
        return new Value(null);
    }

    @Override
    public Value visitInitialization(DE4Parser.InitializationContext ctx) {
        System.out.println("Encountered initialization.");
        String id = ctx.ID().getText();
        System.out.println("ID = " + id);
        Value value = visit(ctx.getChild(2));
        System.out.println("Value = " + value);
        variables.put(id,value);
        return value;
    }

    @Override
    public Value visitAssignment(DE4Parser.AssignmentContext ctx) {
        Value assignedValue = visit( ctx.value());
        String assignedString = assignedValue.asString();
        String lvalueString = visit(ctx.lvalue()).asString();
        System.out.println("Assignment: " + lvalueString + " = " + assignedString);

        dicomObject.assign( lvalueString, assignedValue);

        return assignedValue;
    }

    @Override
    public Value visitTag(DE4Parser.TagContext ctx) {
        return visit( ctx.getChild(0));
    }

    @Override
    public Value visitPublic_tag(DE4Parser.Public_tagContext ctx) {
        String group = ctx.PUBLIC_GROUP().getText();
        group = group.substring(1);  // strip leading '('
        String element = ctx.PUBLIC_ELEMENT().getText();
        element = element.substring(0, element.length()-1);  // strip trailing ')'

        int tag = (int) Long.parseLong( group + element, 16);
        String tagString = group + "," + element;
        Value value;
        if( ctx.getParent().getParent() instanceof DE4Parser.TagLvalueContext) {
            // if parent is lvalue, return the tag
             value = new Value( tagString);
//            value = new Value( tag);
        }
        else {
            // else, (parent is term), return the value at the tag.
            value = new Value( dicomObject.getString( tag));
        }

        return value;
    }

    @Override
    public Value visitPvt_tag(DE4Parser.Pvt_tagContext ctx) {
        String group = ctx.PVT_GROUP().getText();
        group = group.substring(1);  // strip leading '('
        String element = ctx.PVT_ELEMENT().getText();
        element = element.substring(0, element.length()-1);  // strip trailing ')'

        String pvtCreator = element.substring(1, element.indexOf("]"));
        String subindex = element.substring(element.indexOf("]"));

        String blockIndex;
        if( pvtCreators.containsKey(pvtCreator)) {
            blockIndex = pvtCreators.get(pvtCreator);
        }
        else {
            blockIndex = pvtCreators.put( pvtCreator, findPrivateBlockIndex( group, pvtCreator, dicomObject));
        }

        Value value;
        if( blockIndex == null) {
            value = new Value( null);
        }
        else {
            int tag = (int) Long.parseLong( group + blockIndex + subindex, 16);
            if( ctx.getParent().getParent() instanceof DE4Parser.TagLvalueContext) {
                // if parent is lvalue, return the tag
                value = new Value( tag);
            }
            else {
                // else, (parent is term), return the value at the tag.
                value = new Value( dicomObject.getString( tag));
            }
        }

        return value;
    }

    @Override
    public Value visitSequence(DE4Parser.SequenceContext ctx) {
        System.out.println("Encountered sequence.");
        int termCount = ctx.tag().size();
        StringBuilder sb = new StringBuilder();
        for( int i = 0; i < termCount; i++) {
            String tagString = visit( ctx.tag().get(i)).asString();
            sb.append(tagString).append(",");
        }
        return new Value( sb.substring(0,sb.length()-1));
    }

    @Override
    public Value visitFunctionTerm(DE4Parser.FunctionTermContext ctx) {
        System.out.println("Encountered function term.");
        String functionName = ctx.function().ID().getText();
        Value termListValue = visit( ctx.function().termlist());
        List<Value> args = termListValue.asValueList();
        Value value = evaluateFunction( functionName, args);
        System.out.println("Function is " + value.asString());
        return value;
    }

    @Override
    public Value visitTermlist(DE4Parser.TermlistContext ctx) {
        System.out.println("Encountered term list.");
        int termCount = ctx.term().size();
        List<Value> values = new ArrayList<Value>();
        for( int i = 0; i < termCount; i++) {
            values.add( visit( ctx.term().get(i)));
        }
        return new Value( values);
    }

    @Override
    public Value visitValue(DE4Parser.ValueContext ctx) {
        return this.visit(ctx.getChild(0));
    }

    @Override
    public Value visitStringTerm(DE4Parser.StringTermContext ctx) {
        String str = ctx.getText();
        // strip quotes
        str = str.substring(1, str.length() - 1).replace("\"\"", "\"");
        return new Value(str);
    }

    @Override
    public Value visitIdTerm(DE4Parser.IdTermContext ctx)  {
        System.out.println("Encountered idTerm.");
        String id = ctx.ID().getText();
        if( variables.containsKey(id)) {
            return variables.get( id);
        }
        else {
            throw new ParseCancellationException("Unknown variable: " + id);
        }
    }

    @Override
    public Value visitTagLvalue(DE4Parser.TagLvalueContext ctx) {
//        ctx.tag().
        return super.visitTagLvalue(ctx);
    }

    private Value evaluateFunction(String functionName, List<Value> args) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        sb.append( functionName);
        for (Value arg : args) {
            sb.append(",");
            sb.append(arg.asString());
        }
        sb.append("]");
        return new Value( sb.toString());
    }

    private String findPrivateBlockIndex( String group, String pvtCreator, DicomObject dicomObject) {
        String blockIndex = null;
        int groupTag = (int) Long.parseLong( group, 16);
        groupTag = groupTag * 0x10000;

        for( int i = 16; i < 256; i++) {
            int tag = groupTag + i;
            if( pvtCreator.equals( dicomObject.getString( tag))) {
                blockIndex = Integer.toHexString( i);
                break;
            }
        }

        return blockIndex;
    }
}
