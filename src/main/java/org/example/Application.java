package org.example;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.example.MicroWebFramework.get;
import static org.example.MicroWebFramework.getRegisteredGetRoutes;
import static org.example.MicroWebFramework.getStaticFilesPath;
import static org.example.MicroWebFramework.port;
import static org.example.MicroWebFramework.start;
import static org.example.MicroWebFramework.staticfiles;

/**
 * Demo Application for MicroWebFramework
 * 
 * This class demonstrates how to use the MicroWebFramework to create
 * a web application with REST services and static file serving.
 * 
 * Features demonstrated:
 * - Defining REST services with lambda functions using get()
 * - Extracting query parameters from requests
 * - Serving static files from a configured directory
 * - Calculator service with multiple parameters
 * - Date/Time service
 * 
 * Available endpoints:
 * - GET /App/hello?name={name} - Returns a greeting
 * - GET /App/pi - Returns the value of PI
 * - GET /App/calculate?num1={n}&num2={n}&op={operation} - Calculator
 * - GET /App/time - Returns current server time
 * - Static files from /webroot (index.html, css, js, images)
 * 
 * @author Angel
 * @version 1.0
 */
public class Application {
    
    public static void main(String[] args) {
        
        // Configure static files location
        // Files will be served from target/classes/webroot/
        staticfiles("/webroot");
        
        // Set the server port (default is 8080)
        port(8080);
        
        // =====================================================
        // REST Service: Hello World
        // URL: http://localhost:8080/App/hello?name=Pedro
        // =====================================================
        get("/hello", (req, res) -> {
            String name = req.getValues("name");
            if (name.isEmpty()) {
                name = "World";
            }
            return "Hello " + name + "!";
        });
        
        // =====================================================
        // REST Service: Pi Value
        // URL: http://localhost:8080/App/pi
        // =====================================================
        get("/pi", (req, res) -> {
            return String.valueOf(Math.PI);
        });
        
        // =====================================================
        // REST Service: Calculator
        // URL: http://localhost:8080/App/calculate?num1=10&num2=5&op=add
        // Operations: add, subtract, multiply, divide
        // =====================================================
        get("/calculate", (req, res) -> {
            try {
                double num1 = Double.parseDouble(req.getValues("num1"));
                double num2 = Double.parseDouble(req.getValues("num2"));
                String operation = req.getValues("op").toLowerCase();
                
                double result = switch (operation) {
                    case "add" -> num1 + num2;
                    case "subtract" -> num1 - num2;
                    case "multiply" -> num1 * num2;
                    case "divide" -> {
                        if (num2 == 0) {
                            throw new ArithmeticException("Division by zero");
                        }
                        yield num1 / num2;
                    }
                    default -> throw new IllegalArgumentException("Unknown operation: " + operation);
                };
                
                return String.valueOf(result);
            } catch (NumberFormatException e) {
                return "Error: Invalid number format. Please provide valid numbers for num1 and num2.";
            } catch (Exception e) {
                return "Error: " + e.getMessage();
            }
        });
        
        // =====================================================
        // REST Service: Current Time
        // URL: http://localhost:8080/App/time
        // =====================================================
        get("/time", (req, res) -> {
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return now.format(formatter);
        });
        
        // =====================================================
        // REST Service: Echo (returns all query parameters)
        // URL: http://localhost:8080/App/echo?param1=value1&param2=value2
        // =====================================================
        get("/echo", (req, res) -> {
            StringBuilder sb = new StringBuilder();
            sb.append("Query Parameters:\n");
            req.getQueryParams().forEach((key, value) -> 
                sb.append("  ").append(key).append(" = ").append(value).append("\n")
            );
            return sb.toString();
        });
        
        // =====================================================
        // REST Service: Random Number Generator
        // URL: http://localhost:8080/App/random?min=1&max=100
        // =====================================================
        get("/random", (req, res) -> {
            try {
                int min = req.getValues("min").isEmpty() ? 1 : Integer.parseInt(req.getValues("min"));
                int max = req.getValues("max").isEmpty() ? 100 : Integer.parseInt(req.getValues("max"));
                
                int random = min + (int)(Math.random() * (max - min + 1));
                return String.valueOf(random);
            } catch (NumberFormatException e) {
                return "Error: Invalid number format for min or max.";
            }
        });
        
        // =====================================================
        // REST Service: Server Info
        // URL: http://localhost:8080/App/info
        // =====================================================
        get("/info", (req, res) -> {
            return String.format(
                "MicroWebFramework Server\n" +
                "========================\n" +
                "Java Version: %s\n" +
                "OS: %s %s\n" +
                "Static Files: %s\n" +
                "Registered GET Routes: %d\n",
                System.getProperty("java.version"),
                System.getProperty("os.name"),
                System.getProperty("os.version"),
                getStaticFilesPath(),
                getRegisteredGetRoutes().size()
            );
        });
        
        // Start the server
        System.out.println("\n*** MicroWebFramework Demo Application ***\n");
        System.out.println("Starting server...");
        System.out.println("Access the demo at: http://localhost:8080/index.html");
        System.out.println("\nExample API calls:");
        System.out.println("  - http://localhost:8080/App/hello?name=Pedro");
        System.out.println("  - http://localhost:8080/App/pi");
        System.out.println("  - http://localhost:8080/App/calculate?num1=10&num2=5&op=add");
        System.out.println("  - http://localhost:8080/App/time");
        System.out.println("  - http://localhost:8080/App/random?min=1&max=100");
        System.out.println("  - http://localhost:8080/App/info");
        System.out.println();
        
        try {
            start();
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
