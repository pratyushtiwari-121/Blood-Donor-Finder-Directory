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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Servlet that handles blood donor registration (POST /registerDonor).
 * Validates all user inputs, prevents duplicate contact numbers,
 * stores the donor in DonorStore's ArrayList, and displays a result page.
 */
@WebServlet("/registerDonor")
public class RegisterDonorServlet extends HttpServlet {

    private static final Set<String> VALID_BLOOD_GROUPS = new HashSet<>(
            Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    );

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Read form parameters with UTF-8 encoding
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String name = trimOrEmpty(request.getParameter("name"));
        String bloodGroup = trimOrEmpty(request.getParameter("bloodGroup")).toUpperCase();
        String city = trimOrEmpty(request.getParameter("city"));
        String contact = trimOrEmpty(request.getParameter("contact"));
        String ageStr = trimOrEmpty(request.getParameter("age"));
        String availableStr = trimOrEmpty(request.getParameter("available"));

        // Collect validation errors
        List<String> errors = new ArrayList<>();

        if (name.isEmpty()) {
            errors.add("Full Name is required.");
        }

        if (bloodGroup.isEmpty() || !VALID_BLOOD_GROUPS.contains(bloodGroup)) {
            errors.add("Please select a valid Blood Group (A+, A-, B+, B-, AB+, AB-, O+, O-).");
        }

        if (city.isEmpty()) {
            errors.add("City is required.");
        }

        if (contact.isEmpty() || !contact.matches("\\d{10}")) {
            errors.add("Contact Number must be exactly 10 digits.");
        } else if (DonorStore.contactExists(contact)) {
            errors.add("A donor with this contact number is already registered.");
        }

        int age = 0;
        if (ageStr.isEmpty()) {
            errors.add("Age is required.");
        } else {
            try {
                age = Integer.parseInt(ageStr);
                if (age < 18 || age > 65) {
                    errors.add("Age must be between 18 and 65.");
                }
            } catch (NumberFormatException e) {
                errors.add("Age must be a valid number.");
            }
        }

        boolean available = false;
        if (!availableStr.equalsIgnoreCase("Yes") && !availableStr.equalsIgnoreCase("No")) {
            errors.add("Please select whether you are available (Yes or No).");
        } else {
            available = availableStr.equalsIgnoreCase("Yes");
        }

        PrintWriter out = response.getWriter();

        if (!errors.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            renderErrorPage(out, errors);
            return;
        }

        // Create and save the new donor in memory
        Donor newDonor = new Donor(name, bloodGroup, city, contact, age, available);
        boolean added = DonorStore.addDonor(newDonor);

        if (!added) {
            errors.add("A donor with this contact number is already registered.");
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            renderErrorPage(out, errors);
            return;
        }

        renderSuccessPage(out, newDonor);
    }

    /**
     * Renders the registration success page.
     */
    private void renderSuccessPage(PrintWriter out, Donor donor) {
        String safeName = escapeHtml(donor.getName());
        String safeGroup = escapeHtml(donor.getBloodGroup());
        String safeCity = escapeHtml(donor.getCity());
        String safeContact = escapeHtml(donor.getContact());
        String statusClass = donor.isAvailable() ? "status-available" : "status-unavailable";
        String statusText = donor.isAvailable() ? "Available" : "Not Available";

        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\">");
        out.println("<head>");
        out.println("    <meta charset=\"UTF-8\">");
        out.println("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("    <title>Registration Successful - Blood Donor Finder Directory</title>");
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
        out.println("            <div class=\"message-box success-box\">");
        out.println("                <h2>Thank you! You have been registered as a blood donor.</h2>");
        out.println("                <p>Your details are now live in the directory and can be found immediately during emergencies.</p>");
        out.println("            </div>");
        out.println("            <div class=\"donor-summary\">");
        out.println("                <p><strong>Name:</strong> " + safeName + "</p>");
        out.println("                <p><strong>Blood Group:</strong> <span class=\"blood-badge\">" + safeGroup + "</span></p>");
        out.println("                <p><strong>City:</strong> " + safeCity + "</p>");
        out.println("                <p><strong>Contact:</strong> " + safeContact + "</p>");
        out.println("                <p><strong>Age:</strong> " + donor.getAge() + "</p>");
        out.println("                <p><strong>Status:</strong> <span class=\"" + statusClass + "\">" + statusText + "</span></p>");
        out.println("            </div>");
        out.println("            <div class=\"action-buttons\">");
        out.println("                <a href=\"index.html\" class=\"btn btn-primary\">Search Donors</a>");
        out.println("                <a href=\"register.html\" class=\"btn btn-secondary\">Register Another Donor</a>");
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
     * Renders the validation error page.
     */
    private void renderErrorPage(PrintWriter out, List<String> errors) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\">");
        out.println("<head>");
        out.println("    <meta charset=\"UTF-8\">");
        out.println("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("    <title>Registration Error - Blood Donor Finder Directory</title>");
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
        out.println("                <h2>Registration Failed</h2>");
        out.println("                <p>Please fix the following issues and try again:</p>");
        out.println("                <ul class=\"error-list\">");
        for (String error : errors) {
            out.println("                    <li>" + escapeHtml(error) + "</li>");
        }
        out.println("                </ul>");
        out.println("            </div>");
        out.println("            <div class=\"action-buttons\">");
        out.println("                <a href=\"register.html\" class=\"btn btn-primary\">Back to Registration</a>");
        out.println("                <a href=\"index.html\" class=\"btn btn-secondary\">Back to Home</a>");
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
