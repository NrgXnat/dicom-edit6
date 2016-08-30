package org.nrg.dcm.edit.functions.utils;

import java.io.IOException;
import java.net.URL;

public interface IHttpClient {
	String request(URL url) throws IOException;
}
