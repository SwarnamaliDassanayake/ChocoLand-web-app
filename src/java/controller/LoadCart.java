package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import entity.Cart;
import entity.User;
import entity.Product;
import entity.Category;
import model.HibernateUtil;
import org.hibernate.Criteria;
import org.hibernate.Session;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "LoadCart", urlPatterns = {"/LoadCart"})
public class LoadCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject json = new JsonObject();
        json.addProperty("success", false);

        Session session = HibernateUtil.getSessionFactory().openSession();

        try {
            // =================== LOAD CART ===================
            Criteria cartCriteria = session.createCriteria(Cart.class);
            List<Cart> cartList = cartCriteria.list();

            JsonArray cartArray = new JsonArray();

            for (Cart cart : cartList) {
                JsonObject cJson = new JsonObject();

                User user = cart.getUser();
                Product product = cart.getProduct();

                if (user != null && product != null) {

                    // ================= USER =================
                    cJson.addProperty("id", cart.getId());
                    cJson.addProperty("user_mail", user.getMail());
                    cJson.addProperty("user_name", user.getName());

                    // ================= PRODUCT =================
                    cJson.addProperty("product_id", product.getId());
                    cJson.addProperty("product_name", product.getName());
                    cJson.addProperty("product_image", product.getImage());
                    cJson.addProperty("product_price", product.getPrice());
                    cJson.addProperty("product_description", product.getDescription());

                    // ================= CATEGORY =================
                    Category category = product.getCategory();
                    if (category != null) {
                        cJson.addProperty("category_name", category.getCategory());
                    } else {
                        cJson.addProperty("category_name", "Uncategorized");
                    }

                    // ✅ IMPORTANT: QUANTITY
                    cJson.addProperty("quantity", cart.getQuantity());

                    cartArray.add(cJson);
                }
            }

            json.add("cart", cartArray); // ✅ IMPORTANT (not watch)
            json.addProperty("success", true);

        } catch (Exception e) {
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