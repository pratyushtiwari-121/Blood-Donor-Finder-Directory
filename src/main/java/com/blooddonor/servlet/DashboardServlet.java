package com.blooddonor.servlet;

import com.blooddonor.store.DonorStore;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/**
 * Servlet that shows donor count dashboard (GET /dashboard).
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        int total = DonorStore.getTotalDonors();
        Map<String, Integer> counts = DonorStore.getCountByBloodGroup();
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\"><head><meta charset=\"UTF-8\">");
        out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("<title>Dashboard - Blood Donor Finder Directory</title>");
        out.println("<link rel=\"stylesheet\" href=\"css/style.css\"></head><body>");
        out.println("<div class=\"layout\"><aside class=\"sidebar\">");
        out.println("<div class=\"logo\"><div class=\"logo-icon\">&#10084;</div><div><h2>Blood Donor Finder Directory</h2><p>Blood Donation Management</p></div></div>");
        out.println("<a class=\"nav-link active\" href=\"dashboard\">&#9638; Dashboard</a>");
        out.println("<a class=\"nav-link\" href=\"index.html\">&#128269; Find Donors</a>");
        out.println("<a class=\"nav-link\" href=\"register.html\">&#128100; Donor Registry</a>");
        out.println("<a class=\"nav-link\" href=\"allDonors\">&#129656; Blood Requests</a></aside>");
        out.println("<div class=\"content-area\">");
        out.println("<header class=\"site-header\"><div class=\"container\">");
        out.println("<h1>Blood Donor Finder Directory</h1><p class=\"subtitle\">Find a donor. Save a life.</p></div></header>");
        out.println("<main class=\"main-content\"><div class=\"card results-card\">");
        out.println("<h2 class=\"card-title\">Donor Dashboard</h2>");
        out.println("<p class=\"search-meta\">Total Donors: <strong>" + total + "</strong></p>");
        out.println("<div class=\"table-responsive\"><table class=\"donor-table\"><thead><tr>");
        for (String group : counts.keySet()) {
            out.println("<th><span class=\"blood-badge\">" + group + "</span></th>");
        }
        out.println("</tr></thead><tbody><tr>");
        for (Integer count : counts.values()) {
            out.println("<td><strong>" + count + "</strong></td>");
        }
        out.println("</tr></tbody></table></div>");
        out.println("<div class=\"action-buttons\">");
        out.println("<a href=\"allDonors\" class=\"btn btn-primary\">View All Donors</a>");
        out.println("<a href=\"index.html\" class=\"btn btn-secondary\">Search Donors</a></div>");
        out.println("</div></main></div></div>");
        out.println("<footer class=\"site-footer\"><p>Blood Donor Finder Directory &bull; Every drop counts.</p></footer>");
        out.println("</body></html>");
    }
}
