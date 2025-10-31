package com.airline;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showLoginForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        // Validation
        if (username == null || username.trim().isEmpty()) {
            request.setAttribute("errorMessage", "Username is required");
            showLoginForm(request, response);
            return;
        }
        
        if (password == null || password.trim().isEmpty()) {
            request.setAttribute("errorMessage", "Password is required");
            showLoginForm(request, response);
            return;
        }
        
        // Limit username length to prevent potential attacks
        if (username.length() > 50) {
            request.setAttribute("errorMessage", "Username is too long");
            showLoginForm(request, response);
            return;
        }
        
        // Check for SQL injection patterns in username
        if (containsSqlInjectionPattern(username)) {
            request.setAttribute("errorMessage", "Invalid characters in username");
            showLoginForm(request, response);
            return;
        }
        
        try {
            // Verify user credentials against database
            if (DBConnection.verifyUser(username.trim(), password)) {
                // Successful login - create session
                HttpSession session = request.getSession();
                session.setAttribute("user", username.trim());
                
                // Redirect to home page
                response.sendRedirect("home.html");
            } else {
                // Failed login - show error
                request.setAttribute("errorMessage", "Invalid username or password");
                showLoginForm(request, response);
            }
        } catch (Exception e) {
            System.err.println("Error during login: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("errorMessage", "An error occurred during login. Please try again.");
            showLoginForm(request, response);
        }
    }
    
    // Helper method to detect potential SQL injection patterns
    private boolean containsSqlInjectionPattern(String input) {
        if (input == null) return false;
        String lowerInput = input.toLowerCase();
        return lowerInput.contains("' or ") || 
               lowerInput.contains("\" or ") || 
               lowerInput.contains("1=1") || 
               lowerInput.contains("select ") || 
               lowerInput.contains("union ") || 
               lowerInput.contains("drop ") || 
               lowerInput.contains("insert ") || 
               lowerInput.contains("update ") || 
               lowerInput.contains("delete ");
    }
    
    private void showLoginForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        // Get any error message from request
        String errorMessage = (String) request.getAttribute("errorMessage");
        
        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Login</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f5f5f5; }");
        out.println(".container { max-width: 400px; margin: 100px auto; background-color: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }");
        out.println("h1 { color: #333; text-align: center; margin-bottom: 20px; }");
        out.println(".form-group { margin-bottom: 15px; }");
        out.println("label { display: block; margin-bottom: 5px; font-weight: bold; color: #555; }");
        out.println("input[type='text'], input[type='password'] { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; }");
        out.println("input[type='submit'] { background-color: #007bff; color: white; padding: 10px 20px; border: none; border-radius: 4px; cursor: pointer; width: 100%; }");
        out.println("input[type='submit']:hover { background-color: #0056b3; }");
        out.println(".error { color: red; margin-bottom: 10px; text-align: center; }");
        out.println(".back-link { display: block; text-align: center; margin-top: 15px; color: #007bff; text-decoration: none; }");
        out.println(".back-link:hover { text-decoration: underline; }");
        out.println("</style>");
        out.println("</head><body>");
        out.println("<div class='container'>");
        out.println("<h1>Login</h1>");
        
        if (errorMessage != null) {
            out.println("<div class='error'>" + errorMessage + "</div>");
        }
        
        out.println("<form method='post' action='login'>");
        out.println("<div class='form-group'>");
        out.println("<label for='username'>Username:</label>");
        out.println("<input type='text' id='username' name='username' required>");
        out.println("</div>");
        out.println("<div class='form-group'>");
        out.println("<label for='password'>Password:</label>");
        out.println("<input type='password' id='password' name='password' required>");
        out.println("</div>");
        out.println("<input type='submit' value='Login'>");
        out.println("</form>");
        out.println("</div>");
        out.println("</body></html>");
    }
}