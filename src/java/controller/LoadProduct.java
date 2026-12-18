package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import entity.Product;
import entity.NutritionalHasProduct;
import org.hibernate.Session;
import model.HibernateUtil;
import java.util.List;
import entity.Nutritional;
import entity.Reviews;
import org.hibernate.criterion.Restrictions;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet(name = "LoadProduct", urlPatterns = {"/LoadProduct"})
public class LoadProduct extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject json = new JsonObject();
        json.addProperty("success", false);

        String idParam = request.getParameter("id");

        if (idParam == null) {
            json.addProperty("error", "Product ID is missing");
            send(response, gson, json);
            return;
        }

        int productId = Integer.parseInt(idParam);

        Session session = HibernateUtil.getSessionFactory().openSession();

        try {
            Product product = (Product) session.get(Product.class, productId);

            if (product == null) {
                json.addProperty("error", "Product not found");
            } else {

                JsonObject data = new JsonObject();
                data.addProperty("id", product.getId());
                data.addProperty("name", product.getName());
                data.addProperty("description", product.getDescription());
                data.addProperty("price", product.getPrice());
                data.addProperty("weight", product.getWeight());
                data.addProperty("stock", product.getStock());
                data.addProperty("sold", product.getSold());
                data.addProperty("ingredients", product.getIngredients());
                data.addProperty("source", product.getSource());
                data.addProperty("warehouse", product.getWarehouse());
                data.addProperty("image", product.getImage());

                // ✅ Category as string
                String categoryName = product.getCategory() != null ? product.getCategory().getCategory() : "Uncategorized";
                data.addProperty("category", categoryName);
// ✅ ADD THIS (Category ID)
                data.addProperty("categoryId",
                        product.getCategory() != null ? product.getCategory().getId() : 0);

                List<NutritionalHasProduct> nhpList = session.createQuery("FROM NutritionalHasProduct")
                        .list(); // returns List raw
                JsonArray nutritionalArray = new JsonArray();

                for (NutritionalHasProduct nhp : nhpList) {
                    JsonObject nJson = new JsonObject();

                    nJson.addProperty("product_id", nhp.getProduct().getId());
                    nJson.addProperty("nutritional_id", nhp.getNutritional().getId());
                    nJson.addProperty("weight", nhp.getWeight());
                    nJson.addProperty("nutritional_name", nhp.getNutritional().getNutritional()); // add name

                    nutritionalArray.add(nJson);
                }

                // ✅ Load other products in the same category
                JsonArray relatedProductsArray = new JsonArray();

// ===============================
// LOAD REVIEWS + COUNTS
// ===============================
                int happyCount = 0;
                int naturalCount = 0;
                int sadCount = 0;

                JsonArray reviewArray = new JsonArray();

                List<Reviews> reviewList = session.createCriteria(Reviews.class)
                        .add(Restrictions.eq("productId", productId))
                        .list();

                for (Reviews review : reviewList) {

                    if (review.getStatus() == 1) {
                        happyCount++;
                    } else if (review.getStatus() == 2) {
                        naturalCount++;
                    } else if (review.getStatus() == 3) {
                        sadCount++;
                    }

                    JsonObject reviewJson = new JsonObject();
                    reviewJson.addProperty("id", review.getId());
                    reviewJson.addProperty("status", review.getStatus());
                    reviewJson.addProperty("note", review.getNote());
                    reviewJson.addProperty("customer", review.getCustomer());

                    reviewArray.add(reviewJson);
                }

// ADD THESE THREE LINES (VERY IMPORTANT)
                data.addProperty("happyCount", happyCount);
                data.addProperty("naturalCount", naturalCount);
                data.addProperty("sadCount", sadCount);

// THIS LINE IS THE MOST IMPORTANT
                data.add("reviewList", reviewArray);
                data.add("nutritionalList", nutritionalArray);
                json.add("data", data);
                json.addProperty("success", true);
            }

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
