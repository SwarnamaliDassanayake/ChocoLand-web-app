package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dto.OrderDTO;
import entity.Product;
import entity.User;
import entity.Order;
import org.hibernate.Criteria;
import org.hibernate.FetchMode;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import model.HibernateUtil;

@WebServlet(name = "LoadOrder", urlPatterns = {"/LoadOrder"})
public class LoadOrder extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("success", false);
        Gson gson = new Gson();

        Session session = HibernateUtil.getSessionFactory().openSession();

        try {
            String email = request.getParameter("email");

            // ------------------ Fetch User ------------------
            User user = null;
            if (email != null && !email.trim().isEmpty()) {
                Criteria userCriteria = session.createCriteria(User.class);
                userCriteria.add(Restrictions.eq("mail", email.trim()));
                List<User> userList = userCriteria.list();

                if (!userList.isEmpty()) {
                    user = userList.get(0);
                    JsonObject userJson = new JsonObject();
                    userJson.addProperty("mail", user.getMail());
                    userJson.addProperty("name", user.getName());
                    userJson.addProperty("mobile", user.getMobile());
                    jsonObject.add("user", userJson);
                }
            }

            // ------------------ Fetch Orders ------------------
            Criteria orderCriteria = session.createCriteria(Order.class);
            orderCriteria.setFetchMode("city", FetchMode.JOIN);
            orderCriteria.setFetchMode("status", FetchMode.JOIN);

            if (email != null && !email.trim().isEmpty()) {
                orderCriteria.add(Restrictions.eq("userMail", email.trim()));
            }

            List<Order> orderList = orderCriteria.list();

            // ------------------ Convert to OrderDTO ------------------
            JsonArray orderArray = new JsonArray();

            for (Order order : orderList) {
                OrderDTO dto = new OrderDTO();

                // Order fields
                dto.setId(String.valueOf(order.getId()));
                dto.setName(order.getName());
                dto.setDate(order.getDate() != null ? order.getDate().toString() : "");
                dto.setQuantity(order.getQuantity() != null ? String.valueOf(order.getQuantity()) : "1");
                dto.setPrice(order.getPrice() != null ? String.valueOf(order.getPrice()) : "0");
                dto.setMobile(order.getMobile() != null ? order.getMobile() : (user != null ? user.getMobile() : ""));
                dto.setAddress(order.getAddress() != null ? order.getAddress() : "");
                dto.setCity(order.getCity() != null ? order.getCity().getCity() : "");
                dto.setStatus(order.getStatus() != null ? order.getStatus().getStatus() : "");

                // Product fields
                if (order.getProductId() != null) {
                    Product product = (Product) session.get(Product.class, order.getProductId());
                     dto.setStatusId(order.getStatus().getId()); 
                     
                    if (product != null) {
                        dto.setProductId(product.getId());
                        dto.setProductName(product.getName());
                        dto.setImage(product.getImage());
        dto.setUser_mail(order.getUserMail()); // ✅ add user mail
  
                        // ---------------- Category ----------------
                        if (product.getCategory() != null) {
                            dto.setCategoryName(product.getCategory().getCategory());
                        }

                    }
                }

                orderArray.add(gson.toJsonTree(dto));
            }

            jsonObject.add("orders", orderArray);
            jsonObject.addProperty("success", true);

        } catch (Exception e) {
            e.printStackTrace();
            jsonObject.addProperty("error", e.getMessage());
        } finally {
            session.close();
        }

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(gson.toJson(jsonObject));
    }
}
