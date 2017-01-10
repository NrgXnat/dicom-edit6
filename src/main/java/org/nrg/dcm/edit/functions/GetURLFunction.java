/*
 * DicomEdit: org.nrg.dcm.edit.functions.GetURLFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dcm.edit.functions;

import org.nrg.dcm.edit.ScriptEvaluationException;
import org.nrg.dcm.edit.Value;

import org.nrg.dcm.edit.functions.utils.IHttpClient;
import org.nrg.dcm.edit.functions.utils.HttpClient;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;

/**
 * Created by drm on 4/24/16.
 */
public class GetURLFunction implements Function {

    @Override
    public String getName() {
        return "getURL";
    }

    @Override
    public String getUsage() { return "Usage";}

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
