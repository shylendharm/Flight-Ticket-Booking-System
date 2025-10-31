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

public class BookFlightServlet extends HttpServlet {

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
        showBookingForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String flightIdStr = request.getParameter("flightId");
        String seatNumberStr = request.getParameter("seatNumber");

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
        Integer seatNumber = null;
        try {
            flightId = Integer.parseInt(flightIdStr);
            if (seatNumberStr != null && !seatNumberStr.trim().isEmpty()) {
                seatNumber = Integer.parseInt(seatNumberStr);
            }
        } catch (NumberFormatException e) {
            response.setContentType("text/html;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Error</title></head><body>");
            out.println("<h2>Error: Invalid flight ID or seat number!</h2>");
            out.println("<a href='book'>Go back to booking form</a>");
            out.println("</body></html>");
            return;
        }

        Connection conn = null;
        PreparedStatement insertStmt = null;
        PreparedStatement checkAvailabilityStmt = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            if (conn == null) {
                throw new ServletException("Failed to get database connection");
            }

            // Check if the selected seat is already booked
            if (seatNumber != null) {
                String checkSql = "SELECT COUNT(*) FROM passengers WHERE flight_id = ? AND seat_number = ?";
                checkAvailabilityStmt = conn.prepareStatement(checkSql);
                checkAvailabilityStmt.setInt(1, flightId);
                checkAvailabilityStmt.setInt(2, seatNumber);
                rs = checkAvailabilityStmt.executeQuery();
                
                if (rs.next() && rs.getInt(1) > 0) {
                    // Seat is already booked
                    response.setContentType("text/html;charset=UTF-8");
                    PrintWriter out = response.getWriter();
                    out.println("<!DOCTYPE html>");
                    out.println("<html><head><title>Error</title></head><body>");
                    out.println("<h2>Error: Selected seat is already booked. Please select another seat.</h2>");
                    out.println("<a href='book'>Go back to booking form</a>");
                    out.println("</body></html>");
                    return;
                }
            }

            // Check flight capacity and count existing passengers
            String capacitySql = "SELECT capacity FROM flights WHERE id = ?";
            PreparedStatement capacityStmt = conn.prepareStatement(capacitySql);
            capacityStmt.setInt(1, flightId);
            ResultSet capacityRs = capacityStmt.executeQuery();
            
            int capacity = 100; // default
            if (capacityRs.next()) {
                capacity = capacityRs.getInt("capacity");
            }
            capacityRs.close();
            capacityStmt.close();

            // Count existing passengers for this flight
            String countSql = "SELECT COUNT(*) FROM passengers WHERE flight_id = ?";
            PreparedStatement countStmt = conn.prepareStatement(countSql);
            countStmt.setInt(1, flightId);
            ResultSet countRs = countStmt.executeQuery();
            
            int passengerCount = 0;
            if (countRs.next()) {
                passengerCount = countRs.getInt(1);
            }
            countRs.close();
            countStmt.close();
            
            // Check if flight is full
            if (passengerCount >= capacity) {
                response.setContentType("text/html;charset=UTF-8");
                PrintWriter out = response.getWriter();
                out.println("<!DOCTYPE html>");
                out.println("<html><head><title>Error</title></head><body>");
                out.println("<h2>Error: Flight is full. No more seats available.</h2>");
                out.println("<a href='book'>Go back to booking form</a>");
                out.println("</body></html>");
                return;
            }

            // Insert new passenger with seat number
            String sql;
            if (seatNumber != null) {
                sql = "INSERT INTO passengers (name, email, flight_id, seat_number) VALUES (?, ?, ?, ?)";
                insertStmt = conn.prepareStatement(sql);
                insertStmt.setString(1, name.trim());
                insertStmt.setString(2, email.trim());
                insertStmt.setInt(3, flightId);
                insertStmt.setInt(4, seatNumber);
            } else {
                sql = "INSERT INTO passengers (name, email, flight_id) VALUES (?, ?, ?)";
                insertStmt = conn.prepareStatement(sql);
                insertStmt.setString(1, name.trim());
                insertStmt.setString(2, email.trim());
                insertStmt.setInt(3, flightId);
            }
            insertStmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Database error occurred while booking flight");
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
            if (checkAvailabilityStmt != null) {
                try {
                    checkAvailabilityStmt.close();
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

        // Redirect to confirmation page
        response.sendRedirect("booking-confirmation");
    }
    
    private void showBookingForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        Connection conn = null;
        PreparedStatement flightsStmt = null;
        PreparedStatement bookedSeatsStmt = null;
        ResultSet rs = null;
        ResultSet bookedRs = null;
        try {
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Book Flight</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 20px; background-color: #f5f5f5; }");
            out.println(".container { max-width: 700px; margin: 0 auto; background-color: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }");
            out.println("h1 { color: #333; text-align: center; }");
            out.println(".form-group { margin-bottom: 15px; }");
            out.println("label { display: block; margin-bottom: 5px; font-weight: bold; color: #555; }");
            out.println("select, input[type='text'] { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; }");
            out.println("input[type='submit'] { background-color: #007bff; color: white; padding: 10px 20px; border: none; border-radius: 4px; cursor: pointer; width: 100%; }");
            out.println("input[type='submit']:hover { background-color: #0056b3; }");
            out.println(".back-link { display: block; text-align: center; margin-top: 20px; color: #007bff; text-decoration: none; }");
            out.println(".back-link:hover { text-decoration: underline; }");
            out.println(".seat-map { display: grid; grid-template-columns: repeat(6, 1fr); gap: 5px; margin: 15px 0; }");
            out.println(".seat { padding: 8px; text-align: center; border: 1px solid #ccc; border-radius: 4px; cursor: pointer; }");
            out.println(".seat.available { background-color: #d4edda; color: #155724; }");
            out.println(".seat.booked { background-color: #f8d7da; color: #721c24; }");
            out.println(".seat.selected { background-color: #b8daff; color: #004085; }");
            out.println("#selectedSeatDisplay { margin-top: 10px; font-weight: bold; color: #007bff; }");
            out.println(".legend { display: flex; justify-content: center; gap: 15px; margin: 10px 0; }");
            out.println(".legend-item { display: flex; align-items: center; }");
            out.println(".legend-color { width: 15px; height: 15px; margin-right: 5px; border: 1px solid #ccc; }");
            out.println("</style>");
            out.println("<script>");
            out.println("function updateSeatOptions() {");
            out.println("    var flightSelect = document.getElementById('flightId');");
            out.println("    var selectedOption = flightSelect.options[flightSelect.selectedIndex];");
            out.println("    var capacity = selectedOption.getAttribute('data-capacity') || 100;");
            out.println("    var selectedSeatDisplay = document.getElementById('selectedSeatDisplay');");
            out.println("    var seatMap = document.getElementById('seatMap');");
            out.println("    ");
            out.println("    // Clear existing display");
            out.println("    selectedSeatDisplay.innerHTML = ''; ");
            out.println("    seatMap.innerHTML = ''; ");
            out.println("    ");
            out.println("    if (selectedOption.value !== '') {");
            out.println("        // Update seat selection dropdown");
            out.println("        var seatSelect = document.getElementById('seatNumber');");
            out.println("        seatSelect.innerHTML = '<option value=\"\">-- Select a Seat (Optional) --</option>'; ");
            out.println("        ");
            out.println("        // Add seat options based on capacity");
            out.println("        for (var i = 1; i <= capacity; i++) {");
            out.println("            var option = document.createElement('option');");
            out.println("            option.value = i;");
            out.println("            option.text = 'Seat ' + i;");
            out.println("            seatSelect.appendChild(option);");
            out.println("        }");
            out.println("        ");
            out.println("        // Make AJAX call to get booked seats for this flight");
            out.println("        fetch('get-booked-seats?flightId=' + selectedOption.value)");
            out.println("        .then(response => {");
            out.println("            if (response.status === 401) {");
            out.println("                // Redirect to login if unauthorized");
            out.println("                window.location.href = 'login';");
            out.println("                return;");
            out.println("            }");
            out.println("            return response.json();");
            out.println("        })");
            out.println("        .then(bookedSeats => {");
            out.println("            if (bookedSeats && bookedSeats.error === 'unauthorized') {");
            out.println("                // Redirect to login if unauthorized");
            out.println("                window.location.href = 'login';");
            out.println("                return;");
            out.println("            }");
            out.println("            // Create seat map");
            out.println("            for (var i = 1; i <= capacity; i++) {");
            out.println("                var seatDiv = document.createElement('div');");
            out.println("                seatDiv.className = 'seat available';");
            out.println("                seatDiv.textContent = i;");
            out.println("                seatDiv.setAttribute('data-seat', i);");
            out.println("                ");
            out.println("                // Check if seat is booked");
            out.println("                if (bookedSeats.includes(i.toString())) {");
            out.println("                    seatDiv.className = 'seat booked';");
            out.println("                    seatDiv.onclick = null; // Disable click");
            out.println("                } else {");
            out.println("                    seatDiv.onclick = function() {");
            out.println("                        selectSeat(this.getAttribute('data-seat'));");
            out.println("                    };");
            out.println("                }");
            out.println("                ");
            out.println("                seatMap.appendChild(seatDiv);");
            out.println("            }");
            out.println("        });");
            out.println("    } else {");
            out.println("        seatMap.innerHTML = '<em>Select a flight to see available seats</em>'; ");
            out.println("    }");
            out.println("}");
            out.println("");
            out.println("function selectSeat(seatNum) {");
            out.println("    // Remove 'selected' class from all seats");
            out.println("    var seats = document.querySelectorAll('.seat');");
            out.println("    seats.forEach(function(seat) {");
            out.println("        seat.classList.remove('selected');");
            out.println("    });");
            out.println("");
            out.println("    // Add 'selected' class to clicked seat");
            out.println("    var clickedSeat = document.querySelector('[data-seat=\"' + seatNum + '\"]');");
            out.println("    if (clickedSeat && !clickedSeat.classList.contains('booked')) {");
            out.println("        clickedSeat.classList.add('selected');");
            out.println("        document.getElementById('seatNumber').value = seatNum;");
            out.println("        document.getElementById('selectedSeatDisplay').innerHTML = 'Selected Seat: ' + seatNum;");
            out.println("    }");
            out.println("}");
            out.println("</script>");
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
            out.println("<select id='flightId' name='flightId' required onchange='updateSeatOptions()'>");
            out.println("<option value=''>-- Select a Flight --</option>");
            
            while (rs.next()) {
                out.println("<option value='" + rs.getInt("id") + "' data-capacity='" + rs.getInt("capacity") + "'>" + 
                    escapeHtml(rs.getString("name")) + " (" + 
                    escapeHtml(rs.getString("fromCity")) + " to " + 
                    escapeHtml(rs.getString("toCity")) + ")</option>");
            }
            
            out.println("</select>");
            out.println("</div>");
            out.println("<div class='form-group'>");
            out.println("<label for='seatNumber'>Select Seat:</label>");
            out.println("<select id='seatNumber' name='seatNumber'>");
            out.println("<option value=''>-- Select a Seat (Optional) --</option>");
            out.println("</select>");
            out.println("<div id='selectedSeatDisplay'></div>");
            out.println("</div>");
            
            // Display seat map for the selected flight
            out.println("<div class='form-group'>");
            out.println("<label>Seat Map:</label>");
            out.println("<div class='legend'>");
            out.println("    <div class='legend-item'><div class='legend-color' style='background-color: #d4edda;'></div> Available</div>");
            out.println("    <div class='legend-item'><div class='legend-color' style='background-color: #f8d7da;'></div> Booked</div>");
            out.println("    <div class='legend-item'><div class='legend-color' style='background-color: #b8daff;'></div> Selected</div>");
            out.println("</div>");
            out.println("<div class='seat-map' id='seatMap'>");
            out.println("    <em>Select a flight to see available seats</em>");
            out.println("</div>");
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
            if (bookedRs != null) {
                try {
                    bookedRs.close();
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