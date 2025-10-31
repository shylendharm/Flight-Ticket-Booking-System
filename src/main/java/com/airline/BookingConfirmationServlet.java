package com.airline;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class BookingConfirmationServlet extends HttpServlet {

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
        
        // Check if user is logged in to show appropriate links
        HttpSession session = request.getSession(false);
        boolean isLoggedIn = (session != null && session.getAttribute("user") != null);

        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Booking Confirmation</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 20px; background-color: #f5f5f5; }");
        out.println(".container { max-width: 500px; margin: 0 auto; background-color: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); text-align: center; }");
        out.println("h1 { color: #28a745; }");
        out.println(".success-message { color: #28a745; font-size: 18px; margin: 20px 0; }");
        out.println(".back-link { display: inline-block; margin-top: 20px; color: #007bff; text-decoration: none; padding: 10px 15px; border: 1px solid #007bff; border-radius: 4px; }");
        out.println(".back-link:hover { background-color: #007bff; color: white; }");
        out.println(".welcome-bar { text-align: right; margin-bottom: 20px; font-style: italic; color: #6c757d; }");
        out.println("</style>");
        out.println("</head><body>");
        out.println("<div class='container'>");
        
        if (isLoggedIn) {
            out.println("<div class='welcome-bar'>Welcome, " + session.getAttribute("user") + " | <a href='logout' style='color: #6c757d; text-decoration: none;'>Logout</a></div>");
        } else {
            out.println("<div class='welcome-bar'><a href='login' style='color: #6c757d; text-decoration: none;'>Login</a></div>");
        }
        
        out.println("<h1>Booking Successful!</h1>");
        out.println("<p class='success-message'>Your flight has been booked successfully.</p>");
        out.println("<a href='index.html' class='back-link'>Book Another Flight</a>");
        out.println("<a href='view-bookings' class='back-link'>View All Bookings</a>");
        out.println("</div>");
        out.println("</body></html>");
    }
}