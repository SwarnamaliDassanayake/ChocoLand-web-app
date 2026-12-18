document.addEventListener("DOMContentLoaded", async () => {

    // ----------- LOAD PRODUCT DATA ----------- //
    const urlParams = new URLSearchParams(window.location.search);
    const productId = urlParams.get("id");

    if (!productId) {
        console.error("No product ID found in URL");
        return;
    }

    try {
        const response = await fetch(`http://localhost:8080/chocoland/LoadProduct?id=${productId}`);
        const result = await response.json();
        console.log("Product result:", result);

        if (result.success) {
            const product = result.data;

            // ----------- DISPLAY PRODUCT INFO ----------- //
            document.querySelector(".product-id").textContent = product.id;

            function safeText(value, defaultText = "Not available") {
                return value != null && value !== "" ? value : defaultText;
            }

            // Name and category
            document.querySelector(".name").textContent = safeText(product.name);
            document.querySelector(".category").textContent = "(" + safeText(product.category) + ")";

            // Other fields
            document.querySelector(".description").textContent = product.description != null ? product.description : "Not available";
            document.querySelector(".price").textContent = product.price >= 1 ? "Rs. " + product.price : "Price: Not available";
            document.querySelector(".weight").textContent = product.weight >= 1 ? "Weight: " + product.weight + " g" : " ";
            document.querySelector(".availability").textContent = product.stock >= 1 ? "In Stock: " + product.stock : "Out of stock";
            document.querySelector(".soldItems").textContent = product.sold >= 1 ? "Sold: " + product.sold : "Sold: Not available";
            document.querySelector(".ingredients").textContent = safeText(product.ingredients);
            document.querySelector(".source").textContent = product.source != null ? "Made In " + product.source : "Not available";
            document.querySelector(".warehouse").textContent = safeText(product.warehouse);

            // ----------- UPDATE MAIN PRODUCT IMAGE ----------- //
            const mainImage = document.getElementById("mainProductImage");
            if (mainImage) {
                mainImage.src = "assets/products/" + (product.image ? product.image : "chocoland.png");
                mainImage.alt = product.name ? product.name : "Chocolate Product";
                mainImage.onerror = function () {
                    this.src = "assets/products/chocoland.png";
                };
            }

            // ----------- BUTTON VISIBILITY ----------- //
            const buyButton = document.getElementById("buyButton");
            const watchButton = document.getElementById("watchButton");
            const cartButton = document.getElementById("cartButton");

            if (product.stock >= 1) {
                if (buyButton)
                    buyButton.style.display = "inline-block";
                if (cartButton)
                    cartButton.style.display = "inline-block";
                if (watchButton)
                    watchButton.style.display = "none";
            } else {
                if (buyButton)
                    buyButton.style.display = "none";
                if (cartButton)
                    cartButton.style.display = "none";
                if (watchButton)
                    watchButton.style.display = "inline-block";
            }

            // ----------- LOAD NUTRITIONAL DATA ----------- //
            const tableBody = document.getElementById("nutrition-table");
            tableBody.innerHTML = "";

            const nutritionData = product.nutritionalList.filter(n => n.product_id == product.id);

            if (nutritionData.length > 0) {
                nutritionData.forEach(n => {
                    const row = document.createElement("tr");
                    const nameCell = document.createElement("td");
                    nameCell.textContent = n.nutritional_name + " :";
                    const weightCell = document.createElement("td");
                    weightCell.textContent = n.weight != null ? n.weight + "g" : "0g";
                    row.appendChild(nameCell);
                    row.appendChild(weightCell);
                    tableBody.appendChild(row);
                });
            } else {
                const row = document.createElement("tr");
                const cell = document.createElement("td");
                cell.setAttribute("colspan", 2);
                cell.textContent = "No nutritionals";
                row.appendChild(cell);
                tableBody.appendChild(row);
            }

            // ----------- LOAD REVIEW COUNTS ----------- //
            const happyCount = product.happyCount || 0;
            const naturalCount = product.naturalCount || 0;
            const sadCount = product.sadCount || 0;

            document.getElementById("happy-count").textContent = happyCount;
            document.getElementById("natural-count").textContent = naturalCount;
            document.getElementById("sad-count").textContent = sadCount;

            // ----------- LOAD REVIEW LIST ----------- //
            const reviewContainer = document.querySelector(".review-list");
            reviewContainer.innerHTML = "";

            if (product.reviewList && product.reviewList.length > 0) {
                product.reviewList.forEach(review => {
                    const reviewDiv = document.createElement("div");
                    reviewDiv.classList.add("review");

                    // Map status to icon
                    let statusIcon = "";
                    let statusClass = "";
                    if (review.status == 1) {
                        statusIcon = "😊";
                        statusClass = "happy";
                    } else if (review.status == 2) {
                        statusIcon = "😐";
                        statusClass = "natural";
                    } else if (review.status == 3) {
                        statusIcon = "😢";
                        statusClass = "sad";
                    } else {
                        statusIcon = "❓";
                    }

                    reviewDiv.innerHTML = `
                        <div class="reviewer">
                            <span class="customer">${review.customer || "Anonymous"}</span>
                            <span class="status ${statusClass}">${statusIcon}</span>
                        </div>
                        <p class="review-text">${review.note}</p>
                    `;
                    reviewContainer.appendChild(reviewDiv);
                });
            } else {
                reviewContainer.innerHTML = "<p>No reviews yet.</p>";
            }

            // ----------- WATCH BUTTON FUNCTION ----------- //
            if (watchButton) {
                watchButton.addEventListener("click", async function () {
                    const userElement = document.getElementById("userLOggedMail");
                    let userEmail = "";
                    if (userElement && userElement.textContent.trim() !== "") {
                        userEmail = userElement.textContent.trim();
                    } else {
                        console.error("User email not found!");
                        alert("❌ Please login first!");
                        return;
                    }

                    try {
                        const response = await fetch("http://localhost:8080/chocoland/AddWatch", {
                            method: "POST",
                            headers: {"Content-Type": "application/json"},
                            body: JSON.stringify({productId, userEmail})
                        });
                        const result = await response.json();
                        if (result.success)
                            alert("✅ Product added to Watch list!");
                        else {
                            console.error("Failed to add watch:", result.error);
                            alert("❌ Failed to add product.");
                        }
                    } catch (err) {
                        console.error("Fetch error:", err);
                        alert("❌ Error sending data.");
                    }
                });
            }

            // ----------- CART BUTTON FUNCTION ----------- //
            if (cartButton) {
                cartButton.addEventListener("click", async function () {

                    const userElement = document.getElementById("userLOggedMail");
                    let userEmail = "";

                    if (userElement && userElement.textContent.trim() !== "") {
                        userEmail = userElement.textContent.trim();
                    } else {
                        alert("❌ Please login first!");
                        return;
                    }

                    try {
                        const response = await fetch("http://localhost:8080/chocoland/AddCart", {
                            method: "POST",
                            headers: {"Content-Type": "application/json"},
                            body: JSON.stringify({
                                productId: productId,
                                userEmail: userEmail,
                                quantity: 1
                            })
                        });

                        const result = await response.json();

                        // HANDLE RESPONSES
                        if (result.updated) {
                            alert("🔄 Cart updated!");
                        } else if (result.added) {
                            alert("✅ Product added to Cart!");
                        } else if (result.success) {
                            alert("✅ Cart updated!");
                        } else {
                            console.error("Backend error:", result.error);
                            alert("❌ Failed to add product.");
                        }

                    } catch (err) {
                        console.error("❌ Fetch error:", err);
                        alert("❌ Server connection error.");
                    }
                });
            }

        } else {
            console.error("Backend error:", result.error);
        }

    } catch (error) {
        console.error("Fetch error:", error);
    }
});