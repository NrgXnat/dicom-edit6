/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.GetURLFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import org.nrg.dicom.dicomedit.ScriptEvaluationException;
import org.nrg.dicom.dicomedit.Value;

import org.nrg.dicom.dicomedit.functions.utils.IHttpClient;
import org.nrg.dicom.dicomedit.functions.utils.HttpClient;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;

/**
 * Created by drm on 4/24/16.
 */
public class GetURLScriptFunction extends ScriptFunction {

    public GetURLScriptFunction() {
        super("getURL", ScriptFunction.DEFAULT_NAMESPACE,"Usage: ", "Description: ");
    }

    @Override
    public Value execute(List<Value> values) throws ScriptEvaluationException {
        String url = values.get(0).asString();
        try {
            final String response = getHttpClient().request(new URL(url));
            if (response == null) {
                throw new ScriptEvaluationException("Empty response from external webservice: " + url);
            }
            return new Value( response.trim());
        } catch (MalformedURLException e) {
            throw new ScriptEvaluationException("Improper URL: " + url);
        } catch (IOException e) {
            throw new ScriptEvaluationException("Error connecting to external webservice: " + url, e);
        }
    }

    // expose as protected so test case can override the implementation
    protected IHttpClient getHttpClient() {
        return new HttpClient();
    }

}
