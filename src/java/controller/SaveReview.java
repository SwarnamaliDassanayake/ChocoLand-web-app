package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.Reviews;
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

@WebServlet(name = "SaveReview", urlPatterns = {"/SaveReview"})
public class SaveReview extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseJson = new JsonObject();
        responseJson.addProperty("success", false);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            BufferedReader reader = request.getReader();
            JsonObject requestJson = gson.fromJson(reader, JsonObject.class);

            int productId = requestJson.get("productId").getAsInt();
            int status = requestJson.get("status").getAsInt();
            String note = requestJson.get("note").getAsString();
            String customer = requestJson.get("customer").getAsString();

            tx = session.beginTransaction();

            Reviews review = new Reviews();
            review.setProductId(productId);
            review.setStatus(status);
            review.setNote(note);
            review.setCustomer(customer);

            session.save(review);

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