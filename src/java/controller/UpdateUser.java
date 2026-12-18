package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.HibernateUtil;
import java.io.BufferedReader;
import java.io.IOException;

@WebServlet(name = "UpdateUser", urlPatterns = {"/UpdateUser"})
public class UpdateUser extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");
        Gson gson = new Gson();
        JsonObject json = new JsonObject();

        try {
            // Read JSON body
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            User updatedUser = gson.fromJson(sb.toString(), User.class);

            // -------------------- Update User --------------------
            Session session = HibernateUtil.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();

            User user = (User) session.get(User.class, updatedUser.getMail()); // email is PK
            if (user != null) {
                // Update only filled fields
                if (updatedUser.getName() != null && !updatedUser.getName().trim().isEmpty()) {
                    user.setName(updatedUser.getName());
                }
                if (updatedUser.getMobile() != null && !updatedUser.getMobile().trim().isEmpty()) {
                    user.setMobile(updatedUser.getMobile());
                }
                if (updatedUser.getPassword() != null && !updatedUser.getPassword().trim().isEmpty()) {
                    user.setPassword(updatedUser.getPassword()); // Update only if password is provided
                }

                session.update(user);
                tx.commit();
                json.addProperty("success", true);
                json.addProperty("message", "User updated successfully!");
            } else {
                json.addProperty("success", false);
                json.addProperty("error", "User not found");
            }

            session.close();

        } catch (Exception e) {
            e.printStackTrace();
            json.addProperty("success", false);
            json.addProperty("error", e.getMessage());
        }

        response.getWriter().write(gson.toJson(json));
    }
}