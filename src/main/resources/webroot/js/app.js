/**
 * MicroWebFramework - Demo Application JavaScript
 * 
 * This script provides interactive functionality for testing
 * the REST API endpoints of the MicroWebFramework.
 */

// Base URL for API calls
const API_BASE = '/App';

/**
 * Makes an HTTP GET request to the specified endpoint.
 * 
 * @param {string} endpoint - The API endpoint
 * @param {Object} params - Query parameters as key-value pairs
 * @returns {Promise<string>} - The response text
 */
async function fetchApi(endpoint, params = {}) {
    // Build query string
    const queryString = Object.keys(params).length > 0
        ? '?' + new URLSearchParams(params).toString()
        : '';
    
    const url = `${API_BASE}${endpoint}${queryString}`;
    
    try {
        const response = await fetch(url);
        const text = await response.text();
        return text;
    } catch (error) {
        throw new Error(`Failed to fetch ${url}: ${error.message}`);
    }
}

/**
 * Displays a result in the specified element.
 * 
 * @param {string} elementId - The ID of the result element
 * @param {string} content - The content to display
 * @param {boolean} isError - Whether this is an error message
 */
function showResult(elementId, content, isError = false) {
    const element = document.getElementById(elementId);
    element.textContent = content;
    element.classList.add('show');
    element.classList.toggle('error', isError);
}

/**
 * Tests the /hello endpoint with the name from the input field.
 */
async function testHello() {
    const name = document.getElementById('nameInput').value || 'World';
    const resultElement = document.getElementById('helloResult');
    
    resultElement.classList.add('loading');
    
    try {
        const result = await fetchApi('/hello', { name: name });
        showResult('helloResult', `Response: ${result}\n\nURL: ${API_BASE}/hello?name=${encodeURIComponent(name)}`);
    } catch (error) {
        showResult('helloResult', `Error: ${error.message}`, true);
    }
    
    resultElement.classList.remove('loading');
}

/**
 * Tests the /pi endpoint.
 */
async function testPi() {
    const resultElement = document.getElementById('piResult');
    
    resultElement.classList.add('loading');
    
    try {
        const result = await fetchApi('/pi');
        showResult('piResult', `π = ${result}\n\nURL: ${API_BASE}/pi`);
    } catch (error) {
        showResult('piResult', `Error: ${error.message}`, true);
    }
    
    resultElement.classList.remove('loading');
}

/**
 * Tests the /calculate endpoint with the numbers and operation from the inputs.
 */
async function testCalculate() {
    const num1 = document.getElementById('num1Input').value;
    const num2 = document.getElementById('num2Input').value;
    const operation = document.getElementById('operationSelect').value;
    const resultElement = document.getElementById('calcResult');
    
    resultElement.classList.add('loading');
    
    try {
        const result = await fetchApi('/calculate', { 
            num1: num1, 
            num2: num2, 
            op: operation 
        });
        
        const operatorSymbol = {
            'add': '+',
            'subtract': '-',
            'multiply': '×',
            'divide': '÷'
        }[operation] || operation;
        
        showResult('calcResult', 
            `${num1} ${operatorSymbol} ${num2} = ${result}\n\n` +
            `URL: ${API_BASE}/calculate?num1=${num1}&num2=${num2}&op=${operation}`);
    } catch (error) {
        showResult('calcResult', `Error: ${error.message}`, true);
    }
    
    resultElement.classList.remove('loading');
}

/**
 * Initialize the application when the DOM is loaded.
 */
document.addEventListener('DOMContentLoaded', function() {
    console.log('MicroWebFramework Demo Application Loaded');
    
    // Add enter key support for the name input
    document.getElementById('nameInput').addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            testHello();
        }
    });
    
    // Add enter key support for calculator inputs
    ['num1Input', 'num2Input'].forEach(id => {
        document.getElementById(id).addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                testCalculate();
            }
        });
    });
});

// Export functions for global access
window.testHello = testHello;
window.testPi = testPi;
window.testCalculate = testCalculate;
