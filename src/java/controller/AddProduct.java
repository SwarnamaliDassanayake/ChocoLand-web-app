package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import entity.Product;
import entity.Category;
import entity.Nutritional;
import entity.NutritionalHasProduct;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import model.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

@WebServlet(name = "AddProduct", urlPatterns = {"/AddProduct"})
@MultipartConfig // ✅ Required for file upload
public class AddProduct extends HttpServlet {

    // Folder to save uploaded images
    private static final String UPLOAD_DIR = "assets/products";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseJson = new JsonObject();
        responseJson.addProperty("success", false);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            // -------------------- GET PRODUCT DATA --------------------
            String productDataJson = request.getParameter("productData");
            if (productDataJson == null) {
                throw new Exception("productData is NULL (frontend not sending)");
            }

            JsonObject requestJson = gson.fromJson(productDataJson, JsonObject.class);

            // Extract data
            String name = requestJson.has("name") ? requestJson.get("name").getAsString() : null;
            int categoryId = requestJson.has("categoryId") ? requestJson.get("categoryId").getAsInt() : 0;
            int stock = requestJson.has("stock") ? requestJson.get("stock").getAsInt() : 0;
            double weight = requestJson.has("weight") ? requestJson.get("weight").getAsDouble() : 0;
            double price = requestJson.has("price") ? requestJson.get("price").getAsDouble() : 0;

            String description = requestJson.has("description") ? requestJson.get("description").getAsString() : null;
            String ingredients = requestJson.has("ingredients") ? requestJson.get("ingredients").getAsString() : null;
            String origin = requestJson.has("origin") ? requestJson.get("origin").getAsString() : null;
            String warehouseInstructions = requestJson.has("warehouseInstructions") ? requestJson.get("warehouseInstructions").getAsString() : null;

            // Validation
            if (name == null || name.isEmpty()) {
                throw new Exception("Product name missing");
            }
            if (categoryId == 0) {
                throw new Exception("Category ID missing");
            }

           // -------------------- HANDLE IMAGE UPLOAD --------------------
            Part filePart = request.getPart("productImage"); // same key as AddProduct
            String fileName = null;

            if (filePart != null && filePart.getSize() > 0) {

            // Generate unique file name
            fileName = System.currentTimeMillis() + "_" + filePart.getSubmittedFileName();

            // Set upload path to project assets/products folder
            String uploadPath = "D:\\viva project\\chocoland\\web\\assets\\products";

            // Create directory if it doesn't exist
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // Copy file to destination
            File file = new File(uploadDir, fileName);
            try (InputStream input = filePart.getInputStream()) {
                Files.copy(input, file.toPath());
            }
        }


            // -------------------- GET NUTRITIONAL DATA --------------------
            String nutritionalDataJson = request.getParameter("nutritionalData");
            List<JsonObject> nutritionalList = new ArrayList<>();
            if (nutritionalDataJson != null && !nutritionalDataJson.isEmpty()) {
                nutritionalList = gson.fromJson(
                        nutritionalDataJson,
                        new TypeToken<List<JsonObject>>() {
                        }.getType()
                );
            }

            // -------------------- SAVE PRODUCT --------------------
            tx = session.beginTransaction();

            Product product = new Product();
            product.setName(name);
            product.setStock(stock);
            product.setWeight(weight);
            product.setPrice(price);
            product.setDescription(description);
            product.setIngredients(ingredients);
            product.setSource(origin);
            product.setWarehouse(warehouseInstructions);
            product.setSold(0);

            if (fileName != null) {
                product.setImage(fileName); // ✅ store filename in DB
            }

            Category category = (Category) session.get(Category.class, categoryId);
            if (category == null) {
                throw new Exception("Category NOT FOUND in DB. ID: " + categoryId);
            }

            product.setCategory(category);
            session.save(product);

            // -------------------- SAVE NUTRITIONAL DATA --------------------
            for (JsonObject nut : nutritionalList) {
                int nutritionalId = nut.get("nutritionalId").getAsInt();
                double nutWeight = nut.get("weight").getAsDouble();

                Nutritional nutritional = (Nutritional) session.get(Nutritional.class, nutritionalId);
                if (nutritional == null) {
                    continue;
                }

                NutritionalHasProduct nhp = new NutritionalHasProduct();
                nhp.setProduct(product);
                nhp.setNutritional(nutritional);
                nhp.setWeight(nutWeight);

                session.save(nhp);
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
