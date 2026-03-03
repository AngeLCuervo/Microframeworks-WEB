package org.example;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Response class.
 * Tests response building, status codes, headers, and content types.
 */
class ResponseTest {
    
    private Response response;
    
    @BeforeEach
    void setUp() {
        response = new Response();
    }
    
    @Test
    @DisplayName("Test default response values")
    void testDefaultValues() {
        assertEquals(200, response.getStatusCode());
        assertEquals("OK", response.getStatusMessage());
        assertEquals("text/html", response.getContentType());
        assertEquals("", response.getBody());
    }
    
    @Test
    @DisplayName("Test setting status code")
    void testSetStatusCode() {
        response.setStatusCode(404);
        
        assertEquals(404, response.getStatusCode());
        assertEquals("Not Found", response.getStatusMessage());
    }
    
    @Test
    @DisplayName("Test setting custom status")
    void testSetCustomStatus() {
        response.setStatus(418, "I'm a teapot");
        
        assertEquals(418, response.getStatusCode());
        assertEquals("I'm a teapot", response.getStatusMessage());
    }
    
    @Test
    @DisplayName("Test setting content type")
    void testSetContentType() {
        response.setContentType("application/json");
        
        assertEquals("application/json", response.getContentType());
    }
    
    @Test
    @DisplayName("Test setting body")
    void testSetBody() {
        response.setBody("Hello World");
        
        assertEquals("Hello World", response.getBody());
    }
    
    @Test
    @DisplayName("Test adding headers")
    void testAddHeaders() {
        response.addHeader("X-Custom-Header", "CustomValue");
        response.addHeader("Cache-Control", "no-cache");
        
        assertEquals("CustomValue", response.getHeaders().get("X-Custom-Header"));
        assertEquals("no-cache", response.getHeaders().get("Cache-Control"));
    }
    
    @Test
    @DisplayName("Test fluent interface")
    void testFluentInterface() {
        Response result = response
                .setStatusCode(201)
                .setContentType("application/json")
                .setBody("{\"status\": \"created\"}")
                .addHeader("Location", "/resource/1");
        
        assertSame(response, result);
        assertEquals(201, response.getStatusCode());
        assertEquals("application/json", response.getContentType());
    }
    
    @Test
    @DisplayName("Test building HTTP response")
    void testBuildResponse() {
        response.setStatusCode(200);
        response.setContentType("text/plain");
        response.setBody("Hello");
        
        String built = response.build();
        
        assertTrue(built.startsWith("HTTP/1.1 200 OK"));
        assertTrue(built.contains("Content-Type: text/plain"));
        assertTrue(built.contains("Content-Length: 5"));
        assertTrue(built.endsWith("Hello"));
    }
    
    @Test
    @DisplayName("Test various status codes")
    void testVariousStatusCodes() {
        // Test 201 Created
        response.setStatusCode(201);
        assertEquals("Created", response.getStatusMessage());
        
        // Test 400 Bad Request
        response.setStatusCode(400);
        assertEquals("Bad Request", response.getStatusMessage());
        
        // Test 500 Internal Server Error
        response.setStatusCode(500);
        assertEquals("Internal Server Error", response.getStatusMessage());
    }
    
    @Test
    @DisplayName("Test response with headers in build")
    void testBuildWithHeaders() {
        response.setBody("Test")
                .addHeader("X-Custom", "Value")
                .addHeader("X-Another", "Another");
        
        String built = response.build();
        
        assertTrue(built.contains("X-Custom: Value"));
        assertTrue(built.contains("X-Another: Another"));
    }
    
    @Test
    @DisplayName("Test response toString")
    void testResponseToString() {
        response.setStatusCode(200);
        response.setContentType("text/html");
        
        String str = response.toString();
        
        assertTrue(str.contains("200"));
        assertTrue(str.contains("OK"));
        assertTrue(str.contains("text/html"));
    }
}
