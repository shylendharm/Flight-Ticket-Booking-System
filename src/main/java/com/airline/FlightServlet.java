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

public class FlightServlet extends HttpServlet {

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
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if ("delete".equals(action)) {
            deleteFlight(request, response);
        } else if ("update".equals(action)) {
            updateFlight(request, response);
        } else if ("edit_form".equals(action)) {
            showEditFormForPost(request, response);
        } else {
            addFlight(request, response);
        }
    }
    
    private void addFlight(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = request.getParameter("name");
        String fromCity = request.getParameter("fromCity");
        String toCity = request.getParameter("toCity");

        // Basic validation
        if (name == null || name.trim().isEmpty() || 
            fromCity == null || fromCity.trim().isEmpty() || 
            toCity == null || toCity.trim().isEmpty()) {
            response.setContentType("text/html;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Error</title></head><body>");
            out.println("<h2>Error: All fields are required!</h2>");
            out.println("<a href='index.html'>Go back to add flight</a>");
            out.println("</body></html>");
            return;
        }

        Connection conn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement insertStmt = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            if (conn == null) {
                throw new ServletException("Failed to get database connection");
            }

            // Check if flight already exists (same name, fromCity, toCity)
            String checkSql = "SELECT COUNT(*) FROM flights WHERE name = ? AND fromCity = ? AND toCity = ?";
            checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, name.trim());
            checkStmt.setString(2, fromCity.trim());
            checkStmt.setString(3, toCity.trim());
            rs = checkStmt.executeQuery();
            int count = 0;
            if (rs.next()) {
                count = rs.getInt(1);
            }

            if (count > 0) {
                response.setContentType("text/html;charset=UTF-8");
                PrintWriter out = response.getWriter();
                out.println("<!DOCTYPE html>");
                out.println("<html><head><title>Error</title></head><body>");
                out.println("<h2>Error: This flight already exists!</h2>");
                out.println("<a href='index.html'>Go back to add flight</a>");
                out.println("</body></html>");
                return;
            }

            // Insert new flight
            String sql = "INSERT INTO flights (name, fromCity, toCity, capacity) VALUES (?, ?, ?, 100)";
            insertStmt = conn.prepareStatement(sql);
            insertStmt.setString(1, name.trim());
            insertStmt.setString(2, fromCity.trim());
            insertStmt.setString(3, toCity.trim());
            insertStmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Database error occurred while adding flight");
            e.printStackTrace();
            throw new ServletException("Database error", e);
        } finally {
            // Close resources in reverse order
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    System.err.println("Error closing ResultSet: " + e.getMessage());
                }
            }
            if (checkStmt != null) {
                try {
                    checkStmt.close();
                } catch (SQLException e) {
                    System.err.println("Error closing PreparedStatement: " + e.getMessage());
                }
            }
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

        // Redirect to GET page to view all flights
        response.sendRedirect("flights");
    }
    
    private void deleteFlight(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String flightIdStr = request.getParameter("flightId");
        
        if (flightIdStr == null || flightIdStr.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Flight ID is required for deletion");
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
        PreparedStatement deleteStmt = null;
        try {
            conn = DBConnection.getConnection();
            if (conn == null) {
                throw new ServletException("Failed to get database connection");
            }

            // Delete flight
            String sql = "DELETE FROM flights WHERE id = ?";
            deleteStmt = conn.prepareStatement(sql);
            deleteStmt.setInt(1, flightId);
            int rowsAffected = deleteStmt.executeUpdate();
            
            if (rowsAffected == 0) {
                // No flight was deleted, possibly because it didn't exist
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Flight not found");
                return;
            }

        } catch (SQLException e) {
            System.err.println("Database error occurred while deleting flight");
            e.printStackTrace();
            throw new ServletException("Database error", e);
        } finally {
            // Close resources in reverse order
            if (deleteStmt != null) {
                try {
                    deleteStmt.close();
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

        // Redirect to GET page to view remaining flights
        response.sendRedirect("flights");
    }
    
    private void updateFlight(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String flightIdStr = request.getParameter("flightId");
        String name = request.getParameter("name");
        String fromCity = request.getParameter("fromCity");
        String toCity = request.getParameter("toCity");

        // Basic validation
        if (flightIdStr == null || flightIdStr.trim().isEmpty() ||
            name == null || name.trim().isEmpty() || 
            fromCity == null || fromCity.trim().isEmpty() || 
            toCity == null || toCity.trim().isEmpty()) {
            response.setContentType("text/html;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Error</title></head><body>");
            out.println("<h2>Error: All fields are required!</h2>");
            out.println("<a href='flights'>Go back to flights list</a>");
            out.println("</body></html>");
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
        PreparedStatement updateStmt = null;
        try {
            conn = DBConnection.getConnection();
            if (conn == null) {
                throw new ServletException("Failed to get database connection");
            }

            // Update flight
            String sql = "UPDATE flights SET name=?, fromCity=?, toCity=? WHERE id=?";
            updateStmt = conn.prepareStatement(sql);
            updateStmt.setString(1, name.trim());
            updateStmt.setString(2, fromCity.trim());
            updateStmt.setString(3, toCity.trim());
            updateStmt.setInt(4, flightId);
            int rowsAffected = updateStmt.executeUpdate();
            
            if (rowsAffected == 0) {
                // No flight was updated, possibly because it didn't exist
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Flight not found");
                return;
            }

        } catch (SQLException e) {
            System.err.println("Database error occurred while updating flight");
            e.printStackTrace();
            throw new ServletException("Database error", e);
        } finally {
            // Close resources in reverse order
            if (updateStmt != null) {
                try {
                    updateStmt.close();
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

        // Redirect to GET page to view updated flights
        response.sendRedirect("flights");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if ("edit".equals(action)) {
            showEditForm(request, response);
        } else {
            showFlightsList(request, response);
        }
    }
    
    private void showFlightsList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        Connection conn = null;
        PreparedStatement selectStmt = null;
        ResultSet rs = null;
        try {
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Available Flights</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 20px; }");
            out.println("table { border-collapse: collapse; width: 100%; margin-top: 20px; }");
            out.println("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
            out.println("th { background-color: #f2f2f2; }");
            out.println("tr:nth-child(even) { background-color: #f9f9f9; }");
            out.println("a { color: #007bff; text-decoration: none; margin-right: 15px; }");
            out.println("a:hover { text-decoration: underline; }");
            out.println("button { background-color: #dc3545; color: white; border: none; padding: 6px 12px; cursor: pointer; margin: 0 5px; }");
            out.println("button:hover { background-color: #c82333; }");
            out.println(".edit-btn { background-color: #28a745; }");
            out.println(".edit-btn:hover { background-color: #218838; }");
            out.println("</style>");
            out.println("</head><body>");
            out.println("<h1>Available Flights</h1>");

            conn = DBConnection.getConnection();
            if (conn == null) {
                throw new ServletException("Failed to get database connection");
            }

            selectStmt = conn.prepareStatement("SELECT * FROM flights");
            rs = selectStmt.executeQuery();
            
            out.println("<table>");
            out.println("<tr><th>ID</th><th>Flight Name</th><th>From City</th><th>To City</th><th>Actions</th></tr>");
            while (rs.next()) {
                out.println("<tr>");
                out.println("<td>" + rs.getInt("id") + "</td>");
                out.println("<td>" + escapeHtml(rs.getString("name")) + "</td>");
                out.println("<td>" + escapeHtml(rs.getString("fromCity")) + "</td>");
                out.println("<td>" + escapeHtml(rs.getString("toCity")) + "</td>");
                out.println("<td>");
                out.println("<form method='GET' action='book' style='display: inline;'>");
                out.println("<input type='hidden' name='flightId' value='" + rs.getInt("id") + "'>");
                out.println("<button type='submit' class='edit-btn' style='background-color: #007bff;'>Book</button>");
                out.println("</form>");
                
                out.println("<form method='POST' action='flights' style='display: inline;'>");
                out.println("<input type='hidden' name='action' value='edit_form'>");
                out.println("<input type='hidden' name='flightId' value='" + rs.getInt("id") + "'>");
                out.println("<button type='submit' class='edit-btn'>Edit</button>");
                out.println("</form>");
                
                out.println("<form method='POST' action='flights' style='display: inline;' onsubmit='return confirm(\"Are you sure you want to delete this flight?\");'>");
                out.println("<input type='hidden' name='action' value='delete'>");
                out.println("<input type='hidden' name='flightId' value='" + rs.getInt("id") + "'>");
                out.println("<button type='submit'>Delete</button>");
                out.println("</form>");
                out.println("</td>");
                out.println("</tr>");
            }
            out.println("</table>");
        } catch (SQLException e) {
            System.err.println("Database error occurred while retrieving flights");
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

        out.println("<a href='index.html'>Add New Flight</a>");
        out.println("</body></html>");
    }
    
    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String flightIdStr = request.getParameter("id");
        String name = request.getParameter("name");
        String fromCity = request.getParameter("fromCity");
        String toCity = request.getParameter("toCity");
        
        if (flightIdStr == null || flightIdStr.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Flight ID is required for editing");
            return;
        }
        
        int flightId;
        try {
            flightId = Integer.parseInt(flightIdStr);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid flight ID format");
            return;
        }

        showEditFormWithDetails(request, response, flightId, name, fromCity, toCity);
    }
    
    private void showEditFormForPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String flightIdStr = request.getParameter("flightId");
        
        if (flightIdStr == null || flightIdStr.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Flight ID is required for editing");
            return;
        }
        
        int flightId;
        try {
            flightId = Integer.parseInt(flightIdStr);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid flight ID format");
            return;
        }

        // Get flight details from database to populate the form
        String name = null;
        String fromCity = null;
        String toCity = null;
        
        Connection conn = null;
        PreparedStatement selectStmt = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            if (conn == null) {
                throw new ServletException("Failed to get database connection");
            }

            String sql = "SELECT name, fromCity, toCity FROM flights WHERE id = ?";
            selectStmt = conn.prepareStatement(sql);
            selectStmt.setInt(1, flightId);
            rs = selectStmt.executeQuery();
            
            if (rs.next()) {
                name = rs.getString("name");
                fromCity = rs.getString("fromCity");
                toCity = rs.getString("toCity");
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Flight not found");
                return;
            }
        } catch (SQLException e) {
            System.err.println("Database error occurred while retrieving flight for editing");
            e.printStackTrace();
            throw new ServletException("Database error", e);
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
        
        showEditFormWithDetails(request, response, flightId, name, fromCity, toCity);
    }
    
    private void showEditFormWithDetails(HttpServletRequest request, HttpServletResponse response, int flightId, String name, String fromCity, String toCity)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Edit Flight</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 20px; }");
        out.println("form { max-width: 500px; margin: 20px 0; }");
        out.println("label { display: inline-block; width: 100px; margin-bottom: 10px; }");
        out.println("input[type='text'] { width: 200px; padding: 5px; margin-bottom: 10px; }");
        out.println("input[type='submit'], input[type='button'] { padding: 8px 15px; margin: 5px; cursor: pointer; }");
        out.println("a { color: #007bff; text-decoration: none; margin-right: 15px; }");
        out.println("a:hover { text-decoration: underline; }");
        out.println("</style>");
        out.println("</head><body>");
        out.println("<h1>Edit Flight</h1>");
        
        out.println("<form action='flights' method='post'>");
        out.println("<input type='hidden' name='action' value='update'>");
        out.println("<input type='hidden' name='flightId' value='" + flightId + "'>");
        out.println("<label for='name'>Flight Name:</label>");
        out.println("<input type='text' id='name' name='name' value='" + escapeHtml(name) + "' required><br>");
        out.println("<label for='fromCity'>From City:</label>");
        out.println("<input type='text' id='fromCity' name='fromCity' value='" + escapeHtml(fromCity) + "' required><br>");
        out.println("<label for='toCity'>To City:</label>");
        out.println("<input type='text' id='toCity' name='toCity' value='" + escapeHtml(toCity) + "' required><br>");
        out.println("<input type='submit' value='Update Flight'>");
        out.println("<input type='button' value='Cancel' onclick='window.location=\"flights\";'>");
        out.println("</form>");
        
        out.println("<a href='flights'>Back to Flights List</a>");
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
