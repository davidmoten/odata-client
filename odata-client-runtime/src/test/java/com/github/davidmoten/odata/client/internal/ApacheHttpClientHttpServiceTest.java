package com.github.davidmoten.odata.client.internal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Proxy;

import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.HttpVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicStatusLine;
import org.apache.http.params.HttpParams;
import org.apache.http.protocol.HttpContext;
import org.junit.Test;

import com.github.davidmoten.odata.client.HttpRequestOptions;
import com.github.davidmoten.odata.client.Path;
import com.github.davidmoten.odata.client.PathStyle;

public class ApacheHttpClientHttpServiceTest {

    @Test
    public void testGetStreamWithEmptyResponseEntityReturnsEmptyStream() throws Exception {
        CloseableHttpResponse response = (CloseableHttpResponse) Proxy.newProxyInstance(
                CloseableHttpResponse.class.getClassLoader(),
                new Class<?>[] { CloseableHttpResponse.class }, (proxy, method, args) -> {
                    if ("getStatusLine".equals(method.getName())) {
                        return new BasicStatusLine(HttpVersion.HTTP_1_1, 200, "OK");
                    } else if ("getEntity".equals(method.getName())) {
                        return null;
                    } else {
                        return null;
                    }
                });
        CloseableHttpClient client = new CloseableHttpClient() {
            @Override
            protected CloseableHttpResponse doExecute(HttpHost target, HttpRequest request,
                    HttpContext context) throws IOException {
                return response;
            }

            @Override
            public void close() {
            }

            @Override
            public ClientConnectionManager getConnectionManager() {
                return null;
            }

            @Override
            public HttpParams getParams() {
                return null;
            }
        };
        ApacheHttpClientHttpService service = new ApacheHttpClientHttpService(
                new Path("http://example.com", PathStyle.IDENTIFIERS_AS_SEGMENTS), () -> client,
                (url, headers) -> headers);
        InputStream in = service.getStream("http://example.com/foo", HttpRequestOptions.EMPTY);
        assertNotNull(in);
        assertEquals(-1, in.read());
        in.close();
    }
}
