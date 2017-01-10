/*
 * DicomEdit: org.nrg.dcm.edit.functions.utils.IHttpClient
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dcm.edit.functions.utils;

import java.io.IOException;
import java.net.URL;

public interface IHttpClient {
	String request(URL url) throws IOException;
}
