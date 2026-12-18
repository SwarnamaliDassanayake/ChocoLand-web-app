package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import entity.Product;
import entity.Watch;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

import model.HibernateUtil;

@WebServlet(name = "DeleteWatch", urlPatterns = {"/DeleteWatch"})
public class DeleteWatch extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("success", false);
        Gson gson = new Gson();

        // ✅ Get WATCH ID (not product ID)
        String watchIdParam = request.getParameter("id");

        if (watchIdParam == null || watchIdParam.isEmpty()) {
            jsonObject.addProperty("error", "Watch ID is required");
            send(response, gson, jsonObject);
            return;
        }

        int watchId = Integer.parseInt(watchIdParam);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            // ✅ Direct fetch by primary key
            Watch watch = (Watch) session.get(Watch.class, watchId);

            if (watch == null) {
                jsonObject.addProperty("error", "Watch not found");
                send(response, gson, jsonObject);
                return;
            }

            session.delete(watch);

            tx.commit();

            jsonObject.addProperty("success", true);
            jsonObject.addProperty("message", "Watch item removed successfully");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            jsonObject.addProperty("error", e.getMessage());
        } finally {
            session.close();
        }

        send(response, gson, jsonObject);
    }

    private void send(HttpServletResponse response, Gson gson, JsonObject json) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(gson.toJson(json));
    }
}