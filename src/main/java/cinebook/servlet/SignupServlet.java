
package cinebook.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import cinebook.dao.UserDAO;
import cinebook.model.User;

@WebServlet("/SignupServlet")
public class SignupServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        username = username == null ? "" : username.trim();
        email = email == null ? "" : email.trim();

        if (username.isEmpty() ||
            email.isEmpty() ||
            password == null ||
            password.isEmpty()) {

            showMessage(response,
                "Please fill in all fields.", false);
            return;
        }

        if (!username.matches("[A-Za-z0-9]+")) {
            showMessage(response,
                "Username must contain only letters and digits.", false);
            return;
        }

        User user = new User();

        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);

        try {

            boolean result = new UserDAO().register(user);

            if (result) {
                showMessage(response,
                    "CineBook account created successfully!", true);
            } else {
                showMessage(response,
                    "Signup failed. Try again.", false);
            }

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                showMessage(response,
                    "Username already exists. Choose another.", false);
            } else {
                log("Signup database error", e);
                showMessage(response,
                    "Database connection error.", false);
            }
        }
    }

    private void showMessage(HttpServletResponse response,
            String message, boolean success)
            throws IOException {

        PrintWriter out = response.getWriter();

        out.println("<html><head><title>CineBook Signup</title>");
        out.println(Styles.css());
        out.println("</head><body><div class='card'>");

        out.println("<h2>" +
            (success ? "Signup Successful" : "Signup Error") +
            "</h2>");

        out.println("<p class='" +
            (success ? "success" : "error") +
            "'>" + Styles.escape(message) + "</p>");

        out.println("<a class='btn' href='login.html'>Go to Login</a>");
        out.println("<a href='signup.html'>Back to Signup</a>");

        Styles.footer(out);

        out.println("</div></body></html>");
    }
}
