package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MicroWebFramework - A lightweight web framework for building REST services and serving static files.
 * 
 * This framework provides a simple API for:
 * - Defining REST services using lambda functions
 * - Extracting query parameters from requests
 * - Serving static files from a configurable directory
 * 
 * Example usage:
 * <pre>
 * public static void main(String[] args) {
 *     staticfiles("/webroot");
 *     get("/hello", (req, res) -> "Hello " + req.getValues("name"));
 *     get("/pi", (req, res) -> String.valueOf(Math.PI));
 * }
 * </pre>
 * 
 * @author Angel
 * @version 1.0
 */
public class MicroWebFramework {
    
    // Route handlers registry - maps paths to their handlers
    private static final Map<String, RequestHandler> getHandlers = new ConcurrentHashMap<>();
    private static final Map<String, RequestHandler> postHandlers = new ConcurrentHashMap<>();
    
    // Static files configuration
    private static String staticFilesPath = "/webroot";
    
    // Server configuration
    private static int port = 8080;
    private static boolean running = false;
    private static ServerSocket serverSocket;
    
    // REST API prefix
    private static String apiPrefix = "/App";
    
    /**
     * Registers a GET request handler for the specified path.
     * The handler will be invoked when a GET request matches the path.
     * 
     * Example:
     * <pre>
     * get("/hello", (req, res) -> "Hello " + req.getValues("name"));
     * </pre>
     * 
     * @param path The URL path to match (e.g., "/hello")
     * @param handler The lambda function to handle the request
     */
    public static void get(String path, RequestHandler handler) {
        String fullPath = apiPrefix + path;
        getHandlers.put(fullPath, handler);
        System.out.println("Registered GET handler for: " + fullPath);
    }
    
    /**
     * Registers a POST request handler for the specified path.
     * 
     * Example:
     * <pre>
     * post("/users", (req, res) -> {
     *     // Handle POST request
     *     return "{\"status\": \"created\"}";
     * });
     * </pre>
     * 
     * @param path The URL path to match
     * @param handler The lambda function to handle the request
     */
    public static void post(String path, RequestHandler handler) {
        String fullPath = apiPrefix + path;
        postHandlers.put(fullPath, handler);
        System.out.println("Registered POST handler for: " + fullPath);
    }
    
    /**
     * Sets the directory where static files are located.
     * The framework will look for files in target/classes/{path}
     * 
     * Example:
     * <pre>
     * staticfiles("/webroot");
     * // Static files will be served from target/classes/webroot/
     * </pre>
     * 
     * @param path The path relative to target/classes where static files are located
     */
    public static void staticfiles(String path) {
        staticFilesPath = path.startsWith("/") ? path : "/" + path;
        System.out.println("Static files directory set to: " + staticFilesPath);
    }
    
    /**
     * Sets the port number for the web server.
     * Default port is 8080.
     * 
     * @param portNumber The port number to listen on
     */
    public static void port(int portNumber) {
        port = portNumber;
    }
    
    /**
     * Sets the API prefix for REST services.
     * Default prefix is "/App".
     * 
     * @param prefix The prefix for REST API routes
     */
    public static void setApiPrefix(String prefix) {
        apiPrefix = prefix.startsWith("/") ? prefix : "/" + prefix;
    }
    
    /**
     * Starts the web server and begins listening for requests.
     * This method blocks and runs the server loop.
     * 
     * @throws IOException if the server cannot be started
     */
    public static void start() throws IOException {
        running = true;
        
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("=========================================");
            System.out.println("  MicroWebFramework Server Started");
            System.out.println("  Listening on port: " + port);
            System.out.println("  Static files: " + staticFilesPath);
            System.out.println("  API prefix: " + apiPrefix);
            System.out.println("=========================================");
            System.out.println("\nRegistered routes:");
            getHandlers.keySet().forEach(path -> System.out.println("  GET  " + path));
            postHandlers.keySet().forEach(path -> System.out.println("  POST " + path));
            System.out.println();
            
        } catch (IOException e) {
            System.err.println("Could not listen on port: " + port);
            throw e;
        }
        
        while (running) {
            try {
                System.out.println("Waiting for connection...");
                Socket clientSocket = serverSocket.accept();
                handleClient(clientSocket);
            } catch (IOException e) {
                if (running) {
                    System.err.println("Error accepting connection: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * Stops the web server.
     */
    public static void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing server: " + e.getMessage());
        }
    }
    
    /**
     * Handles an individual client connection.
     * Parses the HTTP request, routes it to the appropriate handler,
     * and sends the response.
     * 
     * @param clientSocket The client socket connection
     * @throws IOException if there's an error handling the client
     */
    private static void handleClient(Socket clientSocket) throws IOException {
        try (
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            OutputStream outputStream = clientSocket.getOutputStream()
        ) {
            // Parse the HTTP request
            Request request = parseRequest(in);
            
            if (request == null) {
                return;
            }
            
            System.out.println("Received request: " + request.getMethod() + " " + request.getPath());
            
            // Try to find a REST handler
            String responseContent = handleRestRequest(request);
            
            if (responseContent != null) {
                // REST service handled the request
                Response response = new Response();
                response.setContentType("text/html");
                response.setBody(responseContent);
                out.print(response.build());
                out.flush();
            } else {
                // Try to serve static file
                serveStaticFile(request.getPath(), outputStream);
            }
            
        } finally {
            clientSocket.close();
        }
    }
    
    /**
     * Parses an HTTP request from the input stream.
     * 
     * @param in The input stream to read from
     * @return The parsed Request object, or null if parsing fails
     * @throws IOException if there's an error reading the request
     */
    private static Request parseRequest(BufferedReader in) throws IOException {
        String requestLine = in.readLine();
        
        if (requestLine == null || requestLine.isEmpty()) {
            return null;
        }
        
        // Parse request line: METHOD PATH HTTP/VERSION
        String[] requestParts = requestLine.split(" ");
        if (requestParts.length < 3) {
            return null;
        }
        
        String method = requestParts[0];
        String fullPath = requestParts[1];
        String protocol = requestParts[2];
        
        // Parse path and query string
        String path;
        String queryString = "";
        
        try {
            URI uri = new URI(fullPath);
            path = uri.getPath();
            queryString = uri.getQuery();
        } catch (URISyntaxException e) {
            // Fallback parsing
            int queryIndex = fullPath.indexOf('?');
            if (queryIndex >= 0) {
                path = fullPath.substring(0, queryIndex);
                queryString = fullPath.substring(queryIndex + 1);
            } else {
                path = fullPath;
            }
        }
        
        Request request = new Request(method, path, protocol);
        
        // Parse query parameters
        if (queryString != null && !queryString.isEmpty()) {
            request.parseQueryString(queryString);
        }
        
        // Parse headers
        String headerLine;
        while ((headerLine = in.readLine()) != null && !headerLine.isEmpty()) {
            int colonIndex = headerLine.indexOf(':');
            if (colonIndex > 0) {
                String headerName = headerLine.substring(0, colonIndex).trim();
                String headerValue = headerLine.substring(colonIndex + 1).trim();
                request.addHeader(headerName, headerValue);
            }
        }
        
        // Parse body if Content-Length is present
        String contentLength = request.getHeader("Content-Length");
        if (!contentLength.isEmpty()) {
            int length = Integer.parseInt(contentLength);
            char[] bodyChars = new char[length];
            in.read(bodyChars, 0, length);
            request.setBody(new String(bodyChars));
        }
        
        return request;
    }
    
    /**
     * Handles a REST request by finding and invoking the appropriate handler.
     * 
     * @param request The HTTP request
     * @return The response body, or null if no handler matches
     */
    private static String handleRestRequest(Request request) {
        String method = request.getMethod();
        String path = request.getPath();
        
        RequestHandler handler = null;
        
        if ("GET".equalsIgnoreCase(method)) {
            handler = getHandlers.get(path);
        } else if ("POST".equalsIgnoreCase(method)) {
            handler = postHandlers.get(path);
        }
        
        if (handler != null) {
            Response response = new Response();
            try {
                return handler.handle(request, response);
            } catch (Exception e) {
                System.err.println("Error handling request: " + e.getMessage());
                return "Internal Server Error: " + e.getMessage();
            }
        }
        
        return null;
    }
    
    /**
     * Serves a static file from the configured static files directory.
     * 
     * @param path The requested path
     * @param outputStream The output stream to write to
     * @throws IOException if there's an error serving the file
     */
    private static void serveStaticFile(String path, OutputStream outputStream) throws IOException {
        PrintWriter writer = new PrintWriter(outputStream, false);
        
        // Clean the path
        if (path.equals("/")) {
            path = "/index.html";
        }
        
        // Build the resource path
        String resourcePath = staticFilesPath + path;
        
        try {
            // Try to load from classpath
            InputStream resourceStream = MicroWebFramework.class.getResourceAsStream(resourcePath);
            
            if (resourceStream != null) {
                byte[] fileContent = resourceStream.readAllBytes();
                resourceStream.close();
                
                String contentType = getContentType(path);
                
                writer.print("HTTP/1.1 200 OK\r\n");
                writer.print("Content-Type: " + contentType + "\r\n");
                writer.print("Content-Length: " + fileContent.length + "\r\n");
                writer.print("\r\n");
                writer.flush();
                
                outputStream.write(fileContent);
                outputStream.flush();
                
                System.out.println("Served static file: " + resourcePath);
            } else {
                // File not found - try filesystem as fallback
                Path filePath = Paths.get("target/classes" + resourcePath);
                
                if (Files.exists(filePath) && Files.isRegularFile(filePath)) {
                    byte[] fileContent = Files.readAllBytes(filePath);
                    String contentType = getContentType(path);
                    
                    writer.print("HTTP/1.1 200 OK\r\n");
                    writer.print("Content-Type: " + contentType + "\r\n");
                    writer.print("Content-Length: " + fileContent.length + "\r\n");
                    writer.print("\r\n");
                    writer.flush();
                    
                    outputStream.write(fileContent);
                    outputStream.flush();
                    
                    System.out.println("Served static file from filesystem: " + filePath);
                } else {
                    send404(writer, path);
                }
            }
        } catch (Exception e) {
            send404(writer, path);
        }
    }
    
    /**
     * Sends a 404 Not Found response.
     * 
     * @param writer The response writer
     * @param path The requested path that was not found
     */
    private static void send404(PrintWriter writer, String path) {
        String body = "<!DOCTYPE html><html><head><title>404 Not Found</title></head>"
                + "<body><h1>404 Not Found</h1><p>The requested resource was not found: " + path + "</p></body></html>";
        
        writer.print("HTTP/1.1 404 Not Found\r\n");
        writer.print("Content-Type: text/html\r\n");
        writer.print("Content-Length: " + body.length() + "\r\n");
        writer.print("\r\n");
        writer.print(body);
        writer.flush();
        
        System.out.println("404 Not Found: " + path);
    }
    
    /**
     * Determines the Content-Type based on file extension.
     * 
     * @param path The file path
     * @return The appropriate Content-Type header value
     */
    private static String getContentType(String path) {
        String lowerPath = path.toLowerCase();
        
        if (lowerPath.endsWith(".html") || lowerPath.endsWith(".htm")) {
            return "text/html";
        } else if (lowerPath.endsWith(".css")) {
            return "text/css";
        } else if (lowerPath.endsWith(".js")) {
            return "application/javascript";
        } else if (lowerPath.endsWith(".json")) {
            return "application/json";
        } else if (lowerPath.endsWith(".png")) {
            return "image/png";
        } else if (lowerPath.endsWith(".jpg") || lowerPath.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (lowerPath.endsWith(".gif")) {
            return "image/gif";
        } else if (lowerPath.endsWith(".svg")) {
            return "image/svg+xml";
        } else if (lowerPath.endsWith(".ico")) {
            return "image/x-icon";
        } else if (lowerPath.endsWith(".txt")) {
            return "text/plain";
        } else if (lowerPath.endsWith(".xml")) {
            return "application/xml";
        } else {
            return "application/octet-stream";
        }
    }
    
    /**
     * Gets all registered GET routes.
     * 
     * @return Set of registered GET route paths
     */
    public static Set<String> getRegisteredGetRoutes() {
        return new HashSet<>(getHandlers.keySet());
    }
    
    /**
     * Gets all registered POST routes.
     * 
     * @return Set of registered POST route paths
     */
    public static Set<String> getRegisteredPostRoutes() {
        return new HashSet<>(postHandlers.keySet());
    }
    
    /**
     * Clears all registered routes (useful for testing).
     */
    public static void clearRoutes() {
        getHandlers.clear();
        postHandlers.clear();
    }
    
    /**
     * Gets the current static files path.
     * 
     * @return The static files path
     */
    public static String getStaticFilesPath() {
        return staticFilesPath;
    }
    
    /**
     * Gets the current port number.
     * 
     * @return The port number
     */
    public static int getPort() {
        return port;
    }
    
    /**
     * Gets the current API prefix.
     * 
     * @return The API prefix
     */
    public static String getApiPrefix() {
        return apiPrefix;
    }
}
