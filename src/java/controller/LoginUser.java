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
import org.hibernate.Session;

@WebServlet(name = "LoginUser", urlPatterns = {"/LoginUser"})
public class LoginUser extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseJson = new JsonObject();
        responseJson.addProperty("success", false);

        Session session = HibernateUtil.getSessionFactory().openSession();

        try {
            BufferedReader reader = request.getReader();
            JsonObject requestJson = gson.fromJson(reader, JsonObject.class);

            String mail = requestJson.get("mail").getAsString();
            String password = requestJson.get("password").getAsString();

            // ✅ Find user by email
            User user = (User) session.get(User.class, mail);

            if (user != null) {
                if (user.getPassword().equals(password)) {
                    responseJson.addProperty("success", true); // ✅ YES
                } else {
                    responseJson.addProperty("success", false); // ❌ WRONG PASSWORD
                }
            } else {
                responseJson.addProperty("success", false); // ❌ USER NOT FOUND
            }

        } catch (Exception e) {
            e.printStackTrace();
            responseJson.addProperty("error", e.getMessage());
        } finally {
            session.close();
        }

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(gson.toJson(responseJson));
    }
}