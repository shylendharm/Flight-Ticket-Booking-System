package com.airline;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        // Check if user is logged in to show appropriate links
        HttpSession session = request.getSession(false);
        boolean isLoggedIn = (session != null && session.getAttribute("user") != null);

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("    <title>Airline Reservation System</title>");
        out.println("    <style>");
        out.println("        body {");
        out.println("            font-family: Arial, sans-serif;");
        out.println("            margin: 0;");
        out.println("            padding: 20px;");
        out.println("            background-color: #f5f5f5;");
        out.println("        }");
        out.println("        .container {");
        out.println("            max-width: 600px;");
        out.println("            margin: 0 auto;");
        out.println("            background-color: white;");
        out.println("            padding: 30px;");
        out.println("            border-radius: 8px;");
        out.println("            box-shadow: 0 2px 10px rgba(0,0,0,0.1);");
        out.println("        }");
        out.println("        h1 {");
        out.println("            color: #333;");
        out.println("            text-align: center;");
        out.println("            margin-bottom: 30px;");
        out.println("        }");
        out.println("        .nav-links {");
        out.println("            display: flex;");
        out.println("            flex-direction: column;");
        out.println("            gap: 15px;");
        out.println("        }");
        out.println("        .nav-link {");
        out.println("            display: block;");
        out.println("            padding: 15px;");
        out.println("            background-color: #007bff;");
        out.println("            color: white;");
        out.println("            text-align: center;");
        out.println("            text-decoration: none;");
        out.println("            border-radius: 4px;");
        out.println("            font-size: 18px;");
        out.println("            transition: background-color 0.3s;");
        out.println("        }");
        out.println("        .nav-link:hover {");
        out.println("            background-color: #0056b3;");
        out.println("            text-decoration: none;");
        out.println("        }");
        out.println("        .add-flight { background-color: #28a745; }");
        out.println("        .add-flight:hover { background-color: #218838; }");
        out.println("        .view-flights { background-color: #17a2b8; }");
        out.println("        .view-flights:hover { background-color: #138496; }");
        out.println("        .book-flight { background-color: #ffc107; color: #212529; }");
        out.println("        .book-flight:hover { background-color: #e0a800; }");
        out.println("        .view-bookings { background-color: #6f42c1; color: white; }");
        out.println("        .view-bookings:hover { background-color: #5a32a3; }");
        out.println("        .login-link { background-color: #6c757d; }");
        out.println("        .login-link:hover { background-color: #5a6268; }");
        out.println("        .logout-link { background-color: #dc3545; }");
        out.println("        .logout-link:hover { background-color: #c82333; }");
        out.println("        .welcome-bar {");
        out.println("            text-align: right;");
        out.println("            margin-bottom: 20px;");
        out.println("            font-style: italic;");
        out.println("            color: #6c757d;");
        out.println("        }");
        out.println("    </style>");
        out.println("</head>");
        out.println("<body>");
        out.println("    <div class='container'>");
        
        if (isLoggedIn) {
            out.println("        <div class='welcome-bar'>Welcome, " + session.getAttribute("user") + " | <a href='logout' class='logout-link' style='color: white; text-decoration: none;'>Logout</a></div>");
        } else {
            out.println("        <div class='welcome-bar'><a href='login' class='login-link' style='color: white; text-decoration: none; padding: 5px 10px;'>Login</a></div>");
        }
        
        out.println("        <h1>Airline Reservation System</h1>");
        out.println("        <div class='nav-links'>");
        out.println("            <a href='index.html' class='nav-link add-flight'>Add Flight</a>");
        out.println("            <a href='flights' class='nav-link view-flights'>View Flights</a>");
        out.println("            <a href='book' class='nav-link book-flight'>Book Flight</a>");
        out.println("            <a href='view-bookings' class='nav-link view-bookings'>View Bookings</a>");
        out.println("        </div>");
        out.println("    </div>");
        out.println("</body>");
        out.println("</html>");
    }
}