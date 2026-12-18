document.addEventListener("DOMContentLoaded", async () => {

    // ----------- LOAD PRODUCT ----------- //
    const urlParams = new URLSearchParams(window.location.search);
    const productId = urlParams.get("id");

    if (!productId) {
        console.error("No product ID found in URL");
        return;
    }

    try {
        const response = await fetch(`http://localhost:8080/chocoland/LoadProduct?id=${productId}`);
        const result = await response.json();

        if (result.success) {
            const product = result.data;

            function safeText(value, defaultText = "Not available") {
                return value != null && value !== "" ? value : defaultText;
            }

            // Set Product Image
            const productImage = document.getElementById("product-image");
            if (productImage) {
                productImage.src = product.image ? "assets/products/" + product.image : "assets/chocoland.png";
                productImage.alt = product.name || "Product Image";

                // Fallback if image not found
                productImage.onerror = () => {
                    productImage.src = "assets/chocoland.png";
                };
            }

            // Set Product Name
            document.getElementById("product-name").textContent = safeText(product.name);

            // Set Category
            document.getElementById("product-category").textContent = "Category: " + safeText(product.category);

            // Set Price
            const productPrice = product.price != null ? product.price : 0;
            document.getElementById("product-price").textContent = productPrice;

            // Set Stock
            document.getElementById("product-stock").textContent =
                    product.stock != null ? "Stock: " + product.stock : "Stock: 0";

            // Delivery Fee
            const deliveryFeeElement = document.getElementById("delivery-fee");
            const deliveryFee = 300; // Rs. 300 fixed
            deliveryFeeElement.textContent = `Rs ${deliveryFee}.00`;

            // Total Price
            const quantityInput = document.getElementById("quantity");
            const totalPriceElement = document.getElementById("total-price");

            function updateTotalPrice() {
                const quantity = parseInt(quantityInput.value) || 1;
                const total = (quantity * productPrice) + deliveryFee;
                totalPriceElement.textContent = `Rs ${total.toFixed(2)}`;
            }

            // Initial total price
            updateTotalPrice();

            // Update total price when quantity changes
            quantityInput.addEventListener("input", updateTotalPrice);

        } else {
            console.error("Backend error:", result.error);
        }

        // ----------- LOAD CITIES ----------- //
        const cityResponse = await fetch("http://localhost:8080/chocoland/LoadData");
        const cityResult = await cityResponse.json();

        if (cityResult.success) {
            const citySelect = document.getElementById("city");

            // Reset dropdown
            citySelect.innerHTML = `<option value="">Select City</option>`;

            cityResult.cityList.forEach(city => {
                const option = document.createElement("option");
                option.value = city.id;
                option.textContent = city.city;
                citySelect.appendChild(option);
            });

        } else {
            console.error("City load error:", cityResult.error);
        }

        // ----------- LOAD USER EMAIL ----------- //
        setTimeout(() => {
            const userElement = document.getElementById("userLOggedMail");
            const emailInput = document.getElementById("email");

            if (userElement && userElement.textContent.trim() !== "") {
                const userEmail = userElement.textContent.trim();
                if (emailInput) {
                    emailInput.value = userEmail;   // Set the email value
                    emailInput.readOnly = true;     // Make it read-only
                }
            } else {
                console.log("User not found in header");
            }
        }, 500); // wait for header to load

        // ----------- INSERT ORDER ----------- //
        document.getElementById("checkout").addEventListener("click", async function (e) {
            e.preventDefault();

            // Generate Unique Order ID
            function generateOrderId(length = 10) {
                const chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789#";
                let result = "";
                for (let i = 0; i < length; i++) {
                    result += chars.charAt(Math.floor(Math.random() * chars.length));
                }
                return result;
            }
            const orderId = generateOrderId();

            // Status ID
            const statusId = 1;

            // Get values from inputs
            const name = document.getElementById("name").value;
            const email = document.getElementById("email").value;
            const mobile = document.getElementById("mobile").value;
            const address = document.getElementById("address").value;
            const city = document.getElementById("city").value;
            const quantity = document.getElementById("quantity").value;
            const totalPrice = document.getElementById("product-price").textContent;

            // Get current date (without time)
            const today = new Date();
            const currentDate = today.getFullYear() + "-"
                    + String(today.getMonth() + 1).padStart(2, '0') + "-"
                    + String(today.getDate()).padStart(2, '0');

            // ----------- VALIDATIONS ----------- //
            if (!name) {
                alert("❌ Please enter your name.");
                return;
            }
            if (!mobile) {
                alert("❌ Please enter your mobile number.");
                return;
            }
            const mobilePattern = /^[0-9]{10,15}$/;
            if (!mobilePattern.test(mobile)) {
                alert("❌ Mobile number must be 10-15 digits.");
                return;
            }
            if (!address) {
                alert("❌ Please enter your address.");
                return;
            }
            if (!quantity) {
                alert("❌ Please enter quantity.");
                return;
            }
            if (isNaN(quantity) || parseInt(quantity) <= 0) {
                alert("❌ Quantity must be a positive number.");
                return;
            }
            if (!city || city === "0") {
                alert("❌ Please select a city.");
                return;
            }

            // ----------- SEND ORDER DATA ----------- //
            try {
                const response = await fetch("http://localhost:8080/chocoland/AddOrder", {
                    method: "POST",
                    headers: {"Content-Type": "application/json"},
                    body: JSON.stringify({
                        orderId: orderId,
                        productId: productId,
                        quantity: quantity,
                        totalPrice: totalPrice,
                        name: name,
                        email: email,
                        mobile: mobile,
                        address: address,
                        statusId: statusId,
                        cityId: city,
                        orderDate: currentDate
                    })
                });

                const result = await response.json();

                if (result.success) {

                    // ----------- PAYMENT ----------- //
                    var payment = {
                        sandbox: true,
                        merchant_id: "1227383",
                        return_url: "http://localhost:8080/chocoland/success.html",
                        cancel_url: "http://localhost:8080/chocoland/cancel.html",
                        notify_url: "http://localhost:8080/chocoland/PayHerePayment",

                        order_id: "ORD" + orderId,
                        items: document.getElementById("product-name").textContent,

                        amount: document.getElementById("total-price").textContent.replace("Rs ", ""),
                        currency: "LKR",

                        first_name: name,
                        last_name: "",
                        email: email,
                        phone: mobile,
                        address: address,
                        city: document.getElementById("city").selectedOptions[0].text,
                        country: "Sri Lanka"
                    };

                    // ----------- PAYMENT EVENTS ----------- //
                    payhere.onCompleted = function (orderId) {
                        console.log("Payment completed. OrderID:", orderId);
                        alert("✅ Payment successful!");
                    };

                    payhere.onDismissed = function () {
                        console.log("Payment dismissed");
                        alert("⚠️ Payment cancelled.");
                    };

                    payhere.onError = function (error) {
                        console.log("Error:", error);
                        alert("❌ Payment error");
                    };

                    // Start Payment UI
                    payhere.startPayment(payment);
                } else {
                    console.error("Order failed:", result.error);
                    alert("❌ Failed to place order. See console for details.");
                }

            } catch (err) {
                console.error("Fetch error:", err);
                alert("❌ Error sending order data. Check console.");
            }
        });

    } catch (error) {
        console.error("Fetch error:", error);
    }

});