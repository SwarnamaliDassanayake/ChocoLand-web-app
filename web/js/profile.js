document.addEventListener("DOMContentLoaded", async () => {
    setTimeout(async () => {

        // ----------- ELEMENTS ----------- //
        const userElement = document.getElementById("userLOggedMail");
        const emailInput = document.getElementById("email");
        const fullNameInput = document.getElementById("full-name");
        const mobileInput = document.getElementById("mobile");
        const passwordInput = document.getElementById("password");
        const confirmPasswordInput = document.getElementById("confirm-password");
        const updateBtn = document.getElementById("update-user");

        const ordersContainer = document.querySelector("#orders .search-results");
        const searchInput = document.getElementById("search-order");

        let loggedEmail = "";

        // ----------- LOAD LOGGED USER ----------- //
        if (userElement && userElement.textContent.trim() !== "") {
            loggedEmail = userElement.textContent.trim();

            if (emailInput) {
                emailInput.value = loggedEmail;
                emailInput.readOnly = true;

                // ----------- LOAD USER DATA ----------- //
                try {
                    const response = await fetch(`http://localhost:8080/chocoland/LoadData?email=${loggedEmail}`);
                    const result = await response.json();

                    if (result.success && result.user) {
                        const user = result.user;
                        fullNameInput.value = user.name || "";
                        mobileInput.value = user.mobile || "";
                        emailInput.value = user.mail || "";
                        console.log("User data loaded:", user);
                    }

                } catch (error) {
                    console.error("❌ Error loading user data:", error);
                }
            }
        } else {
            console.log("❌ User not found in header");
            return;
        }

        // ----------- UPDATE USER DETAILS ----------- //
        if (updateBtn) {
            updateBtn.addEventListener("click", async (e) => {
                e.preventDefault();

                const fullName = fullNameInput.value.trim();
                const email = emailInput.value.trim();
                const mobile = mobileInput.value.trim();
                const password = passwordInput.value;
                const confirmPassword = confirmPasswordInput.value;

                // ----------- VALIDATION ----------- //
                if (fullName.length < 3) {
                    alert("⚠️ Full Name must be at least 3 characters.");
                    return;
                }

                const mobileRegex = /^07(0|1|2|4|5|6|7|8)\d{7}$/;
                if (!mobileRegex.test(mobile)) {
                    alert("⚠️ Invalid mobile number.");
                    return;
                }

                if (password.trim() !== "") {
                    const passRegex = /^(?=.*[A-Za-z])(?=.*\d)(?=.*[@#&\-])[A-Za-z\d@#&\-]{5,}$/;

                    if (!passRegex.test(password)) {
                        alert("⚠️ Weak password.");
                        return;
                    }

                    if (password !== confirmPassword) {
                        alert("⚠️ Passwords do not match!");
                        return;
                    }
                }

                // ----------- PREPARE DATA ----------- //
                const bodyData = {mail: email, name: fullName, mobile: mobile};
                if (password.trim() !== "")
                    bodyData.password = password;

                // ----------- SEND UPDATE REQUEST ----------- //
                try {
                    const response = await fetch("http://localhost:8080/chocoland/UpdateUser", {
                        method: "POST",
                        headers: {"Content-Type": "application/json"},
                        body: JSON.stringify(bodyData)
                    });

                    const result = await response.json();

                    if (result.success) {
                        alert("✅ User updated successfully!");
                        location.reload();
                    } else {
                        alert("❌ Update failed: " + result.error);
                    }

                } catch (error) {
                    console.error("❌ Update error:", error);
                }
            });
        }

        // ----------- LOAD ORDERS ----------- //
        try {
            const response = await fetch(`http://localhost:8080/chocoland/LoadOrder?email=${loggedEmail}`);
            const result = await response.json();

            if (result.success && Array.isArray(result.orders)) {
                console.log("Orders loaded for email:", loggedEmail, result.orders);
            } else {
                console.log("❌ No orders found for email:", loggedEmail);
            }

            const userOrders = result.orders.filter(order => order.user_mail === loggedEmail);

            if (ordersContainer) {
                ordersContainer.innerHTML = "";

                if (userOrders.length > 0) {
                    userOrders.forEach(order => {
                        const total = order.price * order.quantity + 300;

                        const html = `
    <div class="product-item order-item">
        <div class="product-image-box">
            <div class="order-status">
                <span class="status-text">${order.status}</span>
            </div>
            <img src="assets/products/${order.image || 'chocoland.png'}" alt="${order.productName}">
            <div class="product-info">
                <strong class="product-name">${order.productName}</strong> 
                <strong class="product-category">${order.categoryName}</strong>
            </div>
        </div>

        <div class="product-details">
            <div class="card-header">
                <span><strong>${order.id}</strong></span>
                <span>${order.date}</span>
            </div>

            <div class="order-info">
                <div class="left-info">
                    <strong style="font-style: italic">Order By:</strong>
                    <span> ${order.name}</span>
                    <span>${order.address}</span>
                    <span>${order.city}</span>
                    <span><strong><span class="material-icons" style="vertical-align:middle; font-size:16px;">phone</span></strong> ${order.mobile}</span>
                </div>

                <div class="right-info">
                    <span><strong>Price:</strong> Rs.${order.price}</span>
                    <span><strong>Qty:</strong> ${order.quantity}</span>
                    <span><strong>Delivery:</strong> Rs.300</span>
                    <span class="total-price"><strong>Total:</strong> Rs.${total}</span>
                </div>
            </div>

            <div class="product-actions">
                ${order.status === 'pending' || order.status === 'completed' ? `
                <button class="delete-btn" style="margin-left: auto; display: flex; align-items: center;">
                    <span class="material-icons">delete</span>
                </button>` : ''}
            </div>
        </div>
    </div>
    `;

                        // Insert the HTML first
                        ordersContainer.insertAdjacentHTML("beforeend", html);

                        // Select the last inserted product-item to attach the listener
                        const productDiv = ordersContainer.lastElementChild;

                        // ----------- DELETE ORDER ----------- //
                        const deleteBtn = productDiv.querySelector(".delete-btn");
                        if (deleteBtn) {
                            deleteBtn.addEventListener("click", async () => {
                                console.log("Deleting Order ID:", order.id);

                                const confirmDelete = confirm(`⚠️ Delete order ID ${order.id}?`);
                                if (!confirmDelete)
                                    return;

                                try {
                                    const response = await fetch(`http://localhost:8080/chocoland/DeleteOrder?id=${encodeURIComponent(order.id)}`);
                                    const result = await response.json();

                                    if (!result.success) {
                                        alert(`❌ ${result.error}`);
                                        return;
                                    }

                                    productDiv.remove();
                                    alert(`✅ ${result.message}`);
                                } catch (err) {
                                    console.error("❌ Error deleting order:", err);
                                    alert("❌ An error occurred while deleting the order.");
                                }
                            });
                        }
                    });

                } else {
                    ordersContainer.innerHTML = "<p>No orders found.</p>";
                }
            }

        } catch (error) {
            console.error("❌ Error loading orders:", error);
        }

        // ----------- LOAD WATCHLIST ----------- //
        try {
            const response = await fetch(`http://localhost:8080/chocoland/LoadWatch`);
            const result = await response.json();

            if (result.success && Array.isArray(result.watch)) {
                const userWatch = result.watch.filter(item => item.user_mail === loggedEmail);
                const watchContainer = document.querySelector("#watch .search-results");

                if (watchContainer) {
                    watchContainer.innerHTML = "";

                    if (userWatch.length > 0) {
                        userWatch.forEach(item => {
                            // ----------- INSERT WATCH ITEMS ----------- //
                            const html = `
    <div class="product-item cart-item">
        <div class="product-image-box">
            <img src="assets/products/${item.product_image || 'chocoland.png'}" alt="${item.product_name}">
        </div>

        <div class="product-details">
            <div class="card-header">
                <span class="product-name">${item.product_name}</span>
                <span class="product-category">${item.category_name}</span>
            </div>
            <p style="font-size: 12px;">${item.product_description}</p>
            <div class="product-pricing">
                <span class="price"><strong>Price:</strong> Rs.${item.product_price}</span>
            </div>

            <div class="product-actions">
                <button class="buy-btn">
                    <span class="material-icons">payment</span>
                </button>
                <button class="cart-btn" data-watch-id="${item.id}">
                    <span class="material-icons">add_shopping_cart</span>
                </button>
                <button class="remove-watch-btn" data-watch-id="${item.id}">
                    <span class="material-icons">delete</span>
                </button>
            </div>
        </div>
    </div>
    `;

                            // Insert the HTML
                            watchContainer.insertAdjacentHTML("beforeend", html);

                            // Select the last inserted element in watchContainer
                            const productDiv = watchContainer.lastElementChild;

                            // ----------- DELETE WATCH ----------- //
                            const deleteBtn = productDiv.querySelector(".remove-watch-btn");
                            if (deleteBtn) {
                                deleteBtn.addEventListener("click", async () => {
                                    console.log("Deleting Watch ID:", item.id); // FIXED typo

                                    const confirmDelete = confirm(`⚠️ Delete this watch item?`);
                                    if (!confirmDelete)
                                        return;

                                    try {
                                        const response = await fetch(`http://localhost:8080/chocoland/DeleteWatch?id=${encodeURIComponent(item.id)}`);
                                        const result = await response.json();

                                        if (!result.success) {
                                            alert(`❌ ${result.error}`);
                                            return;
                                        }

                                        productDiv.remove();
                                        alert(`✅ ${result.message}`);
                                    } catch (err) {
                                        console.error("❌ Error deleting watch:", err);
                                        alert("❌ An error occurred while deleting the watch.");
                                    }
                                });
                            }
                        });
                    } else {
                        watchContainer.innerHTML = "<p>No items in your watchlist.</p>";
                    }
                }
            }

        } catch (error) {
            console.error("❌ Error loading watchlist:", error);
        }

        // ----------- LOAD CART ----------- //
        try {
            const response = await fetch("http://localhost:8080/chocoland/LoadCart");
            const result = await response.json();

            if (result.success && Array.isArray(result.cart)) {
                const userCart = result.cart.filter(item => item.user_mail === loggedEmail);
                const cartContainer = document.querySelector("#cart .search-results");

                if (cartContainer) {
                    cartContainer.innerHTML = "";

                    if (userCart.length > 0) {
                        userCart.forEach(item => {
                            // ----------- INSERT CART ITEMS ----------- //
                            const quantity = parseInt(item.quantity) || 1;
                            const price = parseFloat(item.product_price) || 0;
                            const total = price * quantity;

                            const html = `
    <div class="product-item cart-item">
        <div class="select-box">
            <input type="checkbox" class="cart-checkbox">
        </div>

        <div class="product-image-box">
            <img src="assets/products/${item.product_image || 'chocoland.png'}" alt="${item.product_name}">
            <div class="product-info">
                <strong class="product-name">${item.product_name}</strong> 
                <strong class="product-category">${item.category_name}</strong>
            </div>
        </div>

        <div class="cart-details">
            <span>Price: Rs.${price}</span>
            <div class="qty-box">
                <span>Quantity</span>
                <input type="number" value="${quantity}" min="1" class="qty-input" data-id="${item.id}">
            </div>
            <span class="total-price">Total: Rs.${total}</span>
            <div class="product-actions">
                <button class="buy-btn">
                    <span class="material-icons">payment</span>
                </button>
                <button class="view-btn" data-id="${item.product_id}">
                    <span class="material-icons">visibility</span>
                </button>
                <button class="remove-btn" data-id="${item.id}">
                    <span class="material-icons">delete</span>
                </button>
            </div>
        </div>
    </div>
    `;

                            // Insert HTML into cartContainer
                            cartContainer.insertAdjacentHTML("beforeend", html);

                            // Select the **last inserted cart item**
                            const productDiv = cartContainer.lastElementChild;

                            // ----------- DELETE CART ITEM ----------- //
                            const deleteBtn = productDiv.querySelector(".remove-btn"); // Correct class
                            if (deleteBtn) {
                                deleteBtn.addEventListener("click", async () => {
                                    console.log("Deleting Cart ID:", item.id);

                                    const confirmDelete = confirm(`⚠️ Delete this cart item?`);
                                    if (!confirmDelete)
                                        return;

                                    try {
                                        const response = await fetch(`http://localhost:8080/chocoland/DeleteCart?id=${encodeURIComponent(item.id)}`);
                                        const result = await response.json();

                                        if (!result.success) {
                                            alert(`❌ ${result.error}`);
                                            return;
                                        }

                                        productDiv.remove(); // Remove from DOM
                                        alert(`✅ ${result.message}`);
                                    } catch (err) {
                                        console.error("❌ Error deleting cart item:", err);
                                        alert("❌ An error occurred while deleting the cart item.");
                                    }
                                });
                            }
                        });
                    } else {
                        cartContainer.innerHTML = "<p>No items in your cart.</p>";
                    }
                }
            }

        } catch (error) {
            console.error("❌ Error loading cart:", error);
        }

        // ----------- UPDATE CART TOTAL ON QUANTITY CHANGE ----------- //
        document.addEventListener("input", function (e) {
            if (e.target.classList.contains("qty-input")) {
                const qty = parseInt(e.target.value);
                const cartItem = e.target.closest(".cart-item");
                const priceText = cartItem.querySelector("span").textContent;
                const price = parseInt(priceText.replace("Price: Rs.", ""));
                const total = qty * price;
                cartItem.querySelector(".total-price").textContent = "Total: Rs." + total;
            }
        });

        // ----------- LOAD CATEGORIES INTO SELECTS ----------- //
        try {
            const response = await fetch("http://localhost:8080/chocoland/LoadData");
            const result = await response.json();

            if (result.success && Array.isArray(result.categoryList)) {
                const ordersSelect = document.getElementById("category-select-order");
                const cartSelect = document.getElementById("category-select-cart");
                const watchSelect = document.getElementById("category-select-watch");

                const allSelects = [ordersSelect, cartSelect, watchSelect];

                allSelects.forEach(select => {
                    if (!select)
                        return;
                    select.innerHTML = "";

                    const defaultOption = document.createElement("option");
                    defaultOption.value = "";
                    defaultOption.textContent = "All Categories";
                    select.appendChild(defaultOption);

                    result.categoryList.forEach(category => {
                        const option = document.createElement("option");
                        option.value = category.category;
                        option.textContent = category.category;
                        select.appendChild(option);
                    });
                });

                console.log("Categories loaded:", result.categoryList);
            }
        } catch (err) {
            console.error("❌ Fetch error:", err);
        }

        // ----------- SEARCH + CATEGORY FILTER FUNCTION ----------- //
        function setupSearchAndCategory(inputId, selectId, containerSelector) {
            const input = document.getElementById(inputId);
            const select = document.getElementById(selectId);
            const container = document.querySelector(containerSelector);

            if (!input || !select || !container)
                return;

            function filterItems() {
                const query = input.value.toLowerCase();
                const selectedCategory = select.value.toLowerCase();
                const items = container.querySelectorAll(".product-item");

                let found = false;

                items.forEach(item => {
                    const nameElement = item.querySelector(".product-name");
                    const categoryElement = item.querySelector(".product-category");
                    if (!nameElement || !categoryElement)
                        return;

                    const productName = nameElement.textContent.toLowerCase();
                    const productCategory = categoryElement.textContent.toLowerCase();

                    const matchesName = productName.includes(query);
                    const matchesCategory = selectedCategory === "" || productCategory === selectedCategory;

                    if (matchesName && matchesCategory) {
                        item.style.display = "";
                        found = true;
                    } else {
                        item.style.display = "none";
                    }
                });

                let msg = container.querySelector(".no-results");
                if (!found) {
                    if (!msg) {
                        msg = document.createElement("p");
                        msg.className = "no-results";
                        msg.textContent = "No items found";
                        container.appendChild(msg);
                    }
                } else {
                    if (msg)
                        msg.remove();
                }
            }

            input.addEventListener("input", filterItems);
            select.addEventListener("change", filterItems);
        }

        // ----------- APPLY SEARCH + CATEGORY FILTER TO ALL SECTIONS ----------- //
        setupSearchAndCategory("search-input-order", "category-select-order", "#search-order");
        setupSearchAndCategory("search-input-cart", "category-select-cart", "#search-cart");
        setupSearchAndCategory("search-input-watch", "category-select-watch", "#search-watch");


        // ----------- VIEW BUTTON IN CART ----------- //
        document.addEventListener("click", function (e) {
            const btn = e.target.closest(".view-btn");

            if (btn) {
                const id = btn.dataset.id;

                if (!id) {
                    console.error("❌ No product found");
                    return;
                }

                console.log("Viewing product ID:", id);

                window.location.href = `product-detail.html?id=${id}`;
            }
        });

    }, 500);
});