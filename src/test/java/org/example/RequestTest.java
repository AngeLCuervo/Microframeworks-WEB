package org.example;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Request class.
 * Tests query parameter parsing, header handling, and request properties.
 */
class RequestTest {
    
    private Request request;
    
    @BeforeEach
    void setUp() {
        request = new Request("GET", "/test", "HTTP/1.1");
    }
    
    @Test
    @DisplayName("Test request basic properties")
    void testRequestBasicProperties() {
        assertEquals("GET", request.getMethod());
        assertEquals("/test", request.getPath());
        assertEquals("HTTP/1.1", request.getProtocol());
    }
    
    @Test
    @DisplayName("Test adding and getting query parameters")
    void testQueryParameters() {
        request.addQueryParam("name", "Pedro");
        request.addQueryParam("age", "25");
        
        assertEquals("Pedro", request.getValues("name"));
        assertEquals("25", request.getValues("age"));
        assertEquals("", request.getValues("nonexistent"));
    }
    
    @Test
    @DisplayName("Test parsing query string")
    void testParseQueryString() {
        request.parseQueryString("name=John&city=NYC&language=Java");
        
        assertEquals("John", request.getValues("name"));
        assertEquals("NYC", request.getValues("city"));
        assertEquals("Java", request.getValues("language"));
    }
    
    @Test
    @DisplayName("Test parsing empty query string")
    void testParseEmptyQueryString() {
        request.parseQueryString("");
        request.parseQueryString(null);
        
        assertTrue(request.getQueryParams().isEmpty());
    }
    
    @Test
    @DisplayName("Test URL encoded query parameters")
    void testUrlEncodedQueryParameters() {
        request.parseQueryString("message=Hello%20World&path=%2Fhome%2Fuser");
        
        assertEquals("Hello World", request.getValues("message"));
        assertEquals("/home/user", request.getValues("path"));
    }
    
    @Test
    @DisplayName("Test adding and getting headers")
    void testHeaders() {
        request.addHeader("Content-Type", "application/json");
        request.addHeader("Accept", "text/html");
        
        assertEquals("application/json", request.getHeader("content-type"));
        assertEquals("text/html", request.getHeader("Accept"));
        assertEquals("", request.getHeader("NonExistent"));
    }
    
    @Test
    @DisplayName("Test request body")
    void testRequestBody() {
        String body = "{\"key\": \"value\"}";
        request.setBody(body);
        
        assertEquals(body, request.getBody());
    }
    
    @Test
    @DisplayName("Test query parameter without value")
    void testQueryParamWithoutValue() {
        request.parseQueryString("flag&name=test");
        
        assertEquals("", request.getValues("flag"));
        assertEquals("test", request.getValues("name"));
    }
    
    @Test
    @DisplayName("Test getQueryParam alias method")
    void testGetQueryParamAlias() {
        request.addQueryParam("key", "value");
        
        assertEquals("value", request.getQueryParam("key"));
        assertEquals(request.getValues("key"), request.getQueryParam("key"));
    }
    
    @Test
    @DisplayName("Test request toString")
    void testRequestToString() {
        request.addQueryParam("name", "Test");
        String str = request.toString();
        
        assertTrue(str.contains("GET"));
        assertTrue(str.contains("/test"));
        assertTrue(str.contains("name"));
    }
}
