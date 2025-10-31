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
import jakarta.servlet.http.HttpSession;

public class ViewBookingsServlet extends HttpServlet {

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Check if user is logged in
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            // Redirect to login page if not logged in
            response.sendRedirect("login");
            return;
        }
        // If logged in, proceed with normal request
        super.service(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        Connection conn = null;
        PreparedStatement selectStmt = null;
        ResultSet rs = null;
        try {
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Flight Bookings</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 20px; }");
            out.println("table { border-collapse: collapse; width: 100%; margin-top: 20px; }");
            out.println("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
            out.println("th { background-color: #f2f2f2; }");
            out.println("tr:nth-child(even) { background-color: #f9f9f9; }");
            out.println("a { color: #007bff; text-decoration: none; margin-right: 15px; }");
            out.println("a:hover { text-decoration: underline; }");
            out.println("</style>");
            out.println("</head><body>");
            out.println("<h1>Flight Bookings</h1>");

            conn = DBConnection.getConnection();
            if (conn == null) {
                throw new ServletException("Failed to get database connection");
            }

            // Query to get passengers with flight details and seat number
            String sql = "SELECT p.id, p.name as passenger_name, p.email, p.flight_id, p.seat_number, f.name as flight_name, f.fromCity, f.toCity " +
                         "FROM passengers p " +
                         "LEFT JOIN flights f ON p.flight_id = f.id " +
                         "ORDER BY p.id";
            selectStmt = conn.prepareStatement(sql);
            rs = selectStmt.executeQuery();
            
            out.println("<table>");
            out.println("<tr><th>Booking ID</th><th>Passenger Name</th><th>Email</th><th>Flight Name</th><th>From City</th><th>To City</th><th>Seat Number</th></tr>");
            boolean hasBookings = false;
            while (rs.next()) {
                hasBookings = true;
                out.println("<tr>");
                out.println("<td>" + rs.getInt("id") + "</td>");
                out.println("<td>" + escapeHtml(rs.getString("passenger_name")) + "</td>");
                out.println("<td>" + escapeHtml(rs.getString("email")) + "</td>");
                out.println("<td>" + escapeHtml(rs.getString("flight_name")) + "</td>");
                out.println("<td>" + escapeHtml(rs.getString("fromCity")) + "</td>");
                out.println("<td>" + escapeHtml(rs.getString("toCity")) + "</td>");
                out.println("<td>" + (rs.getObject("seat_number") != null ? rs.getInt("seat_number") : "Not selected") + "</td>");
                out.println("</tr>");
            }
            
            if (!hasBookings) {
                out.println("<tr><td colspan='7'>No bookings found. <a href='book'>Book a flight now</a></td></tr>");
            }
            out.println("</table>");
        } catch (SQLException e) {
            System.err.println("Database error occurred while retrieving bookings");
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
            if (selectStmt != null) {
                try {
                    selectStmt.close();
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

        out.println("<a href='index.html'>Home</a>");
        out.println("<a href='book'>Book Another Flight</a>");
        out.println("</body></html>");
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