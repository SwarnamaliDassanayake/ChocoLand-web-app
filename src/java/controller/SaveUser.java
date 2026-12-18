package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.User;
import java.io.BufferedReader;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.HibernateUtil;
import model.Mail; // <- import your Mail class
import org.hibernate.Session;
import org.hibernate.Transaction;

@WebServlet(name = "SaveUser", urlPatterns = {"/SaveUser"})
public class SaveUser extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseJson = new JsonObject();
        responseJson.addProperty("success", false);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            // Read JSON from request
            BufferedReader reader = request.getReader();
            JsonObject requestJson = gson.fromJson(reader, JsonObject.class);

            // Extract user data
            String name = requestJson.get("name").getAsString();
            String mail = requestJson.get("mail").getAsString();
            String mobile = requestJson.get("mobile").getAsString();
            String password = requestJson.get("password").getAsString();

            // --- Check if user already exists ---
            User existingUser = (User) session.get(User.class, mail);
            if (existingUser != null) {
                responseJson.addProperty("success", false);
                responseJson.addProperty("message", "User already registered.");
            } else {
                // Begin transaction
                tx = session.beginTransaction();

                // Create User entity
                User user = new User(mail, name, mobile, password);

                // Save to database
                session.save(user);
                tx.commit();

                // --- Send password email ---
                String subject = "Welcome to Chocoland!";
                String htmlContent = "<h3>Hello " + name + ",</h3>"
                        + "<p>Your account has been created successfully.</p>"
                        + "<p><b>Email:</b> " + mail + "</p>"
                        + "<p><b>Password:</b> " + password + "</p>"
                        + "<p>Please login and change your password immediately.</p>";

                try {
                    Mail.sendMail(mail, subject, htmlContent);
                } catch (Exception emailEx) {
                    System.err.println("❌ Failed to send email: " + emailEx.getMessage());
                    responseJson.addProperty("warning", "User saved but email failed to send.");
                }

                responseJson.addProperty("success", true);
                responseJson.addProperty("message", "User saved and email sent successfully.");
            }

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            responseJson.addProperty("error", e.getMessage());
        } finally {
            session.close();
        }

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(gson.toJson(responseJson));
    }
}