
package cinebook.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import cinebook.dao.UserDAO;
import cinebook.model.User;

@WebServlet("/WelcomeServlet")
public class WelcomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("username") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login.html");
            return;
        }

        String username =
            (String) session.getAttribute("username");

        String domain = request.getParameter("domain");

        UserDAO dao = new UserDAO();

        try {

            User loggedInUser =
                dao.findByUsername(username);

            List<User> users;

            if (domain == null || domain.trim().isEmpty()) {
                users = dao.getAllUsers();
            } else {
                users = dao.findByEmailDomain(domain.trim());
            }

            PrintWriter out = response.getWriter();

            out.println("<!DOCTYPE html>");
            out.println("<html><head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>CineBook Dashboard</title>");

            out.println(Styles.css());

            out.println("</head><body>");
            out.println("<div class='card wide'>");

            out.println("<h2>Welcome, " +
                Styles.escape(username) + "!</h2>");

            out.println("<p class='success'>Login successful.</p>");

            if (loggedInUser != null) {

                out.println("<p><b>Your registered email:</b> " +
                    Styles.escape(loggedInUser.getEmail()) +
                    "</p>");
            }

            out.println("<h3>Registered Users</h3>");

            // Search by email domain
            out.println("<form method='get' action='WelcomeServlet' class='search'>");

            out.println("<label>Search by Email Domain</label>");

            out.println("<input type='text' name='domain' " +
                "placeholder='gmail.com' value='" +
                Styles.escape(domain == null ? "" : domain) +
                "'>");

            out.println("<button type='submit'>Search</button>");

            out.println("<a href='WelcomeServlet'> Show All </a>");

            out.println("</form>");

            // User table
            out.println("<table>");

            out.println("<tr>");
            out.println("<th>ID</th>");
            out.println("<th>Username</th>");
            out.println("<th>Email</th>");
            out.println("<th>Created</th>");
            out.println("<th>Action</th>");
            out.println("</tr>");

            for (User user : users) {

                out.println("<tr>");

                out.println("<td>" + user.getId() + "</td>");

                out.println("<td>" +
                    Styles.escape(user.getUsername()) +
                    "</td>");

                out.println("<td>" +
                    Styles.escape(user.getEmail()) +
                    "</td>");

                out.println("<td>" +
                    Styles.escape(user.getCreatedAt()) +
                    "</td>");

                out.println("<td><a class='delete' href='DeleteUserServlet?id=" +
                    user.getId() +
                    "' onclick=\"return confirm('Delete this user?')\">Delete</a></td>");

                out.println("</tr>");
            }

            out.println("</table>");

            out.println("<a href='" + request.getContextPath()
            + "/LogoutServlet'>Logout</a>");

            Styles.footer(out);

            out.println("</div></body></html>");

        } catch (SQLException e) {

            log("Welcome page database error", e);

            response.getWriter().println(
                "Database error. Check MySQL connection.");
        }
    }
}
