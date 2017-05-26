/*
 * dicom-edit6: org.nrg.dicom.dicomedit.functions.AbstractIndexedLabelFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dicom.dicomedit.functions;

import org.apache.commons.lang3.StringUtils;
import org.nrg.dicom.dicomedit.ScriptEvaluationException;
import org.nrg.dicom.mizer.variables.Value;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Provides the base functionality for DicomEdit functions that generate indexed labels.
 */
public abstract class AbstractIndexedLabelFunction extends ScriptFunction {
    public AbstractIndexedLabelFunction(String name, String nameSpace, String usage, String description) {
        super(name, nameSpace, usage, description);
    }

    @SuppressWarnings("unused")
    public AbstractIndexedLabelFunction(Properties properties) {
        super(properties);
    }

    @Override
    public Value execute(final List<Value> args) throws ScriptEvaluationException {
        final Value format = getFormat(args);
        return new Value() {
            public Object asObject() {
                try {
                    return valueFor(format.asString());
                } catch (ScriptEvaluationException e) {
                    throw new RuntimeException(e);
                }
            }

            public Boolean asBoolean() {
                return null;
            }

            public Integer asInteger() {
                return null;
            }

            public Double asDouble() {
                return null;
            }

            public String asString() {
                try {
                    return valueFor(format.asString());
                } catch (ScriptEvaluationException e) {
                    throw new RuntimeException(e);
                }
            }

            public List<Value> asValueList() {
                return null;
            }

            public boolean isDouble() {
                return false;
            }

            public boolean isScalar() {
                return true;
            }

            private String valueFor(final String format) throws ScriptEvaluationException {
                if (StringUtils.isBlank(format) || !format.contains("#")) {
                    return "";
                }
                final Matcher matcher = FORMAT_PATTERN.matcher(format);
                if (!matcher.matches()) {
                    throw new ScriptEvaluationException("An indexed pattern was specified but doesn't match the appropriate regular expression: " + format + " doesn't match " + FORMAT_REGEX);
                }

                final int indexLength = matcher.group("index").length();
                final NumberFormat formatter = new DecimalFormat(StringUtils.leftPad("", indexLength, "0"));
                final String formatString = matcher.group("open") + "%s" + matcher.group("close");
                for (int i = 0; true; i++) {
                    final String label = String.format(formatString, formatter.format(i));
                    if (isAvailable(label, args)) {
                        return label;
                    }
                }
            }
        };
    }

    protected abstract boolean isAvailable(final String label, final List<Value> args) throws ScriptEvaluationException;

    private Value getFormat(final List<? extends Value> values) throws ScriptEvaluationException {
        try {
            return values.get(0);
        } catch (IndexOutOfBoundsException e) {
            try {
                throw new ScriptEvaluationException(getClass().getField("name").get(null)
                                                    + " requires format argument");
            } catch (IllegalArgumentException | SecurityException | IllegalAccessException | NoSuchFieldException e1) {
                throw new RuntimeException(e1);
            }
        }
    }

    private static final String  FORMAT_REGEX   = "^(?<open>[^#]+)(?<index>[#]+)(?<close>.*)$";
    private static final Pattern FORMAT_PATTERN = Pattern.compile(FORMAT_REGEX);
}
