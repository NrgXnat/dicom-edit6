package org.nrg.dcm.edit;

import org.nrg.dcm.edit.dicomObject.dcm4che2.DicomObject;
import org.nrg.dcm.edit.functions.FunctionManager;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.misc.ParseCancellationException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by drm on 12/6/15.
 */
public class MyParseTreeVisitor extends DE6ParserBaseVisitor<Value> {

    private Map<String, Variable> variables = new HashMap<String, Variable>();
    private DicomObject dicomObject;

    public void setDicomObject( DicomObject dicomObject) {
        this.dicomObject = dicomObject;
    }

    public Map<String, Variable> getVariables() {
        return variables;
    }

    public void setVariable( String name, Value value) {
        Variable variable = getVariable( name);
        if( variable == null) {
            variable = new ScriptReferencedVariable( name);
        }
        variable.setValue( value);
        variables.put( name, variable);
    }

    public Variable getVariable( String name) {
        return variables.get( name);
    }

    @Override
    public Value visitScript(DE6Parser.ScriptContext ctx) {
        System.out.println("Encountered script.");
        for( int i = 0; i < ctx.statement().size(); i++) {
            System.out.println("visit statement " + i + ": " + ctx.statement(i).getText());
            this.visit(ctx.statement(i));
        }
        return new Value(null);
    }

    @Override
    public Value visitStatement(DE6Parser.StatementContext ctx) {
        System.out.println("Encountered statement.");
        this.visit(ctx.getChild(0));
        return new Value(null);
    }

    @Override
    public Value visitInitialization(DE6Parser.InitializationContext ctx) {
        System.out.println("Encountered initialization.");
        String id = ctx.ID().getText();
        System.out.println("ID = " + id);
        Value value = visit(ctx.getChild(2));
        System.out.println("Value = " + value);
        variables.put(id, new ScriptReferencedVariable(id, value));
        return value;
    }

    @Override
    public Value visitDescribeNamedVariable(DE6Parser.DescribeNamedVariableContext ctx) {
        String name = ctx.ID().getText();
        Variable variable = getVariable( name);
        if( variable == null) {
            variable = new ScriptReferencedVariable( name);
            variables.put( name, variable);
        }
        String description = extractString(ctx.DESCRIBE().toString());
        variable.setDescription( description);
        return new Value( description);
    }

    @Override
    public Value visitDescibeHiddenVariable(DE6Parser.DescibeHiddenVariableContext ctx) {
        String name = ctx.ID().getText();
        Variable variable = getVariable( name);
        if( variable == null) {
            variable = new ScriptReferencedVariable( name);
            variables.put( name, variable);
        }
        String hiddenToken = extractString(ctx.HIDDEN_TOKEN().toString());
        variable.setIsHidden( true);
        return new Value( true);
    }

    @Override
    public Value visitExport(DE6Parser.ExportContext ctx) {
        String name = ctx.ID().getText();
        Variable variable = getVariable( name);
        if( variable == null) {
            variable = new ScriptReferencedVariable( name);
            variables.put( name, variable);
        }
        String exportString = extractString(ctx.STRING().toString());
        variable.setExportField( exportString);
        return new Value( exportString);
    }

    @Override
    public Value visitAssignment(DE6Parser.AssignmentContext ctx) {
        Value assignedValue = visit( ctx.value());
        String assignedString = assignedValue.asString();

        Value lvalue = visit(ctx.lvalue());
        TagPath tp = (TagPath) lvalue.asObject();

        dicomObject.assign( tp, assignedString);

//        String lvalueString = visit(ctx.lvalue()).asString();
//        System.out.println("Assignment: " + lvalueString + " = " + assignedString);

//        if( ctx.lvalue() instanceof DE4Parser.PublicTagLvalueContext) {
//            DE4Parser.PublicTagLvalueContext cx = (DE4Parser.PublicTagLvalueContext) ctx.lvalue();
//            Value v = visit(cx.public_tag());
//
//            int tag = v.asInteger();
//            dicomObject.assign( tag, assignedValue);
//            System.out.println("Assignment, public tag: " + TagUtils.toString(tag) + " = " + assignedString);
//        }
//        else if( ctx.lvalue() instanceof DE4Parser.PvtTagLvalueContext) {
//            DE4Parser.PvtTagLvalueContext cx = (DE4Parser.PvtTagLvalueContext) ctx.lvalue();
//            Value v = visit(cx.pvt_tag());
//
//            int tag = v.asInteger();
//            dicomObject.assign( tag, assignedValue);
//            System.out.println("Assignment, private tag: " + TagUtils.toString(tag) + " = " + assignedString);
//        }
        if( ctx.lvalue() instanceof DE6Parser.TagpathLvalueContext) {
            DE6Parser.TagpathLvalueContext cx = (DE6Parser.TagpathLvalueContext) ctx.lvalue();
            DE6Parser.TagpathContext tagpathContext = cx.tagpath();

            Value v = visit(tagpathContext);

//            int[] tags = new int[tagContexts.size()];
//
//            for( int i = 0; i < tags.length; i++) {
//                Value v = visit(tagContexts.get(i));
//                tags[i] = v.asInteger();
//                System.out.println(v);
//            }

            StringBuilder sb = new StringBuilder();
//            for( DE4Parser.TagContext c: tagContexts) {
//                sb.append(c.getText());
//            }

//            dicomObject.assign( tags, assignedValue);
//            System.out.println("Assignment, sequence: " + sb + " = " + assignedString);
        }
        else {
            System.out.println("Unimplemented assignment context: " + ctx);
        }

        return assignedValue;
    }

//    @Override
//    public Value visitTagpath( DE4Parser.TagpathContext ctx) {
//        List<DE4Parser.TagpathelementContext> tpectx = ctx.tagpathelement();
//        for( DE4Parser.TagpathelementContext c: tpectx) {
//            Value v = visit( c);
//        }
//
//        return null;
//    }

    @Override
    public Value visitTag(DE6Parser.TagContext ctx) {
        return visit( ctx.getChild(0));
    }

    @Override
    public Value visitTagpath(DE6Parser.TagpathContext ctx) {
        TagPath tp = new TagPath();
        List<DE6Parser.Seq_elementContext> seq_elementContexts = ctx.seq_element();
        for(DE6Parser.Seq_elementContext sctx: seq_elementContexts) {
            Value v = visit(sctx);
            tp.addTag( (Tag) v.asObject());
        }
        if( ctx.element() != null) {
            Value v = visit( ctx.element());
            tp.addTag( (Tag) v.asObject());
        }
        else {
            System.out.println("TagPath must include an element");
        }
        return new Value( tp);
    }

    @Override
    public Value visitSeq_element(DE6Parser.Seq_elementContext ctx) {
        Tag tag;
        if( ctx.element() != null) {
            Tag t = (Tag) visit(ctx.element()).asObject();
            String itemNumberString = null;
            if (ctx.itemnumber() != null) {
                itemNumberString = visit(ctx.itemnumber()).toString();
            }
            tag = new TagSequence(t, itemNumberString);
        }
        else {
            tag = (Tag) visit(ctx.seq_wildcard()).asObject();
        }
        return new Value( tag);
    }

    @Override
    public Value visitSeq_wildcard(DE6Parser.Seq_wildcardContext ctx) {
        String s = ctx.getText();
        return new Value( new TagSequenceWildcard( s));
    }

    @Override
    public Value visitItemnumber(DE6Parser.ItemnumberContext ctx) {
        Value value;
        if( ctx.INTEGER() != null) {
            value = new Value( ctx.INTEGER().getText());
        }
        else if( ctx.ITEM_WILDCARD() != null) {
            value = new Value( ctx.ITEM_WILDCARD().getText());
        }
        else {
            value = new Value();
        }
        return value;
    }

    private boolean isLValueContext(ParserRuleContext ctx) {
        boolean b = false;
        do {
            if( ctx instanceof DE6Parser.LvalueContext) {
                b = true;
                break;
            }
        } while (( ctx = ctx.getParent()) != null);
        return b;
    }

    @Override
    public Value visitPublic_tag(DE6Parser.Public_tagContext ctx) {
        String group = ctx.PUBLIC_GROUP().getText();
        group = group.substring(1);  // strip leading '('
        String element = ctx.PUBLIC_ELEMENT().getText();
        element = element.substring(0, element.length()-1);  // strip trailing ')'

        TagPublic t = new TagPublic( group, element);
        return new Value( t);
    }

    /**
     * This hard codes some of the syntax which ain't a good thing.
     * TODO: figure out how to not need the grouping characters in the parser or how to grab those characters by
     * reference.
     *
     * @param ctx
     * @return
     */
    @Override
    public Value visitPvt_tag(DE6Parser.Pvt_tagContext ctx) {
        String group = ctx.PVT_GROUP().getText();
        group = group.substring(1);  // strip leading '('
        String element = ctx.PVT_ELEMENT().getText();
        element = element.substring(0, element.length()-1);  // strip trailing ')'
        String pvtCreatorID = element.substring(1, element.indexOf("}"));
        String subindex = element.substring(element.indexOf("}")+1);

        TagPrivate t = new TagPrivate(group, pvtCreatorID, subindex);
        return new Value( t);
    }

    /**
     * Map the private tag context into a private tag in block 00. This "generic"
     * private tag will then need to be resolved into its actual block in the dicom object.
     *
     * @param ctx
     * @return
     */
    private int getGenericPrivateTag( DE6Parser.Pvt_tagContext ctx) {
        String group = ctx.PVT_GROUP().getText();
        group = group.substring(1);  // strip leading '('
        String element = ctx.PVT_ELEMENT().getText();
        element = element.substring(0, element.length()-1);  // strip trailing ')'

        String subindex = element.substring(element.indexOf("]")+1);

        int tag = Integer.parseInt( group + "00" + subindex, 16);
        return tag;
    }

    private String getPrivateTagCreatorID( DE6Parser.Pvt_tagContext ctx) {
        String element = ctx.PVT_ELEMENT().getText();

        String pvtCreator = element.substring(1, element.indexOf("]"));

        return pvtCreator;
    }

//    @Override
//    public Value visitPvtTagLvalue(DE4Parser.PvtTagLvalueContext ctx) {
//        int tag = getGenericPrivateTag( ctx.pvt_tag());
//        String pvtCreator = getPrivateTagCreatorID( ctx.pvt_tag());
//        tag = dicomObject.resolvePrivateTag( tag, pvtCreator, true);
////        if( tag == -1) {
////            tag = dicomObject.createPrivateTag( tag, pvtCreator);
////        }
//        return new Value( tag);
//    }

//    @Override
//    public Value visitSequence(DE4Parser.SequenceContext ctx) {
//        System.out.println("Encountered sequence.");
//        int termCount = ctx.tag().size();
//        StringBuilder sb = new StringBuilder();
//        for( int i = 0; i < termCount; i++) {
//            String tagString = visit( ctx.tag().get(i)).asString();
//            sb.append(tagString).append(",");
//        }
//        return new Value( sb.substring(0,sb.length()-1));
//    }

    @Override
    public Value visitFunctionTerm(DE6Parser.FunctionTermContext ctx) {
        Value value;
        String functionName = null;
        try {
            System.out.println("Encountered function term.");
            functionName = ctx.function().ID().getText();
            DE6Parser.TermlistContext c = ctx.function().termlist();
            Value termListValue = (c == null)? new Value( new ArrayList<Value>()): visit( ctx.function().termlist());
            List<Value> args = termListValue.asValueList();
            value = evaluateFunction(functionName, args);
            System.out.println("Function " + functionName + " = " + value.asString());
        }
        catch( ScriptEvaluationException e) {
            System.out.println( "Error evaluating " + ("null".equals(functionName)? "unknown": functionName));
            System.out.println( e.getMessage());
            value = Value.VOID;
        }
        return value;
    }

    @Override
    public Value visitTermlist(DE6Parser.TermlistContext ctx) {
        System.out.println("Encountered term list.");
        List<Value> values = new ArrayList<Value>();
        int termCount = ctx.term().size();
        for (int i = 0; i < termCount; i++) {
            values.add(visit(ctx.term().get(i)));
        }
        return new Value( values);
    }

    @Override
    public Value visitValue(DE6Parser.ValueContext ctx) {
        return this.visit(ctx.getChild(0));
    }

    @Override
    public Value visitStringTerm(DE6Parser.StringTermContext ctx) {
        String str = ctx.getText();
        // strip quotes
        str = str.substring(1, str.length() - 1).replace("\"\"", "\"");
        return new Value(str);
    }

    @Override
    public Value visitIdTerm(DE6Parser.IdTermContext ctx)  {
        System.out.println("Encountered idTerm.");
        String id = ctx.ID().getText();
        if( variables.containsKey(id)) {
            return variables.get( id).getValue();
        }
        else {
            throw new ParseCancellationException("Unknown variable: " + id);
        }
    }

    @Override
    public Value visitNumberTerm(DE6Parser.NumberTermContext ctx) {
        return new Value( ctx.getText());
    }

    @Override
    public Value visitTagPathTerm(DE6Parser.TagPathTermContext ctx) {
        Value vtp = visit(ctx.tagpath());
        TagPath tp = (TagPath) vtp.asObject();
        Value v;
        if( tp.isSingular()) {
            v = new Value( dicomObject.getString(tp));
        }
        else {
            System.out.println( "Path to multiple tags not allowed as term: " + tp.toString());
            v = Value.VOID;
        }
        return v;
    }

    private Value evaluateFunction(String functionName, List<Value> args) throws ScriptEvaluationException {
        FunctionManager functionManager = FunctionManager.getInstance();
        Value v = functionManager.execute( functionName, args);
        return v;
    }

    @Override
    public Value visitDeletion(DE6Parser.DeletionContext ctx) {

        Value lvalue = visit(ctx.lvalue());
        TagPath tp = (TagPath) lvalue.asObject();

        dicomObject.delete( tp);

//        Value value;
//        if( ctx.lvalue() instanceof DE4Parser.PublicTagLvalueContext) {
//            DE4Parser.PublicTagLvalueContext cx = (DE4Parser.PublicTagLvalueContext) ctx.lvalue();
//            Value v = visit(cx.public_tag());
//
//            int tag = v.asInteger();
//            dicomObject.delete( tag);
//            System.out.println("Delete, public tag: " + TagUtils.toString(tag));
//            value  = new Value(TagUtils.toString(tag));
//        }
//        else if( ctx.lvalue() instanceof DE4Parser.PvtTagLvalueContext) {
//            DE4Parser.PvtTagLvalueContext cx = (DE4Parser.PvtTagLvalueContext) ctx.lvalue();
//            Value v = visit(cx.pvt_tag());
//
//            int tag = v.asInteger();
//            dicomObject.delete( tag);
//            System.out.println("Delete, private tag: " + TagUtils.toString(tag));
//            value  = new Value(TagUtils.toString(tag));
//        }
////        else if( ctx.lvalue() instanceof DE4Parser.SequeneLvalueContext) {
////            DE4Parser.SequeneLvalueContext cx = (DE4Parser.SequeneLvalueContext) ctx.lvalue();
////            List<DE4Parser.TagContext> tagContexts = cx.sequence().tag();
////
////            int[] tags = new int[tagContexts.size()];
////
////            for( int i = 0; i < tags.length; i++) {
////                Value v = visit(tagContexts.get(i));
////                tags[i] = v.asInteger();
////                System.out.println(v);
////            }
////
////            StringBuilder sb = new StringBuilder();
////            for( DE4Parser.TagContext c: tagContexts) {
////                sb.append(c.getText());
////            }
////
////            dicomObject.delete( tags);
////            System.out.println("Delete, sequence: " + sb);
////            value  = new Value( sb.toString());
////        }
//        else {
//            System.out.println("Unimplemented delete context: " + ctx);
//            value = Value.VOID;
//        }
//
        return Value.VOID;
    }

    @Override
    public Value visitConstraint(DE6Parser.ConstraintContext ctx) {
        List<DE6Parser.ConditionContext> conditions = ctx.condition();
        boolean doAction = true;
        for( DE6Parser.ConditionContext conditionContext: conditions) {
            Value v = visit(conditionContext);
            if( v.asBoolean() == false) {
                doAction = false;
                break;
            }
        }

        Value value = Value.VOID;
        if( doAction) {
            DE6Parser.StatementContext statementContext = (DE6Parser.StatementContext) ctx.getParent();
            value = visit( statementContext.action());
        }
        return value;
    }

//    @Override
//    public Value visitConstraint(DE4Parser.ConstraintContext ctx) {
//        DE4Parser.ConditionContext conditionContext= ctx.condition();
//        boolean doAction = visit(conditionContext).asBoolean();
//
//        Value value = Value.VOID;
//        if( doAction) {
//            DE4Parser.StatementContext statementContext = (DE4Parser.StatementContext) ctx.getParent();
//            value = visit( statementContext.action());
//        }
//        return value;
//    }

    @Override
    public Value visitCondition(DE6Parser.ConditionContext ctx) {
        String op = ctx.conditionOperator().getText();
        String s1 = visit(ctx.value(0)).asString();
        String s2 = visit(ctx.value(1)).asString();
        Value v;
        switch (op) {
            case "=":
                v = new Value( s1.equals(s2));
                break;
            case "~":
                v = new Value( s1.matches(s2));
                break;
            default:
                v = new Value(false);
                System.out.println("Unknown conditional operator: " + op);
        }
        return v;
    }

    /**
     * Remove surrounding quotes.
     *
     * TODO: remove internal escaped quotes.
     *
     * @param s
     * @return
     */
    private static String extractString( String s) {
        final StringBuilder sb = new StringBuilder(s);

        sb.deleteCharAt(0); // remove leading and trailing quotes
        sb.deleteCharAt(sb.length() - 1);
        return sb.toString();
    }

}
