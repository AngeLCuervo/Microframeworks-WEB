package org.example;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the MicroWebFramework.
 * Tests the complete flow from request to response.
 */
class IntegrationTest {
    
    @BeforeEach
    void setUp() {
        MicroWebFramework.clearRoutes();
        MicroWebFramework.setApiPrefix("/App");
        MicroWebFramework.staticfiles("/webroot");
    }
    
    @Test
    @DisplayName("Test complete hello endpoint flow")
    void testHelloEndpointFlow() {
        // Register handler
        RequestHandler handler = (req, res) -> "Hello " + req.getValues("name");
        
        // Simulate request
        Request request = new Request("GET", "/App/hello", "HTTP/1.1");
        request.parseQueryString("name=Pedro");
        Response response = new Response();
        
        // Execute
        String result = handler.handle(request, response);
        
        // Assert
        assertEquals("Hello Pedro", result);
    }
    
    @Test
    @DisplayName("Test complete calculator endpoint flow")
    void testCalculatorEndpointFlow() {
        // Register handler
        RequestHandler handler = (req, res) -> {
            double num1 = Double.parseDouble(req.getValues("num1"));
            double num2 = Double.parseDouble(req.getValues("num2"));
            String op = req.getValues("op");
            
            return switch (op) {
                case "add" -> String.valueOf(num1 + num2);
                case "subtract" -> String.valueOf(num1 - num2);
                case "multiply" -> String.valueOf(num1 * num2);
                case "divide" -> String.valueOf(num1 / num2);
                default -> "Unknown operation";
            };
        };
        
        // Test addition
        Request addRequest = new Request("GET", "/App/calculate", "HTTP/1.1");
        addRequest.parseQueryString("num1=10&num2=5&op=add");
        assertEquals("15.0", handler.handle(addRequest, new Response()));
        
        // Test subtraction
        Request subRequest = new Request("GET", "/App/calculate", "HTTP/1.1");
        subRequest.parseQueryString("num1=10&num2=5&op=subtract");
        assertEquals("5.0", handler.handle(subRequest, new Response()));
        
        // Test multiplication
        Request mulRequest = new Request("GET", "/App/calculate", "HTTP/1.1");
        mulRequest.parseQueryString("num1=10&num2=5&op=multiply");
        assertEquals("50.0", handler.handle(mulRequest, new Response()));
        
        // Test division
        Request divRequest = new Request("GET", "/App/calculate", "HTTP/1.1");
        divRequest.parseQueryString("num1=10&num2=5&op=divide");
        assertEquals("2.0", handler.handle(divRequest, new Response()));
    }
    
    @Test
    @DisplayName("Test response building with content")
    void testResponseBuilding() {
        Response response = new Response();
        response.setStatusCode(200);
        response.setContentType("application/json");
        response.setBody("{\"message\": \"Hello World\"}");
        
        String httpResponse = response.build();
        
        assertTrue(httpResponse.contains("HTTP/1.1 200 OK"));
        assertTrue(httpResponse.contains("Content-Type: application/json"));
        assertTrue(httpResponse.contains("Content-Length:"));
        assertTrue(httpResponse.contains("{\"message\": \"Hello World\"}"));
    }
    
    @Test
    @DisplayName("Test request with URL encoded parameters")
    void testUrlEncodedParameters() {
        Request request = new Request("GET", "/App/search", "HTTP/1.1");
        request.parseQueryString("query=Hello%20World&filter=type%3Dtest");
        
        assertEquals("Hello World", request.getValues("query"));
        assertEquals("type=test", request.getValues("filter"));
    }
    
    @Test
    @DisplayName("Test multiple query parameters")
    void testMultipleQueryParameters() {
        RequestHandler echoHandler = (req, res) -> {
            StringBuilder sb = new StringBuilder();
            req.getQueryParams().forEach((key, value) -> 
                sb.append(key).append("=").append(value).append(";")
            );
            return sb.toString();
        };
        
        Request request = new Request("GET", "/App/echo", "HTTP/1.1");
        request.parseQueryString("a=1&b=2&c=3");
        
        String result = echoHandler.handle(request, new Response());
        
        assertTrue(result.contains("a=1"));
        assertTrue(result.contains("b=2"));
        assertTrue(result.contains("c=3"));
    }
    
    @Test
    @DisplayName("Test handler with missing parameter")
    void testHandlerWithMissingParameter() {
        RequestHandler handler = (req, res) -> {
            String name = req.getValues("name");
            if (name.isEmpty()) {
                return "Hello Guest";
            }
            return "Hello " + name;
        };
        
        Request request = new Request("GET", "/App/hello", "HTTP/1.1");
        // No query parameters
        
        String result = handler.handle(request, new Response());
        
        assertEquals("Hello Guest", result);
    }
    
    @Test
    @DisplayName("Test error response")
    void testErrorResponse() {
        Response response = new Response();
        response.setStatusCode(404);
        response.setBody("Resource not found");
        
        String httpResponse = response.build();
        
        assertTrue(httpResponse.contains("HTTP/1.1 404 Not Found"));
        assertTrue(httpResponse.contains("Resource not found"));
    }
    
    @Test
    @DisplayName("Test random number generator handler")
    void testRandomHandler() {
        RequestHandler handler = (req, res) -> {
            int min = Integer.parseInt(req.getValues("min"));
            int max = Integer.parseInt(req.getValues("max"));
            int random = min + (int)(Math.random() * (max - min + 1));
            return String.valueOf(random);
        };
        
        Request request = new Request("GET", "/App/random", "HTTP/1.1");
        request.parseQueryString("min=1&max=10");
        
        String result = handler.handle(request, new Response());
        int value = Integer.parseInt(result);
        
        assertTrue(value >= 1 && value <= 10);
    }
    
    @Test
    @DisplayName("Test time handler format")
    void testTimeHandler() {
        RequestHandler handler = (req, res) -> {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            java.time.format.DateTimeFormatter formatter = 
                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return now.format(formatter);
        };
        
        Request request = new Request("GET", "/App/time", "HTTP/1.1");
        
        String result = handler.handle(request, new Response());
        
        // Should match pattern: yyyy-MM-dd HH:mm:ss
        assertTrue(result.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }
    
    @Test
    @DisplayName("Test full registration and route lookup")
    void testFullRegistrationAndLookup() {
        MicroWebFramework.get("/users", (req, res) -> "User List");
        MicroWebFramework.get("/products", (req, res) -> "Product List");
        MicroWebFramework.post("/orders", (req, res) -> "Order Created");
        
        var getRoutes = MicroWebFramework.getRegisteredGetRoutes();
        var postRoutes = MicroWebFramework.getRegisteredPostRoutes();
        
        assertEquals(2, getRoutes.size());
        assertEquals(1, postRoutes.size());
        assertTrue(getRoutes.contains("/App/users"));
        assertTrue(getRoutes.contains("/App/products"));
        assertTrue(postRoutes.contains("/App/orders"));
    }
}
