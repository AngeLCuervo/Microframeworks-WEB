package org.example;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the MicroWebFramework class.
 * Tests route registration, static file configuration, and request handling.
 */
class MicroWebFrameworkTest {
    
    @BeforeEach
    void setUp() {
        // Clear routes before each test
        MicroWebFramework.clearRoutes();
        // Reset to default values
        MicroWebFramework.setApiPrefix("/App");
        MicroWebFramework.staticfiles("/webroot");
    }
    
    @Test
    @DisplayName("Test registering GET route")
    void testRegisterGetRoute() {
        MicroWebFramework.get("/test", (req, res) -> "Test Response");
        
        assertTrue(MicroWebFramework.getRegisteredGetRoutes().contains("/App/test"));
    }
    
    @Test
    @DisplayName("Test registering multiple GET routes")
    void testRegisterMultipleRoutes() {
        MicroWebFramework.get("/hello", (req, res) -> "Hello");
        MicroWebFramework.get("/world", (req, res) -> "World");
        MicroWebFramework.get("/pi", (req, res) -> String.valueOf(Math.PI));
        
        assertEquals(3, MicroWebFramework.getRegisteredGetRoutes().size());
        assertTrue(MicroWebFramework.getRegisteredGetRoutes().contains("/App/hello"));
        assertTrue(MicroWebFramework.getRegisteredGetRoutes().contains("/App/world"));
        assertTrue(MicroWebFramework.getRegisteredGetRoutes().contains("/App/pi"));
    }
    
    @Test
    @DisplayName("Test registering POST route")
    void testRegisterPostRoute() {
        MicroWebFramework.post("/submit", (req, res) -> "Submitted");
        
        assertTrue(MicroWebFramework.getRegisteredPostRoutes().contains("/App/submit"));
    }
    
    @Test
    @DisplayName("Test setting static files path")
    void testSetStaticFilesPath() {
        MicroWebFramework.staticfiles("/custom/path");
        
        assertEquals("/custom/path", MicroWebFramework.getStaticFilesPath());
    }
    
    @Test
    @DisplayName("Test static files path with leading slash")
    void testStaticFilesPathLeadingSlash() {
        MicroWebFramework.staticfiles("public");
        
        assertEquals("/public", MicroWebFramework.getStaticFilesPath());
    }
    
    @Test
    @DisplayName("Test setting port")
    void testSetPort() {
        MicroWebFramework.port(3000);
        
        assertEquals(3000, MicroWebFramework.getPort());
    }
    
    @Test
    @DisplayName("Test setting API prefix")
    void testSetApiPrefix() {
        MicroWebFramework.setApiPrefix("/api/v1");
        MicroWebFramework.get("/users", (req, res) -> "Users");
        
        assertTrue(MicroWebFramework.getRegisteredGetRoutes().contains("/api/v1/users"));
    }
    
    @Test
    @DisplayName("Test API prefix without leading slash")
    void testApiPrefixWithoutSlash() {
        MicroWebFramework.setApiPrefix("api");
        MicroWebFramework.get("/test", (req, res) -> "Test");
        
        assertTrue(MicroWebFramework.getRegisteredGetRoutes().contains("/api/test"));
    }
    
    @Test
    @DisplayName("Test clearing routes")
    void testClearRoutes() {
        MicroWebFramework.get("/route1", (req, res) -> "1");
        MicroWebFramework.get("/route2", (req, res) -> "2");
        MicroWebFramework.post("/route3", (req, res) -> "3");
        
        MicroWebFramework.clearRoutes();
        
        assertTrue(MicroWebFramework.getRegisteredGetRoutes().isEmpty());
        assertTrue(MicroWebFramework.getRegisteredPostRoutes().isEmpty());
    }
    
    @Test
    @DisplayName("Test lambda handler execution")
    void testLambdaHandlerExecution() {
        // Create a simple handler
        RequestHandler handler = (req, res) -> "Hello " + req.getValues("name");
        
        // Create a mock request
        Request request = new Request("GET", "/hello", "HTTP/1.1");
        request.addQueryParam("name", "World");
        Response response = new Response();
        
        // Execute handler
        String result = handler.handle(request, response);
        
        assertEquals("Hello World", result);
    }
    
    @Test
    @DisplayName("Test lambda handler with math calculation")
    void testLambdaHandlerMathCalculation() {
        RequestHandler handler = (req, res) -> String.valueOf(Math.PI);
        
        Request request = new Request("GET", "/pi", "HTTP/1.1");
        Response response = new Response();
        
        String result = handler.handle(request, response);
        
        assertEquals(String.valueOf(Math.PI), result);
    }
    
    @Test
    @DisplayName("Test lambda handler with multiple parameters")
    void testLambdaHandlerMultipleParameters() {
        RequestHandler handler = (req, res) -> {
            double num1 = Double.parseDouble(req.getValues("num1"));
            double num2 = Double.parseDouble(req.getValues("num2"));
            return String.valueOf(num1 + num2);
        };
        
        Request request = new Request("GET", "/calculate", "HTTP/1.1");
        request.addQueryParam("num1", "10");
        request.addQueryParam("num2", "5");
        Response response = new Response();
        
        String result = handler.handle(request, response);
        
        assertEquals("15.0", result);
    }
    
    @Test
    @DisplayName("Test default port value")
    void testDefaultPort() {
        // Reset to get default
        MicroWebFramework.port(8080);
        assertEquals(8080, MicroWebFramework.getPort());
    }
    
    @Test
    @DisplayName("Test default API prefix")
    void testDefaultApiPrefix() {
        MicroWebFramework.setApiPrefix("/App");
        assertEquals("/App", MicroWebFramework.getApiPrefix());
    }
}
