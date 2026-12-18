package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.*;
import model.HibernateUtil;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "DeleteProduct", urlPatterns = {"/DeleteProduct"})
public class DeleteProduct extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("success", false);
        Gson gson = new Gson();

        String productIdParam = request.getParameter("id");

        if (productIdParam == null || productIdParam.isEmpty()) {
            jsonObject.addProperty("error", "Product ID is required");
            send(response, gson, jsonObject);
            return;
        }

        int productId = Integer.parseInt(productIdParam);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Product product = (Product) session.get(Product.class, productId);

            if (product == null) {
                jsonObject.addProperty("error", "Product not found");
                send(response, gson, jsonObject);
                return;
            }

            // ---------------- DELETE CART ----------------
            List<Cart> cartList = session.createCriteria(Cart.class)
                    .add(Restrictions.eq("product", product))
                    .list();
            for (Cart c : cartList) session.delete(c);

            // ---------------- DELETE WATCH ----------------
            List<Watch> watchList = session.createCriteria(Watch.class)
                    .add(Restrictions.eq("product", product))
                    .list();
            for (Watch w : watchList) session.delete(w);

            // ---------------- DELETE NUTRITION ----------------
            List<NutritionalHasProduct> nutritionList = session.createCriteria(NutritionalHasProduct.class)
                    .add(Restrictions.eq("product", product))
                    .list();
            for (NutritionalHasProduct n : nutritionList) session.delete(n);

            // ---------------- DELETE ORDERS ----------------
            List<Order> orderList = session.createCriteria(Order.class)
                    .add(Restrictions.eq("productId", productId))
                    .list();
            for (Order o : orderList) session.delete(o);

            // ---------------- DELETE REVIEWS ----------------
            List<Reviews> reviewList = session.createCriteria(Reviews.class)
                    .add(Restrictions.eq("productId", productId))
                    .list();
            for (Reviews r : reviewList) session.delete(r);

            // ---------------- DELETE PRODUCT ----------------
            session.delete(product);

            tx.commit();

            jsonObject.addProperty("success", true);
            jsonObject.addProperty("message", "Product and all related data deleted successfully");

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