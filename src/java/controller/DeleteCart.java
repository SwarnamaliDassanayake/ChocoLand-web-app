package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.Cart;
import entity.Product;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

import model.HibernateUtil;

@WebServlet(name = "DeleteCart", urlPatterns = {"/DeleteCart"})
public class DeleteCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("success", false);
        Gson gson = new Gson();

        String cartIdParam = request.getParameter("id");

        if (cartIdParam == null || cartIdParam.isEmpty()) {
            jsonObject.addProperty("error", "Cart ID is required");
            send(response, gson, jsonObject);
            return;
        }

        int cartId = Integer.parseInt(cartIdParam);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Cart cart = (Cart) session.get(Cart.class, cartId);

            if (cart == null) {
                jsonObject.addProperty("error", "Cart item not found");
                send(response, gson, jsonObject);
                return;
            }

            session.delete(cart);

            tx.commit();

            jsonObject.addProperty("success", true);
            jsonObject.addProperty("message", "Cart item deleted successfully");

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