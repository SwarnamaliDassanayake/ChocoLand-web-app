package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.Product;
import entity.User;
import entity.Watch;
import java.io.BufferedReader;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

@WebServlet(name = "AddWatch", urlPatterns = {"/AddWatch"})
public class AddWatch extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseJson = new JsonObject();
        responseJson.addProperty("success", false);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            // -------------------- READ JSON --------------------
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }

            JsonObject requestJson = gson.fromJson(sb.toString(), JsonObject.class);

            String userEmail = requestJson.get("userEmail").getAsString();
            int productId = requestJson.get("productId").getAsInt();

            // -------------------- LOAD ENTITIES --------------------
            User user = (User) session.get(User.class, userEmail);
            if (user == null) {
                throw new Exception("User not found: " + userEmail);
            }

            Product product = (Product) session.get(Product.class, productId);
            if (product == null) {
                throw new Exception("Product not found: " + productId);
            }

            // -------------------- SAVE WATCH --------------------
            tx = session.beginTransaction();

            Watch watch = new Watch();
            watch.setUser(user);
            watch.setProduct(product);

            session.save(watch);

            tx.commit();
            responseJson.addProperty("success", true);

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