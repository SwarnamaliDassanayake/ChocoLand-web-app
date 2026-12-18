package controller; 

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import entity.Watch;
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

@WebServlet(name = "LoadWatch", urlPatterns = {"/LoadWatch"})
public class LoadWatch extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject json = new JsonObject();
        json.addProperty("success", false);

        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            // =================== Criteria ===================
            // Load all watch records
            Criteria watchCriteria = session.createCriteria(Watch.class);
            List<Watch> watchList = watchCriteria.list();

            JsonArray watchArray = new JsonArray();

            for (Watch watch : watchList) {
                JsonObject wJson = new JsonObject();

                User user = watch.getUser();
                Product product = watch.getProduct();

                if (user != null && product != null) {
                    wJson.addProperty("id", watch.getId());
                    wJson.addProperty("user_mail", user.getMail());
                    wJson.addProperty("user_name", user.getName());
                    wJson.addProperty("user_mobile", user.getMobile());

                    wJson.addProperty("product_id", product.getId());
                    wJson.addProperty("product_name", product.getName());
                    wJson.addProperty("product_image", product.getImage());
                    wJson.addProperty("product_price", product.getPrice());
                    wJson.addProperty("product_description", product.getDescription());

                    Category category = product.getCategory();
                    if (category != null) {
                        wJson.addProperty("category_id", category.getId());
                        wJson.addProperty("category_name", category.getCategory());
                    } else {
                        wJson.addProperty("category_id", 0);
                        wJson.addProperty("category_name", "Uncategorized");
                    }

                    watchArray.add(wJson);
                }
            }

            json.add("watch", watchArray);
            json.addProperty("success", true);

        } catch (Exception e) {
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