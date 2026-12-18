package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.Order;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

import model.HibernateUtil;

@WebServlet(name = "DeleteOrder", urlPatterns = {"/DeleteOrder"})
public class DeleteOrder extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ----------- JSON Setup ----------- //
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("success", false);
        Gson gson = new Gson();

        // ----------- Get Order ID ----------- //
        String orderId = request.getParameter("id");
        if (orderId == null || orderId.trim().isEmpty()) {
            jsonObject.addProperty("error", "Order ID is required");
            send(response, gson, jsonObject);
            return;
        }
        orderId = orderId.trim(); // remove spaces

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            // ----------- Criteria API for String ID ----------- //
            Criteria criteria = session.createCriteria(Order.class);
            criteria.add(Restrictions.eq("id", orderId));
            Order order = (Order) criteria.uniqueResult();

            if (order == null) {
                jsonObject.addProperty("error", "Order not found. Check ID!");
                send(response, gson, jsonObject);
                return;
            }

            // ----------- Delete Order ----------- //
            session.delete(order);
            tx.commit();

            jsonObject.addProperty("success", true);
            jsonObject.addProperty("message", "Order ID " + orderId + " deleted successfully");

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
            jsonObject.addProperty("error", "Server error: " + e.getMessage());
        } finally {
            session.close();
        }

        send(response, gson, jsonObject);
    }

    // ----------- Send JSON Response ----------- //
    private void send(HttpServletResponse response, Gson gson, JsonObject json) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(gson.toJson(json));
    }
}
