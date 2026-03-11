package com.system.config;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.HttpStatusCode;
import java.io.IOException;
import java.util.List;
import java.util.zip.GZIPInputStream;

public class GzipInterceptor implements ClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        // 添加Accept-Encoding头
        request.getHeaders().add("Accept-Encoding", "gzip");

        ClientHttpResponse response = execution.execute(request, body);

        // 新的方式检查内容编码
        List<String> contentEncoding = response.getHeaders().get("Content-Encoding");
        if (contentEncoding != null && contentEncoding.contains("gzip")) {
            return new GzipClientHttpResponse(response);
        }

        return response;
    }

    private static class GzipClientHttpResponse implements ClientHttpResponse {
        private final ClientHttpResponse response;

        public GzipClientHttpResponse(ClientHttpResponse response) {
            this.response = response;
        }

        @Override
        public java.io.InputStream getBody() throws IOException {
            return new GZIPInputStream(response.getBody());
        }

        @Override
        public org.springframework.http.HttpHeaders getHeaders() {
            return response.getHeaders();
        }

        @Override
        public HttpStatusCode getStatusCode() throws IOException {
            return response.getStatusCode();
        }

        @Override
        public int getRawStatusCode() throws IOException {
            return response.getRawStatusCode();
        }

        @Override
        public String getStatusText() throws IOException {
            return response.getStatusText();
        }

        @Override
        public void close() {
            response.close();
        }
    }
}