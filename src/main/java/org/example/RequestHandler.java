package org.example;

/**
 * Functional interface for handling HTTP requests.
 * This interface enables the use of lambda expressions for defining REST service handlers.
 * 
 * Example usage:
 * <pre>
 * get("/hello", (req, res) -> "Hello " + req.getValues("name"));
 * </pre>
 */
@FunctionalInterface
public interface RequestHandler {
    
    /**
     * Handles an HTTP request and returns the response body.
     * 
     * @param request The incoming HTTP request with access to query parameters and headers
     * @param response The HTTP response object (can be used to set headers, status, etc.)
     * @return The response body as a String
     */
    String handle(Request request, Response response);
}
