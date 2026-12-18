package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.Category;
import entity.Product;
import entity.City;
import entity.Nutritional;
import entity.User;
import org.hibernate.Criteria;
import org.hibernate.FetchMode;
import org.hibernate.Session;
import org.hibernate.criterion.Order;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.HibernateUtil;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadData", urlPatterns = {"/LoadData"})
public class LoadData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("success", false);
        Gson gson = new Gson();

        Session session = HibernateUtil.getSessionFactory().openSession();

        try {
            // Categories
            Criteria categoryCriteria = session.createCriteria(Category.class);
            List<Category> categoryList = categoryCriteria.list();
            jsonObject.add("categoryList", gson.toJsonTree(categoryList));

            // Products (with category)
            Criteria productCriteria = session.createCriteria(Product.class);
            productCriteria.setFetchMode("category", FetchMode.JOIN);
            productCriteria.addOrder(Order.desc("id"));
            List<Product> productList = productCriteria.list();
            jsonObject.add("productList", gson.toJsonTree(productList));

            //Cities
            Criteria cityCriteria = session.createCriteria(City.class);
            List<City> cityList = cityCriteria.list();
            jsonObject.add("cityList", gson.toJsonTree(cityList));

            // Nutritional
            Criteria nutritionalCriteria = session.createCriteria(Nutritional.class);
            List<Nutritional> nutritionalList = nutritionalCriteria.list();
            jsonObject.add("nutritionalList", gson.toJsonTree(nutritionalList));

            // ------------------ User Filter by Email ------------------
            String email = request.getParameter("email");
            if (email != null && !email.trim().isEmpty()) {

                Criteria userCriteria = session.createCriteria(User.class);
                userCriteria.add(Restrictions.eq("mail", email.trim())); // filter by email
                List<User> userList = userCriteria.list();

                // Build JSON with only mail, name, mobile
                if (userList != null && !userList.isEmpty()) {
                    JsonObject userJson = new JsonObject();
                    User user = userList.get(0);
                    userJson.addProperty("mail", user.getMail());
                    userJson.addProperty("name", user.getName());
                    userJson.addProperty("mobile", user.getMobile());

                    jsonObject.add("user", userJson);
                }
            }

            jsonObject.addProperty("success", true);
            
             // ------------------ Orders Filter by Email ------------------
Criteria orderCriteria = session.createCriteria(entity.Order.class);

// join related tables
orderCriteria.setFetchMode("city", FetchMode.JOIN);
orderCriteria.setFetchMode("status", FetchMode.JOIN);

// filter by same email
if (email != null && !email.trim().isEmpty()) {
    orderCriteria.add(Restrictions.eq("userMail", email.trim()));
}

// latest orders first
orderCriteria.addOrder(Order.desc("id"));

List<entity.Order> orderList = orderCriteria.list();

// build custom JSON array
com.google.gson.JsonArray orderArray = new com.google.gson.JsonArray();

for (entity.Order o : orderList) {
    JsonObject orderJson = new JsonObject();

    orderJson.addProperty("id", o.getId());
    orderJson.addProperty("name", o.getName());
    orderJson.addProperty("date", String.valueOf(o.getDate()));
    orderJson.addProperty("quantity", o.getQuantity());
    orderJson.addProperty("price", o.getPrice());
    orderJson.addProperty("mobile", o.getMobile());
    orderJson.addProperty("address", o.getAddress());

    // city
    if (o.getCity() != null) {
        orderJson.addProperty("city", o.getCity().getCity());
    }

    // status
    if (o.getStatus() != null) {
        orderJson.addProperty("status", o.getStatus().getStatus());
    }

    orderArray.add(orderJson);
}

// add to response
jsonObject.add("orders", orderArray);
            
            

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
