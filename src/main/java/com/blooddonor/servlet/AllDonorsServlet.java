package com.blooddonor.servlet;

import com.blooddonor.model.Donor;
import com.blooddonor.store.DonorStore;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

/**
 * Servlet that shows donor count dashboard and all donors (GET /allDonors).
 */
@WebServlet("/allDonors")
public class AllDonorsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        List<Donor> donors = DonorStore.getAllDonors();
        Map<String, Integer> counts = DonorStore.getCountByBloodGroup();
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\"><head><meta charset=\"UTF-8\">");
        out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("<title>All Donors - Blood Donor Finder Directory</title>");
        out.println("<link rel=\"stylesheet\" href=\"css/style.css\"></head><body>");
        out.println("<div class=\"layout\"><aside class=\"sidebar\">");
        out.println("<div class=\"logo\"><div class=\"logo-icon\">&#10084;</div><div><h2>Blood Donor Finder Directory</h2><p>Blood Donation Management</p></div></div>");
        out.println("<a class=\"nav-link active\" href=\"allDonors\">&#9638; Dashboard</a>");
        out.println("<a class=\"nav-link\" href=\"index.html\">&#128269; Find Donors</a>");
        out.println("<a class=\"nav-link\" href=\"register.html\">&#128100; Donor Registry</a>");
        out.println("<a class=\"nav-link\" href=\"allDonors\">&#129656; Blood Requests</a></aside>");
        out.println("<div class=\"content-area\">");
        out.println("<header class=\"site-header\"><div class=\"container\">");
        out.println("<h1>Blood Donor Finder Directory</h1><p class=\"subtitle\">Find a donor. Save a life.</p></div></header>");
        out.println("<main class=\"main-content\"><div class=\"card results-card\">");
        out.println("<h2 class=\"card-title\">Donor Dashboard</h2>");
        out.println("<p class=\"search-meta\">Total Donors: <strong>" + donors.size() + "</strong></p>");

        out.println("<div class=\"table-responsive\"><table class=\"donor-table\"><thead><tr>");
        for (String group : counts.keySet()) {
            out.println("<th><span class=\"blood-badge\">" + escapeHtml(group) + "</span></th>");
        }
        out.println("</tr></thead><tbody><tr>");
        for (Integer count : counts.values()) {
            out.println("<td><strong>" + count + "</strong></td>");
        }
        out.println("</tr></tbody></table></div>");

        out.println("<h2 class=\"card-title\">All Donors</h2>");
        if (donors.isEmpty()) {
            out.println("<div class=\"message-box empty-box\"><p>No donors registered yet.</p></div>");
        } else {
            out.println("<div class=\"table-responsive\"><table class=\"donor-table\"><thead><tr>");
            out.println("<th>Name</th><th>Blood Group</th><th>City</th><th>Contact</th><th>Age</th><th>Status</th>");
            out.println("</tr></thead><tbody>");
            for (Donor donor : donors) {
                String statusClass = donor.isAvailable() ? "status-available" : "status-unavailable";
                String statusText = donor.isAvailable() ? "Available" : "Not Available";
                out.println("<tr><td>" + escapeHtml(donor.getName()) + "</td>");
                out.println("<td><span class=\"blood-badge\">" + escapeHtml(donor.getBloodGroup()) + "</span></td>");
                out.println("<td>" + escapeHtml(donor.getCity()) + "</td>");
                out.println("<td>" + escapeHtml(donor.getContact()) + "</td>");
                out.println("<td>" + donor.getAge() + "</td>");
                out.println("<td><span class=\"" + statusClass + "\">" + statusText + "</span></td></tr>");
            }
            out.println("</tbody></table></div>");
        }

        out.println("<div class=\"action-buttons\">");
        out.println("<a href=\"index.html\" class=\"btn btn-primary\">Search Donors</a>");
        out.println("<a href=\"register.html\" class=\"btn btn-secondary\">Register as a Donor</a></div>");
        out.println("</div></main></div></div>");
        out.println("<footer class=\"site-footer\"><p>Blood Donor Finder Directory &bull; Every drop counts.</p></footer>");
        out.println("</body></html>");
    }

    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#x27;");
    }
}
