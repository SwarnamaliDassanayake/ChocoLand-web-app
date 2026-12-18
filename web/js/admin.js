document.addEventListener("DOMContentLoaded", async () => {
    try {
        // ----------- LOAD DATA ----------- //
        const response = await fetch("http://localhost:8080/chocoland/LoadData");
        const data = await response.json();

        if (!data.success)
            return;

        // ----------- DROPDOWNS ----------- //
        const categoryDropdown = document.getElementById("product-category");
        const searchCategoryDropdown = document.getElementById("search-category");
        const searchOrderCategoryDropdown = document.getElementById("search-order-category");

        categoryDropdown.innerHTML = '<option value="">Select Category</option>';
        if (searchCategoryDropdown)
            searchCategoryDropdown.innerHTML = '<option value="">Search Category</option>';
        if (searchOrderCategoryDropdown)
            searchOrderCategoryDropdown.innerHTML = '<option value="">All Categories</option>';

        data.categoryList.forEach(category => {
            // Product add/edit dropdown
            const option1 = document.createElement("option");
            option1.value = category.id;
            option1.textContent = category.category;
            categoryDropdown.appendChild(option1);

            // Product search dropdown
            if (searchCategoryDropdown) {
                const option2 = document.createElement("option");
                option2.value = category.id;
                option2.textContent = category.category;
                searchCategoryDropdown.appendChild(option2);
            }

            // Order search category dropdown
            if (searchOrderCategoryDropdown) {
                const option3 = document.createElement("option");
                option3.value = category.id;
                option3.textContent = category.category;
                searchOrderCategoryDropdown.appendChild(option3);
            }
        });

        // ----------- SEARCH PRODUCTS ----------- //
        function searchProduct() {
            // sub-functionality: filter product list
            const searchInput = document.getElementById("search-product").value.toLowerCase();
            const selectedCategory = document.getElementById("search-category").selectedOptions[0].text.toLowerCase();
            const productItems = document.querySelectorAll("#search-results .product-item");
            const container = document.getElementById("search-results");
            let found = false;

            productItems.forEach(item => {
                const name = item.querySelector("#search-product-name").textContent.toLowerCase();
                const categoryName = item.querySelector("#search-product-category").textContent.toLowerCase();
                const matchesName = name.includes(searchInput);
                const matchesCategory = !selectedCategory || selectedCategory === "search category" || categoryName === selectedCategory;

                item.style.display = matchesName && matchesCategory ? "" : "none";
                if (matchesName && matchesCategory)
                    found = true;
            });

            let msg = container.querySelector(".no-results");
            if (!found && !msg) {
                msg = document.createElement("p");
                msg.className = "no-results";
                msg.textContent = "No items found";
                container.appendChild(msg);
            } else if (msg)
                msg.remove();
        }

        document.getElementById("search-product").addEventListener("input", searchProduct);
        document.getElementById("search-category").addEventListener("change", searchProduct);

        // ----------- DISPLAY PRODUCTS ----------- //
        const searchResults = document.getElementById("search-results");
        if (searchResults) {
            searchResults.innerHTML = "";
            data.productList.forEach(product => {
                const productDiv = document.createElement("div");
                productDiv.className = "product-item";

                productDiv.innerHTML = `
                    <div class="form-column" style="max-width: 80%;">
                        <img id="image-product" src="assets/products/${product.image || 'chocoland.png'}" 
                             alt="${product.name}" style="width: 100px; height: 90px; margin-right: 2px;">
                    </div>
                    <div class="form-column" style="max-width: 80%; display: flex; flex-direction: column; align-items: flex-start;">
                        <strong id="search-product-name">${product.name}</strong>
                        <div class="form-row" style="margin-top: 5px;">
                            <span id="search-product-category">${product.category.category}</span>
                            <span style="margin-left: 15px;">Stock: ${product.stock}</span>
                        </div>
                    </div>
                    <div class="form-column" style="max-width: 20%;">
                        <button class="edit-btn">Edit</button>
                        <button class="delete-btn">Delete</button>
                    </div>
                `;

                // ----------- EDIT PRODUCT ----------- //
                productDiv.querySelector(".edit-btn").addEventListener("click", async () => {
                    // sub-functionality: load product details for edit
                    try {
                        const response = await fetch(`http://localhost:8080/chocoland/LoadProduct?id=${product.id}`);
                        const result = await response.json();

                        if (!result.success)
                            return console.error("❌ Failed to load product data:", result.error);
                        const productData = result.data;

                        document.getElementById("product-id").value = productData.id || "";
                        document.getElementById("product-name").value = productData.name || "";
                        document.getElementById("product-category").value = productData.categoryId || "";
                        document.getElementById("product-stock-count").value = productData.stock || "";
                        document.getElementById("product-weight").value = productData.weight || "";
                        document.getElementById("product-price").value = productData.price || "";
                        document.getElementById("product-description").value = productData.description || "";
                        document.getElementById("ingredients").value = productData.ingredients || "";
                        document.getElementById("product-origin").value = productData.source || "";
                        document.getElementById("product-warehouse-instructions").value = productData.warehouse || "";

                        const imagePreview = document.getElementById("image-preview");
                        imagePreview.src = productData.image ? `assets/products/${productData.image}` : "assets/chocoland.png";

                        const tableBody = document.querySelector("#nutritional-table tbody");
                        tableBody.innerHTML = "";

                        if (productData.nutritionalList && productData.nutritionalList.length > 0) {
                            productData.nutritionalList
                                    .filter(n => n.product_id === productData.id)
                                    .forEach(n => {
                                        const row = document.createElement("tr");
                                        row.dataset.id = n.nutritional_id;
                                        row.innerHTML = `
                                        <td>${n.nutritional_name}</td>
                                        <td>${n.weight}</td>
                                        <td>
                                            <button type="button" class="remove-btn">
                                                <span class="material-icons">delete</span>
                                            </button>
                                        </td>
                                    `;
                                        row.querySelector(".remove-btn").addEventListener("click", () => row.remove());
                                        tableBody.appendChild(row);
                                    });
                        }

                        document.getElementById("add-product-form").scrollIntoView({behavior: "smooth"});
                        document.getElementById("add-product").style.display = "none";
                        document.getElementById("update-product").style.display = "inline-block";

                    } catch (err) {
                        console.error("❌ Error fetching product details:", err);
                    }
                });

                // ----------- DELETE PRODUCT ----------- //
                productDiv.querySelector(".delete-btn").addEventListener("click", async () => {
                    // sub-functionality: confirm and delete product
                    const confirmDelete = confirm(`⚠️ Are you sure you want to delete this product?`);
                    if (!confirmDelete)
                        return;

                    try {
                        const response = await fetch(`http://localhost:8080/chocoland/DeleteProduct?id=${product.id}`);
                        const result = await response.json();

                        if (!result.success) {
                            return alert(`❌ Failed to delete product: ${result.error}`);
                        }

                        productDiv.remove();
                        alert("✅ Product deleted successfully!");

                    } catch (err) {
                        console.error("❌ Error deleting product:", err);
                        alert("❌ An error occurred while deleting the product.");
                    }
                });

                searchResults.appendChild(productDiv);
            });
        }

        // ----------- LOAD NUTRITIONAL DROPDOWN ----------- //
        const nutritionalDropdown = document.getElementById("product-Nutritional");
        nutritionalDropdown.innerHTML = '<option value="">Select Nutritional</option>';
        data.nutritionalList.forEach(n => {
            const option = document.createElement("option");
            option.value = n.id;
            option.textContent = n.nutritional;
            nutritionalDropdown.appendChild(option);
        });

        // ----------- ADD NUTRITIONAL INFO ----------- //
        document.getElementById("add-nutritional-info").addEventListener("click", () => {
            // sub-functionality: add row to nutritional table
            const nutritionalId = nutritionalDropdown.value;
            const nutritionalName = nutritionalDropdown.options[nutritionalDropdown.selectedIndex].text;
            const weightInput = document.getElementById("product-nutritional-weight");
            const weight = weightInput.value.trim();
            const tableBody = document.querySelector("#nutritional-table tbody");

            if (!nutritionalId || !weight)
                return alert("❌ Please select nutritional type and enter weight");

            if ([...tableBody.querySelectorAll("tr")].some(row => row.dataset.id === nutritionalId))
                return alert("❌ This nutritional item already added");

            const row = document.createElement("tr");
            row.dataset.id = nutritionalId;
            row.innerHTML = `
                <td>${nutritionalName}</td>
                <td>${weight}</td>
                <td>
                    <button type="button" class="remove-btn">
                        <span class="material-icons">delete</span>
                    </button>
                </td>
            `;
            row.querySelector(".remove-btn").addEventListener("click", () => row.remove());
            tableBody.appendChild(row);

            nutritionalDropdown.value = "";
            weightInput.value = "";
        });

        // ----------- ADD PRODUCT ----------- //
        document.getElementById("add-product").addEventListener("click", async (e) => {
            // sub-functionality: collect form data and submit
            e.preventDefault();

            try {
                const formData = new FormData();
                formData.append("name", document.getElementById("product-name").value.trim());
                formData.append("categoryId", document.getElementById("product-category").value);
                formData.append("stock", document.getElementById("product-stock-count").value.trim());
                formData.append("weight", document.getElementById("product-weight").value.trim());
                formData.append("price", document.getElementById("product-price").value.trim());
                formData.append("description", document.getElementById("product-description").value.trim());
                formData.append("ingredients", document.getElementById("ingredients").value.trim());
                formData.append("source", document.getElementById("product-origin").value.trim());
                formData.append("warehouse", document.getElementById("product-warehouse-instructions").value.trim());

                const imageFile = document.getElementById("product-image").files[0];
                if (imageFile)
                    formData.append("image", imageFile);

                const nutritionals = [...document.querySelectorAll("#nutritional-table tbody tr")].map(row => ({
                        id: row.dataset.id,
                        weight: row.children[1].textContent
                    }));
                formData.append("nutritionals", JSON.stringify(nutritionals));

                const response = await fetch("http://localhost:8080/chocoland/AddProduct", {
                    method: "POST",
                    body: formData
                });
                const result = await response.json();

                if (!result.success) {
                    alert(`❌ Failed to add product: ${result.error}`);
                    return;
                }

                alert("✅ Product added successfully!");
                location.reload(); // reload page to show new product
            } catch (err) {
                console.error("❌ Error adding product:", err);
                alert("❌ Error occurred while adding product.");
            }
        });

        // ----------- UPDATE PRODUCT ----------- //
        document.getElementById("update-product").addEventListener("click", async (e) => {
            // sub-functionality: update selected product
            e.preventDefault();

            try {
                const productId = document.getElementById("product-id").value;
                if (!productId)
                    return alert("❌ No product selected for update");

                const formData = new FormData();
                formData.append("id", productId);
                formData.append("name", document.getElementById("product-name").value.trim());
                formData.append("categoryId", document.getElementById("product-category").value);
                formData.append("stock", document.getElementById("product-stock-count").value.trim());
                formData.append("weight", document.getElementById("product-weight").value.trim());
                formData.append("price", document.getElementById("product-price").value.trim());
                formData.append("description", document.getElementById("product-description").value.trim());
                formData.append("ingredients", document.getElementById("ingredients").value.trim());
                formData.append("source", document.getElementById("product-origin").value.trim());
                formData.append("warehouse", document.getElementById("product-warehouse-instructions").value.trim());

                const imageFile = document.getElementById("product-image").files[0];
                if (imageFile)
                    formData.append("image", imageFile);

                const nutritionals = [...document.querySelectorAll("#nutritional-table tbody tr")].map(row => ({
                        id: row.dataset.id,
                        weight: row.children[1].textContent
                    }));
                formData.append("nutritionals", JSON.stringify(nutritionals));

                const response = await fetch("http://localhost:8080/chocoland/UpdateProduct", {
                    method: "POST",
                    body: formData
                });
                const result = await response.json();

                if (!result.success) {
                    alert(`❌ Failed to update product: ${result.error}`);
                    return;
                }

                alert("✅ Product updated successfully!");
                location.reload(); // reload page to reflect changes
            } catch (err) {
                console.error("❌ Error updating product:", err);
                alert("❌ Error occurred while updating product.");
            }
        });

        // ----------- LOAD ORDERS ----------- //
        async function loadOrders() {
            try {
                const email = localStorage.getItem("userEmail");
                const url = email
                        ? `http://localhost:8080/chocoland/LoadOrder?email=${email}`
                        : `http://localhost:8080/chocoland/LoadOrder`;

                const response = await fetch(url);
                const data = await response.json();

                if (!data.success)
                    return console.error("❌ Failed to load orders");

                const searchOrders = document.getElementById("search-orders");
                if (!searchOrders)
                    return;

                searchOrders.innerHTML = "";

                data.orders.forEach(order => {
                    const quantity = Number(order.quantity) || 0;
                    const price = Number(order.price) || 0;
                    const totalPrice = price * quantity;

                    const orderDiv = document.createElement("div");
                    orderDiv.className = "product-item";
                    orderDiv.innerHTML = `
                        <div>
                            <strong>Product:</strong> ${order.productName} <br>
                            <strong>Category:</strong> ${order.category} <br>
                            <strong>Quantity:</strong> ${quantity} <br>
                            <strong>Price:</strong> ${price} <br>
                            <strong>Total:</strong> ${totalPrice} <br>
                            <strong>Status:</strong> <span class="order-status">${order.status}</span> <br>
                            <button class="status-update-btn">Update Status</button>
                        </div>
                    `;

                    // ----------- UPDATE ORDER STATUS ----------- //
                    orderDiv.querySelector(".status-update-btn").addEventListener("click", async () => {
                        // sub-functionality: prompt and update status
                        const newStatus = prompt("Enter new status:", order.status);
                        if (!newStatus)
                            return;
                        try {
                            const res = await fetch(`http://localhost:8080/chocoland/UpdateOrderStatus?id=${order.id}&status=${encodeURIComponent(newStatus)}`);
                            const result = await res.json();
                            if (result.success) {
                                orderDiv.querySelector(".order-status").textContent = newStatus;
                                alert("✅ Order status updated!");
                            } else
                                alert("❌ Failed to update order status");
                        } catch (err) {
                            console.error(err);
                            alert("❌ Error updating status");
                        }
                    });

                    searchOrders.appendChild(orderDiv);
                });

            } catch (err) {
                console.error("❌ Error loading orders:", err);
            }
        }

        loadOrders();

        // ----------- SEARCH ORDERS ----------- //
        function filterOrders() {
            // sub-functionality: filter orders by name, date, category
            const searchInput = document.getElementById("search-order").value.toLowerCase();
            const searchDate = document.getElementById("search-order-date").value;
            const selectedCategory = document.getElementById("search-order-category").selectedOptions[0].text.toLowerCase();
            const orders = document.querySelectorAll("#search-orders .product-item");

            orders.forEach(order => {
                const productName = order.querySelector("strong").textContent.toLowerCase();
                const category = order.querySelector("strong:nth-child(2)").textContent.toLowerCase();
                const date = order.querySelector("strong:nth-child(4)")?.textContent || "";

                const matchesName = productName.includes(searchInput);
                const matchesCategory = selectedCategory === "all categories" || category.includes(selectedCategory);
                const matchesDate = !searchDate || date.includes(searchDate);

                order.style.display = matchesName && matchesCategory && matchesDate ? "" : "none";
            });
        }

        document.getElementById("search-order").addEventListener("input", filterOrders);
        document.getElementById("search-order-date").addEventListener("change", filterOrders);

    } catch (err) {
        console.error("❌ Error loading data:", err);
    }
});