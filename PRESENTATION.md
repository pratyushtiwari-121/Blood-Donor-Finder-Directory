
# Presentation Guide: Blood Donor Finder Directory

## 1. One-Minute Introduction Script

> "Good morning/afternoon everyone. Today we are presenting our Advanced Java project, **Blood Donor Finder Directory**.
>
> During medical emergencies, finding a matching blood donor quickly in the same city can save a life. Our web application solves this with a simple, fast, and mobile-friendly 3-screen interface built using **HTML, CSS, Java Servlets (`javax.servlet`), Apache Tomcat 9, and Maven**.
>
> Users can search for donors by selecting a required blood group and an optional city. Anyone aged 18 to 65 can also register as a donor in seconds. All donor records are stored in memory using a Java `ArrayList<Donor>` inside our `DonorStore` class, pre-loaded with 15 sample donors—so there is no external database setup required for this demo. Every form submission is validated on the server side, duplicate contact numbers are prevented, and user inputs are HTML-escaped for security.
>
> Let's now walk through a live demo."

---

## 2. Live Demo Flow (2–3 Minutes)

1. **Open the Home / Search Page**
   - Navigate to `http://localhost:8080/blood-donor-finder/`
   - Point out the clean deep-red theme, required **Blood Group** dropdown, optional **City** input, and the **"Register as a Donor"** link below the card.

2. **Search for `O+` Donors in `Delhi`**
   - Select **`O+`** in the Blood Group dropdown.
   - Type **`Delhi`** in the City field.
   - Click **"Search Donors"**.
   - Show the **"Available Donors"** results table (`Name | Blood Group | City | Contact | Age | Status`) with the red pill badge (`O+`) and green `"Available"` / grey `"Not Available"` badges.

3. **Register a New Donor Live**
   - Click **"Register as a Donor"**.
   - Enter a new donor matching the same search (for example: Name = `Karan Malhotra`, Blood Group = `O+`, City = `Delhi`, Contact = `9876543210`, Age = `27`, Available = `Yes`).
   - Click **"Register as Donor"**.
   - Highlight the success message: `"Thank you! You have been registered as a blood donor."` and the summary card.

4. **Search Again and Show the New Donor**
   - Click **"Search Donors"**.
   - Search for **`O+`** in **`Delhi`** again.
   - Point out that `Karan Malhotra` now appears immediately in the table, proving the servlet added the donor to the shared in-memory `ArrayList<Donor>`.

5. *(Optional)* **Show Validation**
   - Try registering again with the same phone number (`9876543210`) to show duplicate contact rejection.
   - Search for a city with no match (e.g., `AB-` in `Jaipur`) to show `"No donors found for this search."`.

---

## 3. Work Division for 3 Group Members

| Member | Responsibilities | Files Owned |
| --- | --- | --- |
| **Member 1 – UI & Frontend** | Designed the 3-screen deep-red responsive layout, forms, badges, table styles, and mobile responsiveness. | `index.html`, `register.html`, `css/style.css` |
| **Member 2 – Servlets & Validation** | Implemented `doGet()` and `doPost()` servlets, server-side input validation, duplicate contact check, HTML escaping, and dynamic results table rendering. | `SearchDonorServlet.java`, `RegisterDonorServlet.java`, `web.xml` |
| **Member 3 – Data Store, Build & GitHub** | Built the `Donor` model class, in-memory `DonorStore` with pre-loaded donors and search logic, Maven configuration, sample CSV dataset, and GitHub documentation. | `Donor.java`, `DonorStore.java`, `pom.xml`, `sample_donors_dataset.csv`, `README.md`, `PRESENTATION.md` |

---

## 4. Viva Questions & Answers

### Q1. Why did you use Servlet instead of plain HTML or JSP?
**Answer:** Plain HTML is static and cannot process form data, run validation logic, or dynamically generate search results. Java Servlets run on the server (Apache Tomcat 9), handle HTTP `GET` and `POST` requests directly using `doGet()` and `doPost()`, validate input securely on the server side, and interact with Java classes like `DonorStore`. We avoided JSP to keep the project pure Servlet-based and easy to trace.

### Q2. Where is donor data stored?
**Answer:** Donor data is stored **in memory** inside a `static ArrayList<Donor>` named `donors` in the `DonorStore` class (`com.blooddonor.store.DonorStore`). When the class loads, a `static` block pre-loads 15 sample donors. Any newly registered donor is added to this same `ArrayList`, so it appears immediately in search results while Tomcat is running.

### Q3. What happens to newly registered donors when Tomcat restarts?
**Answer:** Because the `ArrayList` lives in JVM memory (no database is used), restarting Tomcat clears the JVM memory and resets the list back to the 15 pre-loaded sample donors. Persistent storage using MySQL is planned as future scope.

### Q4. What is the difference between `doGet()` and `doPost()` in your project?
**Answer:**
- `SearchDonorServlet` uses `doGet()` because searching is a read-only operation. The blood group and city appear in the URL query string, making searches bookmarkable and easy to repeat.
- `RegisterDonorServlet` uses `doPost()` because registration submits new donor data to modify server state. `POST` sends the form data in the HTTP request body rather than exposing personal contact details in the URL.

### Q5. How do you validate donor registration and prevent duplicate entries?
**Answer:** Validation happens on both client side (HTML5 `required`, `pattern`, `min`/`max`) and server side in `RegisterDonorServlet`:
- All fields must be non-empty.
- Age must be a valid integer between `18` and `65`.
- Contact number must match exactly `10` digits (`\\d{10}`).
- Before adding a donor, `DonorStore.contactExists(contact)` loops through the `ArrayList` to reject duplicate contact numbers.

### Q6. Why do you escape user input before displaying it in HTML?
**Answer:** Escaping special characters (`&`, `<`, `>`, `"`, `'`) prevents Cross-Site Scripting (XSS) attacks. If a user entered a `<script>` tag as their name or city, escaping ensures the browser displays it as plain text instead of executing it as code.

### Q7. Why are `DonorStore` methods marked `synchronized`?
**Answer:** Apache Tomcat handles multiple user requests simultaneously using multiple threads. Marking `addDonor()`, `contactExists()`, and `searchDonors()` as `synchronized` makes access to the shared `ArrayList` thread-safe and avoids race conditions or `ConcurrentModificationException` when two users register and search at the same time.

### Q8. What is the role of Maven and `pom.xml` in this project?
**Answer:** Maven manages the project structure, dependencies, and build lifecycle. In `pom.xml`, we configured `war` packaging, Java `1.8` source/target compatibility, and `javax.servlet-api` `4.0.1` in `provided` scope (since Tomcat 9 already supplies the Servlet API at runtime). Running `mvn clean package` compiles the code and builds `target/blood-donor-finder.war`.

### Q9. What is the future scope of this project?
**Answer:**
1. Connecting the application to a **MySQL database** using **JDBC** so donor records persist across server restarts.
2. Adding donor authentication so donors can log in and toggle their availability status.
3. Adding email/SMS emergency notifications to alert matching available donors.
4. Adding admin verification and blood bank inventory integration.
