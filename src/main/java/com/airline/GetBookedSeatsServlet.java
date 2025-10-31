package com.airline;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class GetBookedSeatsServlet extends HttpServlet {

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Check if user is logged in
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            // This is an AJAX call, so send a special response that can be handled by JavaScript
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"unauthorized\"}");
            return;
        }
        // If logged in, proceed with normal request
        super.service(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String flightIdStr = request.getParameter("flightId");
        
        if (flightIdStr == null || flightIdStr.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Flight ID is required");
            return;
        }
        
        int flightId;
        try {
            flightId = Integer.parseInt(flightIdStr);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid flight ID format");
            return;
        }

        Connection conn = null;
        PreparedStatement bookedSeatsStmt = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            if (conn == null) {
                throw new ServletException("Failed to get database connection");
            }

            // Get all booked seats for the selected flight
            String sql = "SELECT seat_number FROM passengers WHERE flight_id = ? AND seat_number IS NOT NULL";
            bookedSeatsStmt = conn.prepareStatement(sql);
            bookedSeatsStmt.setInt(1, flightId);
            rs = bookedSeatsStmt.executeQuery();
            
            List<String> bookedSeats = new ArrayList<>();
            while (rs.next()) {
                Integer seatNumber = rs.getInt("seat_number");
                if (rs.wasNull()) {
                    continue; // Skip null seat numbers
                }
                bookedSeats.add(String.valueOf(seatNumber));
            }
            
            // Set response content type to JSON
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            
            PrintWriter out = response.getWriter();
            out.print("[");
            for (int i = 0; i < bookedSeats.size(); i++) {
                out.print("\"" + bookedSeats.get(i) + "\"");
                if (i < bookedSeats.size() - 1) {
                    out.print(",");
                }
            }
            out.print("]");
            
        } catch (SQLException e) {
            System.err.println("Database error occurred while retrieving booked seats");
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error occurred");
        } finally {
            // Close resources in reverse order
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    System.err.println("Error closing ResultSet: " + e.getMessage());
                }
            }
            if (bookedSeatsStmt != null) {
                try {
                    bookedSeatsStmt.close();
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
}