# MicroWebFramework

A lightweight Java web framework for building REST services and serving static files. This framework provides developers with simple tools to define REST services using lambda functions, manage query parameters, and serve static content.

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Features](#features)
- [Project Structure](#project-structure)
- [Installation](#installation)
- [Usage](#usage)
- [API Reference](#api-reference)
- [Examples](#examples)
- [Testing](#testing)
- [Design Decisions](#design-decisions)
- [License](#license)

## Overview

MicroWebFramework is a simple yet powerful web framework built from scratch in Java. It demonstrates key concepts of HTTP protocol architecture, web server design, and distributed application patterns.

### Key Concepts Implemented

- **HTTP Protocol**: Full implementation of HTTP/1.1 request/response handling
- **REST Architecture**: Support for RESTful service patterns
- **Lambda Functions**: Modern Java functional programming for route handlers
- **Static File Serving**: Efficient serving of HTML, CSS, JS, and images
- **Query Parameter Extraction**: Easy access to URL query parameters

## Architecture

The framework follows a layered architecture with clear separation of concerns:

```
┌─────────────────────────────────────────────────────────────┐
│                     Client Request                          │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                  MicroWebFramework                          │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Request Parser                          │   │
│  │  - Parse HTTP request line                          │   │
│  │  - Extract headers                                   │   │
│  │  - Parse query parameters                            │   │
│  └─────────────────────────────────────────────────────┘   │
│                              │                              │
│                              ▼                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Route Matcher                           │   │
│  │  - Match path to registered handlers                │   │
│  │  - Support for GET and POST methods                 │   │
│  └─────────────────────────────────────────────────────┘   │
│                              │                              │
│              ┌───────────────┴───────────────┐              │
│              ▼                               ▼              │
│  ┌──────────────────────┐     ┌──────────────────────┐     │
│  │   REST Handler       │     │   Static File Server │     │
│  │   (Lambda Functions) │     │   (HTML, CSS, JS)    │     │
│  └──────────────────────┘     └──────────────────────┘     │
│              │                               │              │
│              └───────────────┬───────────────┘              │
│                              ▼                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Response Builder                        │   │
│  │  - Set status code and headers                      │   │
│  │  - Build HTTP response                              │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                     HTTP Response                           │
└─────────────────────────────────────────────────────────────┘
```

### Component Diagram

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│    Request.java │     │  Response.java  │     │RequestHandler   │
│                 │     │                 │     │  (Interface)    │
│ - method        │     │ - statusCode    │     │                 │
│ - path          │     │ - headers       │     │ + handle()      │
│ - queryParams   │     │ - body          │     │                 │
│ - headers       │     │ - contentType   │     └────────┬────────┘
│                 │     │                 │              │
│ + getValues()   │     │ + build()       │              │
│ + addHeader()   │     │ + setStatus()   │              │
└────────┬────────┘     └────────┬────────┘              │
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                                 ▼
                    ┌────────────────────────┐
                    │  MicroWebFramework.java│
                    │                        │
                    │  + get(path, handler)  │
                    │  + post(path, handler) │
                    │  + staticfiles(path)   │
                    │  + start()             │
                    │  + stop()              │
                    └────────────────────────┘
                                 │
                                 ▼
                    ┌────────────────────────┐
                    │   Application.java     │
                    │   (Demo Application)   │
                    └────────────────────────┘
```

## Features

### 1. GET Static Method for REST Services

Define REST services using lambda functions with a clean, expressive syntax:

```java
get("/hello", (req, res) -> "Hello World!");
```

### 2. Query Value Extraction Mechanism

Easily extract query parameters from incoming requests:

```java
get("/hello", (req, res) -> "Hello " + req.getValues("name"));
// URL: /App/hello?name=Pedro → Response: "Hello Pedro"
```
<img width="790" height="317" alt="image" src="https://github.com/user-attachments/assets/01afa3b2-3618-4c82-94e9-2417de59c77f" />

<img width="651" height="306" alt="image" src="https://github.com/user-attachments/assets/85e7f388-b78f-484a-81a3-cc22ba38d299" />


### 3. Static File Location Specification

Configure the directory for serving static files:

```java
staticfiles("/webroot");
// Files served from: target/classes/webroot/
```

### 4. Additional Features

- **POST Support**: Handle POST requests with body parsing
- **Custom Headers**: Add custom headers to responses
- **Content-Type Detection**: Automatic content-type based on file extension
- **URL Encoding**: Support for URL-encoded parameters
- **Error Handling**: Built-in 404 and error responses

## Project Structure

```
MicroWebFramework/
├── pom.xml                          # Maven configuration
├── README.md                        # This file
├── .gitignore                       # Git ignore file
└── src/
    ├── main/
    │   ├── java/
    │   │   └── org/example/
    │   │       ├── Application.java        # Demo application
    │   │       ├── MicroWebFramework.java  # Main framework class
    │   │       ├── Request.java            # HTTP request wrapper
    │   │       ├── Response.java           # HTTP response builder
    │   │       └── RequestHandler.java     # Functional interface
    │   └── resources/
    │       └── webroot/                    # Static files
    │           ├── index.html
    │           ├── css/
    │           │   └── style.css
    │           └── js/
    │               └── app.js
    └── test/
        └── java/
            └── org/example/
                ├── RequestTest.java        # Request unit tests
                ├── ResponseTest.java       # Response unit tests
                ├── MicroWebFrameworkTest.java  # Framework tests
                └── IntegrationTest.java    # Integration tests
```

## Installation

### Prerequisites

- Java 19 or higher
- Maven 3.6 or higher
- Git

### Clone the Repository

```bash
git clone https://github.com/AngeLCuervo/Microframeworks-WEB.git
cd MicroWebFramework
```

### Build the Project

```bash
mvn clean compile
```

### Run Tests

```bash
mvn test
```

### Run the Application

```bash
mvn exec:java -Dexec.mainClass="org.example.Application"
```

Or build and run the JAR:

```bash
mvn package
java -jar target/MicroWebFramework-1.0-SNAPSHOT.jar
```

## Usage

### Basic Example

```java
import static org.example.MicroWebFramework.*;

public class MyApp {
    public static void main(String[] args) {
        // Configure static files location
        staticfiles("/webroot");
        
        // Define REST endpoints
        get("/hello", (req, res) -> "Hello " + req.getValues("name"));
        get("/pi", (req, res) -> String.valueOf(Math.PI));
        
        // Start the server
        start();
    }
}
```

### Access the Application

After starting the server, access:

- **Static Files**: http://localhost:8080/index.html
- **Hello API**: http://localhost:8080/App/hello?name=Pedro
- **Pi API**: http://localhost:8080/App/pi

## API Reference

### MicroWebFramework Class

#### `get(String path, RequestHandler handler)`

Registers a GET request handler for the specified path.

```java
get("/users", (req, res) -> getUserList());
```

#### `post(String path, RequestHandler handler)`

Registers a POST request handler for the specified path.

```java
post("/users", (req, res) -> createUser(req.getBody()));
```

#### `staticfiles(String path)`

Sets the directory where static files are located.

```java
staticfiles("/webroot");
// Files served from: target/classes/webroot/
```

#### `port(int portNumber)`

Sets the server port (default: 8080).

```java
port(3000);
```

#### `setApiPrefix(String prefix)`

Sets the prefix for REST API routes (default: "/App").

```java
setApiPrefix("/api/v1");
```

#### `start()`

Starts the web server.

```java
start();
```

### Request Class

| Method | Description |
|--------|-------------|
| `getValues(String name)` | Get query parameter value |
| `getQueryParam(String name)` | Alias for getValues |
| `getMethod()` | Get HTTP method (GET, POST, etc.) |
| `getPath()` | Get request path |
| `getHeader(String name)` | Get header value |
| `getBody()` | Get request body |
| `getQueryParams()` | Get all query parameters |

### Response Class

| Method | Description |
|--------|-------------|
| `setStatusCode(int code)` | Set HTTP status code |
| `setContentType(String type)` | Set content type |
| `setBody(String body)` | Set response body |
| `addHeader(String name, String value)` | Add custom header |
| `build()` | Build HTTP response string |

## Examples

### Hello World

```java
get("/hello", (req, res) -> "Hello World!");
// GET /App/hello → "Hello World!"
```

### Greeting with Name

```java
get("/greet", (req, res) -> {
    String name = req.getValues("name");
    if (name.isEmpty()) {
        name = "Guest";
    }
    return "Welcome, " + name + "!";
});
// GET /App/greet?name=John → "Welcome, John!"
```

### Calculator

```java
get("/calculate", (req, res) -> {
    double num1 = Double.parseDouble(req.getValues("num1"));
    double num2 = Double.parseDouble(req.getValues("num2"));
    String op = req.getValues("op");
    
    double result = switch (op) {
        case "add" -> num1 + num2;
        case "subtract" -> num1 - num2;
        case "multiply" -> num1 * num2;
        case "divide" -> num1 / num2;
        default -> 0;
    };
    
    return String.valueOf(result);
});
// GET /App/calculate?num1=10&num2=5&op=add → "15.0"
```

### Current Time

```java
get("/time", (req, res) -> {
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    return now.format(fmt);
});
// GET /App/time → "2026-03-02 14:30:45"
```

### Random Number

```java
get("/random", (req, res) -> {
    int min = Integer.parseInt(req.getValues("min"));
    int max = Integer.parseInt(req.getValues("max"));
    int random = min + (int)(Math.random() * (max - min + 1));
    return String.valueOf(random);
});
// GET /App/random?min=1&max=100 → "42"
```

## Testing

The project includes comprehensive automated tests using JUnit 5.

### Running Tests

```bash
mvn test
```

### Test Coverage

- **RequestTest.java**: Tests for query parameter parsing, headers, and request properties
- **ResponseTest.java**: Tests for response building, status codes, and headers
- **MicroWebFrameworkTest.java**: Tests for route registration and framework configuration
- **IntegrationTest.java**: End-to-end tests for complete request/response flows

### Test Results

```
[INFO] Tests run: 35, Failures: 0, Errors: 0, Skipped: 0
```

### Example Test

```java
@Test
@DisplayName("Test complete hello endpoint flow")
void testHelloEndpointFlow() {
    RequestHandler handler = (req, res) -> "Hello " + req.getValues("name");
    
    Request request = new Request("GET", "/App/hello", "HTTP/1.1");
    request.parseQueryString("name=Pedro");
    
    String result = handler.handle(request, new Response());
    
    assertEquals("Hello Pedro", result);
}
```

### Screenshots of Tests

After running `mvn test`, you should see:

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running org.example.RequestTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running org.example.ResponseTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running org.example.MicroWebFrameworkTest
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running org.example.IntegrationTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 41, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] BUILD SUCCESS
```

## Design Decisions

### 1. Static Methods for Framework API

The framework uses static methods (`get()`, `staticfiles()`, etc.) to provide a clean, DSL-like syntax similar to frameworks like Spark Java. This allows for concise route definitions without instantiating framework objects.

### 2. Functional Interface for Handlers

The `RequestHandler` functional interface enables the use of lambda expressions for defining route handlers, promoting a modern, functional programming style.

### 3. ConcurrentHashMap for Route Storage

Routes are stored in `ConcurrentHashMap` to ensure thread-safety in multi-threaded environments.

### 4. Classpath Resource Loading

Static files are loaded from the classpath, allowing them to be packaged in the JAR file for easy deployment.

### 5. Content-Type Detection

The framework automatically detects content types based on file extensions, supporting HTML, CSS, JavaScript, JSON, images, and more.



---

**Author**: Angel  
**Date**: March 2026
