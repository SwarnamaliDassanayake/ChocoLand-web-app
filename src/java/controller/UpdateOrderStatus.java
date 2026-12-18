package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dto.OrderDTO;
import entity.Order;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import model.HibernateUtil;

@WebServlet(name = "UpdateOrderStatus", urlPatterns = {"/UpdateOrderStatus"})
public class UpdateOrderStatus extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject json = new JsonObject();
        json.addProperty("success", false);

        String orderId = request.getParameter("id");
        String statusParam = request.getParameter("status");

        if (orderId == null || statusParam == null) {
            json.addProperty("error", "Missing parameters");
            send(response, gson, json);
            return;
        }

        int statusId;
        try {
            statusId = Integer.parseInt(statusParam);
        } catch (NumberFormatException e) {
            json.addProperty("error", "Invalid status ID");
            send(response, gson, json);
            return;
        }

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            // Load order by ID
            Order order = (Order) session.get(Order.class, orderId);

            if (order == null) {
                json.addProperty("error", "Order not found for ID: " + orderId);
                send(response, gson, json);
                return;
            }

            // Update status_id
            order.setStatusId(statusId);
            session.update(order);

            tx.commit();

            json.addProperty("success", true);
            json.addProperty("message", "Order status updated successfully");
            json.addProperty("orderId", order.getId());
            json.addProperty("statusId", order.getStatusId());

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            json.addProperty("error", e.getMessage());
        } finally {
            session.close();
        }

        send(response, gson, json);
    }

    private void send(HttpServletResponse response, Gson gson, JsonObject json) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(gson.toJson(json));
    }
}