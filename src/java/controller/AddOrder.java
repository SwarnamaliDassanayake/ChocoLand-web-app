package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.City;
import entity.Order;
import entity.Product;
import entity.Status;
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

@WebServlet(name = "AddOrder", urlPatterns = {"/AddOrder"})
public class AddOrder extends HttpServlet {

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
            BufferedReader reader = request.getReader();
            JsonObject requestJson = gson.fromJson(reader, JsonObject.class);

            // Only extract orderId
            String orderId = requestJson.get("orderId").getAsString();
            // Optional fields
            Integer productId = requestJson.has("productId") ? requestJson.get("productId").getAsInt() : null;
            String quantity = requestJson.has("quantity") ? requestJson.get("quantity").getAsString() : null;
            String totalPrice = requestJson.has("totalPrice") ? requestJson.get("totalPrice").getAsString() : null;
            String name = requestJson.has("name") ? requestJson.get("name").getAsString() : null;
            String email = requestJson.has("email") ? requestJson.get("email").getAsString() : null;
            String mobile = requestJson.has("mobile") ? requestJson.get("mobile").getAsString() : null;
            String address = requestJson.has("address") ? requestJson.get("address").getAsString() : null;
            Integer cityId = requestJson.has("cityId") ? requestJson.get("cityId").getAsInt() : null;
            Integer statusId = requestJson.has("statusId") ? requestJson.get("statusId").getAsInt() : null;
            String orderDateStr = requestJson.has("orderDate") ? requestJson.get("orderDate").getAsString() : null;

            // -------------------- SAVE ORDER --------------------
            tx = session.beginTransaction();

            Order order = new Order();
            order.setId(orderId);                            // mandatory
            order.setProductId(productId != null ? productId : 0); // default 0 if null
            order.setQuantity(quantity);                     // nullable
            order.setPrice(totalPrice);                      // nullable
            order.setName(name);                              // nullable
            order.setUserMail(email);                        // nullable
            order.setMobile(mobile);                         // nullable
            order.setAddress(address);
            if (cityId != null) {
                City city = (City) session.get(City.class, cityId);
                if (city != null) {
                    order.setCity(city);
                }
            }

            if (statusId != null) {
                Status status = (Status) session.get(Status.class, statusId);
                if (status != null) {
                    order.setStatus(status);
                }
            }
// Set order date if provided
            if (orderDateStr != null) {
                try {
                    java.sql.Date sqlDate = java.sql.Date.valueOf(orderDateStr);
                    order.setDate(sqlDate);
                } catch (Exception e) {
                    System.out.println("Invalid order date format: " + orderDateStr);
                }
            }

            session.save(order);

         // -------------------- UPDATE PRODUCT SOLD & STOCK --------------------
if (productId != null && quantity != null) {

    Product product = (Product) session.get(Product.class, productId);

    if (product != null) {

        int qty = Integer.parseInt(quantity);

        // ----------- UPDATE SOLD -----------
        int currentSold = product.getSold() != null ? product.getSold() : 0;
        product.setSold(currentSold + qty);

        // ----------- UPDATE STOCK -----------
        int currentStock = product.getStock();

        // prevent negative stock
        if (currentStock >= qty) {
            product.setStock(currentStock - qty);
        } else {
            throw new RuntimeException("Not enough stock available!");
        }

        session.update(product);
    }
}

            tx.commit();

            responseJson.addProperty("success", true);

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
            responseJson.addProperty("error", e.getMessage());
        } finally {
            session.close();
        }

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(gson.toJson(responseJson));
    }
}
