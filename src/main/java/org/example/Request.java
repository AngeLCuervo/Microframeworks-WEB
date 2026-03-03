package org.example;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents an HTTP request with access to query parameters, headers, and request information.
 * This class provides methods to extract and access various components of an HTTP request.
 */
public class Request {
    
    private final String method;
    private final String path;
    private final String protocol;
    private final Map<String, String> queryParams;
    private final Map<String, String> headers;
    private String body;
    
    /**
     * Creates a new Request with the specified method, path, and protocol.
     * 
     * @param method HTTP method (GET, POST, etc.)
     * @param path Request path (e.g., /hello)
     * @param protocol HTTP protocol version (e.g., HTTP/1.1)
     */
    public Request(String method, String path, String protocol) {
        this.method = method;
        this.path = path;
        this.protocol = protocol;
        this.queryParams = new HashMap<>();
        this.headers = new HashMap<>();
        this.body = "";
    }
    
    /**
     * Gets a query parameter value by name.
     * Example: For URL /hello?name=Pedro, getValues("name") returns "Pedro"
     * 
     * @param name The name of the query parameter
     * @return The value of the query parameter, or empty string if not found
     */
    public String getValues(String name) {
        return queryParams.getOrDefault(name, "");
    }
    
    /**
     * Gets a query parameter value by name (alias for getValues).
     * 
     * @param name The name of the query parameter
     * @return The value of the query parameter, or empty string if not found
     */
    public String getQueryParam(String name) {
        return getValues(name);
    }
    
    /**
     * Adds a query parameter to the request.
     * 
     * @param name Parameter name
     * @param value Parameter value
     */
    public void addQueryParam(String name, String value) {
        queryParams.put(name, value);
    }
    
    /**
     * Adds a header to the request.
     * 
     * @param name Header name
     * @param value Header value
     */
    public void addHeader(String name, String value) {
        headers.put(name.toLowerCase(), value);
    }
    
    /**
     * Gets a header value by name.
     * 
     * @param name Header name (case-insensitive)
     * @return Header value, or empty string if not found
     */
    public String getHeader(String name) {
        return headers.getOrDefault(name.toLowerCase(), "");
    }
    
    /**
     * Gets the HTTP method of this request.
     * 
     * @return HTTP method (GET, POST, etc.)
     */
    public String getMethod() {
        return method;
    }
    
    /**
     * Gets the path of this request (without query string).
     * 
     * @return Request path
     */
    public String getPath() {
        return path;
    }
    
    /**
     * Gets the protocol version of this request.
     * 
     * @return Protocol version (e.g., HTTP/1.1)
     */
    public String getProtocol() {
        return protocol;
    }
    
    /**
     * Gets all query parameters as a Map.
     * 
     * @return Map of query parameter names to values
     */
    public Map<String, String> getQueryParams() {
        return new HashMap<>(queryParams);
    }
    
    /**
     * Gets all headers as a Map.
     * 
     * @return Map of header names to values
     */
    public Map<String, String> getHeaders() {
        return new HashMap<>(headers);
    }
    
    /**
     * Gets the request body.
     * 
     * @return Request body content
     */
    public String getBody() {
        return body;
    }
    
    /**
     * Sets the request body.
     * 
     * @param body Request body content
     */
    public void setBody(String body) {
        this.body = body;
    }
    
    /**
     * Parses query parameters from a query string.
     * Example: "name=Pedro&age=25" will add two parameters
     * 
     * @param queryString The query string to parse
     */
    public void parseQueryString(String queryString) {
        if (queryString == null || queryString.isEmpty()) {
            return;
        }
        
        String[] pairs = queryString.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                String key = decodeURIComponent(keyValue[0]);
                String value = decodeURIComponent(keyValue[1]);
                queryParams.put(key, value);
            } else if (keyValue.length == 1) {
                String key = decodeURIComponent(keyValue[0]);
                queryParams.put(key, "");
            }
        }
    }
    
    /**
     * Decodes a URL-encoded string.
     * 
     * @param encoded The URL-encoded string
     * @return Decoded string
     */
    private String decodeURIComponent(String encoded) {
        try {
            return java.net.URLDecoder.decode(encoded, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            return encoded;
        }
    }
    
    @Override
    public String toString() {
        return String.format("Request{method='%s', path='%s', queryParams=%s}", 
                method, path, queryParams);
    }
}
