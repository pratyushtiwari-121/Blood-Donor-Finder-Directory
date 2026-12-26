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
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Servlet that searches for blood donors (GET /searchDonor).
 * Searches DonorStore by required blood group and optional city,
 * and generates Screen 3 ("Available Donors").
 */
@WebServlet("/searchDonor")
public class SearchDonorServlet extends HttpServlet {

    private static final Set<String> VALID_BLOOD_GROUPS = new HashSet<>(
            Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    );

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String name = trimOrEmpty(request.getParameter("name"));
        String bloodGroup = trimOrEmpty(request.getParameter("bloodGroup")).toUpperCase();
        String city = trimOrEmpty(request.getParameter("city"));

        PrintWriter out = response.getWriter();

        // Validate: name OR valid blood group is required
        if (name.isEmpty() && (bloodGroup.isEmpty() || !VALID_BLOOD_GROUPS.contains(bloodGroup))) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            renderInvalidSearchPage(out);
            return;
        }

        // Search by name if given, else by blood group + city
        List<Donor> results = name.isEmpty()
                ? DonorStore.searchDonors(bloodGroup, city)
                : DonorStore.searchDonorsByName(name);
        String safeName = escapeHtml(name);
        String safeBloodGroup = escapeHtml(bloodGroup);
        String safeCity = escapeHtml(city);

        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\">");
        out.println("<head>");
        out.println("    <meta charset=\"UTF-8\">");
        out.println("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("    <title>Available Donors - Blood Donor Finder Directory</title>");
        out.println("    <link rel=\"stylesheet\" href=\"css/style.css\">");
        out.println("</head>");
        out.println("<body>");
        out.println("    <header class=\"site-header\">");
        out.println("        <div class=\"container\">");
        out.println("            <h1>Blood Donor Finder Directory</h1>");
        out.println("            <p class=\"subtitle\">Find a donor. Save a life.</p>");
        out.println("        </div>");
        out.println("    </header>");
        out.println("    <main class=\"main-content\">");
        out.println("        <div class=\"card results-card\">");
        out.println("            <h2 class=\"card-title\">Available Donors</h2>");

        // Display current search criteria
        if (!name.isEmpty()) {
            out.println("            <p class=\"search-meta\">Showing results for donor name <strong>" + safeName + "</strong> (" + results.size() + " found)</p>");
        } else if (city.isEmpty()) {
            out.println("            <p class=\"search-meta\">Showing results for blood group <span class=\"blood-badge\">"
                    + safeBloodGroup + "</span> in <strong>All Cities</strong> (" + results.size() + " found)</p>");
        } else {
            out.println("            <p class=\"search-meta\">Showing results for blood group <span class=\"blood-badge\">"
                    + safeBloodGroup + "</span> in <strong>" + safeCity + "</strong> (" + results.size() + " found)</p>");
        }

        if (results.isEmpty()) {
            out.println("            <div class=\"message-box empty-box\">");
            out.println("                <p>No donors found for this search.</p>");
            out.println("            </div>");
        } else {
            out.println("            <div class=\"table-responsive\">");
            out.println("                <table class=\"donor-table\">");
            out.println("                    <thead>");
            out.println("                        <tr>");
            out.println("                            <th>Name</th>");
            out.println("                            <th>Blood Group</th>");
            out.println("                            <th>City</th>");
            out.println("                            <th>Contact</th>");
            out.println("                            <th>Age</th>");
            out.println("                            <th>Status</th>");
            out.println("                        </tr>");
            out.println("                    </thead>");
            out.println("                    <tbody>");

            for (Donor donor : results) {
                String statusClass = donor.isAvailable() ? "status-available" : "status-unavailable";
                String statusText = donor.isAvailable() ? "Available" : "Not Available";

                out.println("                        <tr>");
                out.println("                            <td>" + escapeHtml(donor.getName()) + "</td>");
                out.println("                            <td><span class=\"blood-badge\">" + escapeHtml(donor.getBloodGroup()) + "</span></td>");
                out.println("                            <td>" + escapeHtml(donor.getCity()) + "</td>");
                out.println("                            <td>" + escapeHtml(donor.getContact()) + "</td>");
                out.println("                            <td>" + donor.getAge() + "</td>");
                out.println("                            <td><span class=\"" + statusClass + "\">" + statusText + "</span></td>");
                out.println("                        </tr>");
            }

            out.println("                    </tbody>");
            out.println("                </table>");
            out.println("            </div>");
        }

        out.println("            <div class=\"action-buttons\">");
        out.println("                <a href=\"index.html\" class=\"btn btn-primary\">New Search</a>");
        out.println("                <a href=\"register.html\" class=\"btn btn-secondary\">Register as a Donor</a>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </main>");
        out.println("    <footer class=\"site-footer\">");
        out.println("        <p>Blood Donor Finder Directory &bull; Every drop counts.</p>");
        out.println("    </footer>");
        out.println("</body>");
        out.println("</html>");
    }

    /**
     * Renders an error page when no valid blood group was selected.
     */
    private void renderInvalidSearchPage(PrintWriter out) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\">");
        out.println("<head>");
        out.println("    <meta charset=\"UTF-8\">");
        out.println("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("    <title>Invalid Search - Blood Donor Finder Directory</title>");
        out.println("    <link rel=\"stylesheet\" href=\"css/style.css\">");
        out.println("</head>");
        out.println("<body>");
        out.println("    <header class=\"site-header\">");
        out.println("        <div class=\"container\">");
        out.println("            <h1>Blood Donor Finder Directory</h1>");
        out.println("            <p class=\"subtitle\">Find a donor. Save a life.</p>");
        out.println("        </div>");
        out.println("    </header>");
        out.println("    <main class=\"main-content\">");
        out.println("        <div class=\"card center-card\">");
        out.println("            <div class=\"message-box error-box\">");
        out.println("                <h2>Invalid Search Request</h2>");
        out.println("                <p>Please select a valid blood group to search for donors.</p>");
        out.println("            </div>");
        out.println("            <div class=\"action-buttons\">");
        out.println("                <a href=\"index.html\" class=\"btn btn-primary\">Back to Search</a>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </main>");
        out.println("    <footer class=\"site-footer\">");
        out.println("        <p>Blood Donor Finder Directory &bull; Every drop counts.</p>");
        out.println("    </footer>");
        out.println("</body>");
        out.println("</html>");
    }

    /**
     * Safely trims a nullable request parameter.
     */
    private String trimOrEmpty(String value) {
        return (value == null) ? "" : value.trim();
    }

    /**
     * Escapes special HTML characters to prevent XSS attacks.
     */
    private String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
}
