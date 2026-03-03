package org.example;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents an HTTP response with methods to set status, headers, and content.
 * This class provides a fluent interface for building HTTP responses.
 */
public class Response {
    
    private int statusCode;
    private String statusMessage;
    private final Map<String, String> headers;
    private String body;
    private String contentType;
    
    /**
     * Creates a new Response with default status 200 OK.
     */
    public Response() {
        this.statusCode = 200;
        this.statusMessage = "OK";
        this.headers = new HashMap<>();
        this.body = "";
        this.contentType = "text/html";
    }
    
    /**
     * Sets the HTTP status code.
     * 
     * @param statusCode HTTP status code (e.g., 200, 404, 500)
     * @return This Response for method chaining
     */
    public Response setStatusCode(int statusCode) {
        this.statusCode = statusCode;
        this.statusMessage = getDefaultStatusMessage(statusCode);
        return this;
    }
    
    /**
     * Sets the HTTP status code and custom status message.
     * 
     * @param statusCode HTTP status code
     * @param statusMessage Custom status message
     * @return This Response for method chaining
     */
    public Response setStatus(int statusCode, String statusMessage) {
        this.statusCode = statusCode;
        this.statusMessage = statusMessage;
        return this;
    }
    
    /**
     * Adds a header to the response.
     * 
     * @param name Header name
     * @param value Header value
     * @return This Response for method chaining
     */
    public Response addHeader(String name, String value) {
        headers.put(name, value);
        return this;
    }
    
    /**
     * Sets the Content-Type header.
     * 
     * @param contentType Content type (e.g., "text/html", "application/json")
     * @return This Response for method chaining
     */
    public Response setContentType(String contentType) {
        this.contentType = contentType;
        return this;
    }
    
    /**
     * Sets the response body.
     * 
     * @param body Response body content
     * @return This Response for method chaining
     */
    public Response setBody(String body) {
        this.body = body;
        return this;
    }
    
    /**
     * Gets the HTTP status code.
     * 
     * @return HTTP status code
     */
    public int getStatusCode() {
        return statusCode;
    }
    
    /**
     * Gets the status message.
     * 
     * @return Status message
     */
    public String getStatusMessage() {
        return statusMessage;
    }
    
    /**
     * Gets the Content-Type header value.
     * 
     * @return Content type
     */
    public String getContentType() {
        return contentType;
    }
    
    /**
     * Gets the response body.
     * 
     * @return Response body
     */
    public String getBody() {
        return body;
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
     * Builds the complete HTTP response string.
     * 
     * @return HTTP response as string
     */
    public String build() {
        StringBuilder response = new StringBuilder();
        
        // Status line
        response.append("HTTP/1.1 ").append(statusCode).append(" ").append(statusMessage).append("\r\n");
        
        // Content-Type header
        response.append("Content-Type: ").append(contentType).append("\r\n");
        
        // Content-Length header
        response.append("Content-Length: ").append(body.getBytes().length).append("\r\n");
        
        // Additional headers
        for (Map.Entry<String, String> header : headers.entrySet()) {
            response.append(header.getKey()).append(": ").append(header.getValue()).append("\r\n");
        }
        
        // Empty line to separate headers from body
        response.append("\r\n");
        
        // Body
        response.append(body);
        
        return response.toString();
    }
    
    /**
     * Gets the default status message for a given status code.
     * 
     * @param code HTTP status code
     * @return Default status message
     */
    private String getDefaultStatusMessage(int code) {
        return switch (code) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 204 -> "No Content";
            case 301 -> "Moved Permanently";
            case 302 -> "Found";
            case 304 -> "Not Modified";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 405 -> "Method Not Allowed";
            case 500 -> "Internal Server Error";
            case 502 -> "Bad Gateway";
            case 503 -> "Service Unavailable";
            default -> "Unknown";
        };
    }
    
    @Override
    public String toString() {
        return String.format("Response{statusCode=%d, statusMessage='%s', contentType='%s'}", 
                statusCode, statusMessage, contentType);
    }
}
