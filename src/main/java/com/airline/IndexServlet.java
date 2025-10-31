package com.airline;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class IndexServlet extends HttpServlet {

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
        out.println("    <title>Add Flight</title>");
        out.println("    <style>");
        out.println("        body {");
        out.println("            font-family: Arial, sans-serif;");
        out.println("            margin: 20px;");
        out.println("            background-color: #f5f5f5;");
        out.println("        }");
        out.println("        .container {");
        out.println("            max-width: 500px;");
        out.println("            margin: 0 auto;");
        out.println("            background-color: white;");
        out.println("            padding: 30px;");
        out.println("            border-radius: 8px;");
        out.println("            box-shadow: 0 2px 10px rgba(0,0,0,0.1);");
        out.println("        }");
        out.println("        h1 {");
        out.println("            color: #333;");
        out.println("            text-align: center;");
        out.println("        }");
        out.println("        .form-group {");
        out.println("            margin-bottom: 15px;");
        out.println("        }");
        out.println("        label {");
        out.println("            display: block;");
        out.println("            margin-bottom: 5px;");
        out.println("            font-weight: bold;");
        out.println("            color: #555;");
        out.println("        }");
        out.println("        input[type=\"text\"] {");
        out.println("            width: 100%;");
        out.println("            padding: 10px;");
        out.println("            border: 1px solid #ddd;");
        out.println("            border-radius: 4px;");
        out.println("            box-sizing: border-box;");
        out.println("        }");
        out.println("        input[type=\"submit\"] {");
        out.println("            background-color: #007bff;");
        out.println("            color: white;");
        out.println("            padding: 10px 20px;");
        out.println("            border: none;");
        out.println("            border-radius: 4px;");
        out.println("            cursor: pointer;");
        out.println("            width: 100%;");
        out.println("        }");
        out.println("        input[type=\"submit\"]:hover {");
        out.println("            background-color: #0056b3;");
        out.println("        }");
        out.println("        .back-link {");
        out.println("            display: block;");
        out.println("            text-align: center;");
        out.println("            margin-top: 10px;");
        out.println("            color: #007bff;");
        out.println("            text-decoration: none;");
        out.println("        }");
        out.println("        .back-link:hover {");
        out.println("            text-decoration: underline;");
        out.println("        }");
        out.println("        .nav-links {");
        out.println("            text-align: center;");
        out.println("            margin-bottom: 20px;");
        out.println("        }");
        out.println("        .nav-link {");
        out.println("            display: inline-block;");
        out.println("            padding: 8px 15px;");
        out.println("            background-color: #6c757d;");
        out.println("            color: white;");
        out.println("            text-decoration: none;");
        out.println("            border-radius: 4px;");
        out.println("            margin: 0 5px;");
        out.println("        }");
        out.println("        .nav-link:hover {");
        out.println("            background-color: #5a6268;");
        out.println("        }");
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
            out.println("        <div class='welcome-bar'>Welcome, " + session.getAttribute("user") + " | <a href='logout' style='color: #6c757d; text-decoration: none;'>Logout</a></div>");
        } else {
            out.println("        <div class='welcome-bar'><a href='login' style='color: #6c757d; text-decoration: none;'>Login</a></div>");
        }
        
        out.println("        <div class='nav-links'>");
        out.println("            <a href='home.html' class='nav-link'>Home</a>");
        out.println("            <a href='flights' class='nav-link'>View Flights</a>");
        out.println("            <a href='book' class='nav-link'>Book Flight</a>");
        out.println("            <a href='view-bookings' class='nav-link'>View Bookings</a>");
        out.println("        </div>");
        
        out.println("        <h1>Add Flight</h1>");
        out.println("        <form action='flights' method='post'>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='name'>Flight Name:</label>");
        out.println("                <input type='text' id='name' name='name' placeholder='e.g., American Airlines 101' required>");
        out.println("            </div>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='fromCity'>From City:</label>");
        out.println("                <input type='text' id='fromCity' name='fromCity' placeholder='e.g., New York' required>");
        out.println("            </div>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='toCity'>To City:</label>");
        out.println("                <input type='text' id='toCity' name='toCity' placeholder='e.g., Los Angeles' required>");
        out.println("            </div>");
        out.println("            <input type='submit' value='Add Flight'>");
        out.println("        </form>");
        out.println("        <a href='flights' class='back-link'>View Flights</a>");
        out.println("    </div>");
        out.println("</body>");
        out.println("</html>");
    }
}