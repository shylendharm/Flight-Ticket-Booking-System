package com.airline;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class BookFlightServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showBookingForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String flightIdStr = request.getParameter("flightId");

        // Basic validation
        if (name == null || name.trim().isEmpty() || 
            email == null || email.trim().isEmpty() || 
            flightIdStr == null || flightIdStr.trim().isEmpty()) {
            response.setContentType("text/html;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Error</title></head><body>");
            out.println("<h2>Error: All fields are required!</h2>");
            out.println("<a href='book'>Go back to booking form</a>");
            out.println("</body></html>");
            return;
        }

        int flightId;
        try {
            flightId = Integer.parseInt(flightIdStr);
        } catch (NumberFormatException e) {
            response.setContentType("text/html;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Error</title></head><body>");
            out.println("<h2>Error: Invalid flight ID!</h2>");
            out.println("<a href='book'>Go back to booking form</a>");
            out.println("</body></html>");
            return;
        }

        Connection conn = null;
        PreparedStatement insertStmt = null;
        try {
            conn = DBConnection.getConnection();
            if (conn == null) {
                throw new ServletException("Failed to get database connection");
            }

            // Insert new passenger
            String sql = "INSERT INTO passengers (name, email, flight_id) VALUES (?, ?, ?)";
            insertStmt = conn.prepareStatement(sql);
            insertStmt.setString(1, name.trim());
            insertStmt.setString(2, email.trim());
            insertStmt.setInt(3, flightId);
            insertStmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Database error occurred while booking flight");
            e.printStackTrace();
            throw new ServletException("Database error", e);
        } finally {
            // Close resources in reverse order
            if (insertStmt != null) {
                try {
                    insertStmt.close();
                } catch (SQLException e) {
                    System.err.println("Error closing PreparedStatement: " + e.getMessage());
                }
            }
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error closing Connection: " + e.getMessage());
                }
            }
        }

        // Redirect to confirmation page
        response.sendRedirect("booking-confirmation");
    }
    
    private void showBookingForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        Connection conn = null;
        PreparedStatement flightsStmt = null;
        ResultSet rs = null;
        try {
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Book Flight</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 20px; background-color: #f5f5f5; }");
            out.println(".container { max-width: 500px; margin: 0 auto; background-color: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }");
            out.println("h1 { color: #333; text-align: center; }");
            out.println(".form-group { margin-bottom: 15px; }");
            out.println("label { display: block; margin-bottom: 5px; font-weight: bold; color: #555; }");
            out.println("select, input[type='text'] { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; }");
            out.println("input[type='submit'] { background-color: #007bff; color: white; padding: 10px 20px; border: none; border-radius: 4px; cursor: pointer; width: 100%; }");
            out.println("input[type='submit']:hover { background-color: #0056b3; }");
            out.println(".back-link { display: block; text-align: center; margin-top: 20px; color: #007bff; text-decoration: none; }");
            out.println(".back-link:hover { text-decoration: underline; }");
            out.println("</style>");
            out.println("</head><body>");
            out.println("<div class='container'>");
            out.println("<h1>Book Flight</h1>");

            conn = DBConnection.getConnection();
            if (conn == null) {
                throw new ServletException("Failed to get database connection");
            }

            // Get available flights
            flightsStmt = conn.prepareStatement("SELECT * FROM flights ORDER BY name");
            rs = flightsStmt.executeQuery();
            
            out.println("<form action='book' method='post'>");
            out.println("<div class='form-group'>");
            out.println("<label for='name'>Passenger Name:</label>");
            out.println("<input type='text' id='name' name='name' placeholder='Enter passenger name' required>");
            out.println("</div>");
            out.println("<div class='form-group'>");
            out.println("<label for='email'>Email:</label>");
            out.println("<input type='text' id='email' name='email' placeholder='Enter email address' required>");
            out.println("</div>");
            out.println("<div class='form-group'>");
            out.println("<label for='flightId'>Select Flight:</label>");
            out.println("<select id='flightId' name='flightId' required>");
            out.println("<option value=''>-- Select a Flight --</option>");
            
            while (rs.next()) {
                out.println("<option value='" + rs.getInt("id") + "'>" + 
                    escapeHtml(rs.getString("name")) + " (" + 
                    escapeHtml(rs.getString("fromCity")) + " to " + 
                    escapeHtml(rs.getString("toCity")) + ")</option>");
            }
            
            out.println("</select>");
            out.println("</div>");
            out.println("<input type='submit' value='Book Flight'>");
            out.println("</form>");
            
            out.println("<a href='index.html' class='back-link'>Home</a>");
            out.println("<a href='view-bookings' class='back-link'>View Bookings</a>");
            out.println("</div>");
            out.println("</body></html>");
        } catch (SQLException e) {
            System.err.println("Database error occurred while retrieving flights for booking");
            e.printStackTrace();
            out.println("<p>Error: Database error occurred</p>");
        } finally {
            // Close resources in reverse order
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    System.err.println("Error closing ResultSet: " + e.getMessage());
                }
            }
            if (flightsStmt != null) {
                try {
                    flightsStmt.close();
                } catch (SQLException e) {
                    System.err.println("Error closing PreparedStatement: " + e.getMessage());
                }
            }
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error closing Connection: " + e.getMessage());
                }
            }
        }
    }
    
    // Helper method to escape HTML to prevent XSS
    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#x27;");
    }
}