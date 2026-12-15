
package cinebook.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import cinebook.dao.UserDAO;
import cinebook.model.User;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int MAX_ATTEMPTS = 3;

    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession();

        Integer attempts =
            (Integer) session.getAttribute("loginAttempts");

        if (attempts == null) {
            attempts = 0;
        }

        if (attempts >= MAX_ATTEMPTS) {
            showError(response,
                "Account locked after 3 failed attempts.");
            return;
        }

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {

            User user = new UserDAO().login(
                username == null ? "" : username.trim(),
                password == null ? "" : password
            );

            if (user != null) {

                session.setAttribute("username",
                    user.getUsername());

                session.setAttribute("loginAttempts", 0);

                response.sendRedirect(
                    request.getContextPath() +
                    "/WelcomeServlet");

            } else {

                attempts++;

                session.setAttribute(
                    "loginAttempts", attempts);

                showError(response,
                    "Invalid username or password. Attempts: "
                    + attempts + " / " + MAX_ATTEMPTS);
            }

        } catch (SQLException e) {

            log("Login database error", e);

            showError(response,
                "Database error. Check MySQL connection.");
        }
    }

    private void showError(HttpServletResponse response,
            String message) throws IOException {

        PrintWriter out = response.getWriter();

        out.println("<html><head><title>Login Error</title>");
        out.println(Styles.css());
        out.println("</head><body><div class='card'>");

        out.println("<h2>Login</h2>");

        out.println("<p class='error'>" +
            Styles.escape(message) + "</p>");

        out.println("<a class='btn' href='login.html'>Try Login</a>");

        out.println("<p><a href='signup.html'>Create Account</a></p>");

        Styles.footer(out);

        out.println("</div></body></html>");
    }
}
