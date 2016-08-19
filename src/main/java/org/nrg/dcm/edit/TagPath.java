package org.nrg.dcm.edit;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Created by drm on 5/17/16.
 */
public class TagPath {
    private final List<Tag> tags;
    private String path;
    private String regex;

    private static final String VERBATIM_MODE_CHAR = "\"";
    private static final String ITEMNUMBER_WILDCARD_CHAR = "%";

    public TagPath( TagPath path) {
        this( path.getTags());
    }

    public TagPath() {
        this( new ArrayList<Tag>());
    }

    public TagPath( List<Tag> tags) {
//        this.tags = tags;
        this.tags = new ArrayList<>(tags);
        this.path = null;
        this.regex = null;
    }

    public TagPath(Tag tag) {
        this();
        tags.add(tag);
    }

    public TagPath addTag(Tag tag) {
        path = null;
        regex = null;
        tags.add( tag);
        return this;
    }

    public void addTags( List<Tag> tags) {
        path = null;
        regex = null;
        this.tags.addAll( tags);
    }

    public List<Tag> getTags() {
        return tags;
    }

    public Tag getLastTag() {
        return (tags.size() > 0)? tags.get(tags.size()-1): null;
    }

    /**
     * Return the tag path as an array of integers.
     *
     * [[sequence-tag, item-number] ...] tag
     * Private tags are in the default block.  It is expected that the  private tags will be resolved correctly
     * in the context of a specific dicom object.
     *
     * @return tag path as int array.
     */
    public int[] getTagsAsArray() {
        List<Integer> tagList = new ArrayList<>();

        for( Tag t: tags) {
            if( t instanceof TagSequence) {
                TagSequence ts = (TagSequence) t;
                tagList.add( ts.getTag().asInt());
                tagList.add( ts.getItemNumberAsInt());
            }
            else {
                tagList.add( t.asInt());
//                tagArray.add( 0);
            }
        }

//        int[] array = tagList.stream().mapToInt(i->i).toArray();
        int[] array = copyListToArray( tagList);
        return array;
    }

    /**
     * convert a list of Integers into an int array.
     *
     * This can be done more concisely and generically with 1.8 features.
     * {@code
     *     int[] array = integerList.stream().mapToInt(i->i).toArray();
     * }
     *
     * @param integerList
     * @return  int array.
     */
    static public int[] copyListToArray( List<Integer> integerList) {
        int[] intArray = new int[integerList.size()];
        for( int i = 0; i < integerList.size(); i++) {
            intArray[i] = integerList.get(i);
        }
        return intArray;
    }

    public String getPath() {
        if( path == null) {
            StringBuilder sb = new StringBuilder();
            for (Tag t : tags) {
                sb.append( t.asString()).append(Tag.SEQUENCE_TAG_SEPARATOR);
            }
            if (sb.length() > 0) sb.deleteCharAt(sb.length() - 1);
            path = sb.toString();
        }
        return path;
    }

    public int size() {
        return tags.size();
    }

//    public int getTag(int i) {
//        return tags.get(i).asInteger();
//    }

    public String getRegex() {
        if (regex == null) regex = computeRegex();
        return regex;
    }

    public boolean isMatch(TagPath testpath) {
        if (regex == null) {
            regex = computeRegex();
        }
        return testpath.getPath().matches(regex);
    }

    public boolean isSingular() {
        boolean singular = true;
        for( Tag t: tags) {
            if ( ! t.isSingular()) {
                singular = false;
                break;
            }
        }
        return singular;
    }

    private String computeRegex() {
        StringBuilder sb = new StringBuilder();
        String[] tokens = getPath().split(VERBATIM_MODE_CHAR);
        for( int i = 0; i < tokens.length; i++) {
            if( i % 2 == 0) {
                sb.append( computeRegex( tokens[i]));
            }
            else {
                sb.append(Pattern.quote( VERBATIM_MODE_CHAR + tokens[i] + VERBATIM_MODE_CHAR));
            }
        }
        return sb.toString();
    }

    private String computeRegex(String s) {
        StringBuilder sb = new StringBuilder();
        char[] chars = s.toCharArray();
        for (char c: chars) {
            switch (c) {
                case '.':
                    sb.append("([0-9a-fA-F]{8}(\\[[0-9]+\\])?\\/){1}");
                    break;
                case '?':
                    sb.append("([0-9a-fA-F]{8}(\\[[0-9]+\\])?\\/)?");
                    break;
                case '*':
                    sb.append("([0-9a-fA-F]{8}(\\[[0-9]+\\])?\\/)*");
                    break;
                case '+':
                    sb.append("([0-9a-fA-F]{8}(\\[[0-9]+\\])?\\/)+");
                    break;
                case '/':
                    break;
                case 'X':
                case 'x':
                    sb.append("[0-9a-fA-F]");
                    break;
                case '#':
                    sb.append("[13579bdfBDF]");
                    break;
                case '@':
                    sb.append("[02468aceACE]");
                    break;
                case '%':
                    sb.append("[0-9]+");
                    break;
                case '[':
                    sb.append("\\[");
                    break;
                case ']':
                    sb.append("\\]\\/");
                    break;
                default:
                    sb.append(c);
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return getPath();
    }

    private static boolean assertTrue(boolean b) {
        return b;
    }

    private static boolean assertFalse(boolean b) {
        return !b;
    }

    private static String assertTrueOutcome(boolean b) {
        return "assert true " + (assertTrue(b) ? "passes." : "fails.");
    }

    private static String assertFalseOutcome(boolean b) {
        return "assert false " + (assertFalse(b) ? "passes." : "fails.");
    }

    public static void main(String[] args) {
//        Tag[] foo = {new TagPublic("",""),new TagPublic("","")};
//        List<Tag> tags = Arrays.asList( foo);
//        String scriptPathString = "00100010";
//        String testPathString = "00100010";
//        TagPath path = new TagPath(scriptPathString);
//        TagPath testPath = new TagPath(testPathString);
//
//        System.out.println("base: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//
//        scriptPathString = "0010001x";
//        testPathString = "00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "001000@0";
//        testPathString = "00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertFalseOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "00100#10";
//        testPathString = "00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertFalseOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "00801110[0]/00100010";
//        testPathString = "00801110[0]/00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "00801110[0]/00080240[2]/00100010";
//        testPathString = "00801110[0]/00080240[2]/00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "00801110[%]/00100010";
//        testPathString = "00801110[666]/00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "*/00100010";
//        testPathString = "00801110[666]/00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "*/00100010";
//        testPathString = "00801110[666]/11111111[0]/00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "*/00100010";
//        testPathString = "00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "+/00100010";
//        testPathString = "00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertFalseOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "+/00100010";
//        testPathString = "22223333[1]/00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "+/00100010";
//        testPathString = "22223333[1]/22222222[0]/00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "./00100010";
//        testPathString = "00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertFalseOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "./00100010";
//        testPathString = "22223333[1]/00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "./00100010";
//        testPathString = "22223333[1]/22222222[0]/00100010";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertFalseOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "0019\"SIEMENS MR HEADER\"14";
//        testPathString = "0019\"SIEMENS MR HEADER\"14";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "0019\"SIEMENS MR\\=HEADER\"14";
//        testPathString = "0019\"SIEMENS MR\\=HEADER\"14";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "0019\"SIEMENS.? MR\\=HEADER\"14";
//        testPathString = "0019\"SIEMENS.? MR\\=HEADER\"14";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));
//
//        scriptPathString = "*/08401110[%]/0019\"SIEMENS MR HEADER\"xx";
//        testPathString = "08401110[2]/08401110[100]/0019\"SIEMENS MR HEADER\"14";
//        path = new TagPath(scriptPathString);
//        testPath = new TagPath(testPathString);
//
//        System.out.println("\nbase: " + scriptPathString);
//        System.out.println("regex: " + path.getRegex());
//        System.out.println("test: " + testPathString);
//        System.out.println("match = " + assertTrueOutcome(path.isMatch(testPath)));

    }

}
