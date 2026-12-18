document.addEventListener("DOMContentLoaded", async () => {

    // ----------- VARIABLES ----------- //
    let allProducts = [];
    let currentFilteredProducts = [];

    // ----------- LOAD DATA ----------- //
    try {
        const response = await fetch("http://localhost:8080/chocoland/LoadData");

        if (!response.ok)
            throw new Error("HTTP error: " + response.status);

        const data = await response.json();
        console.log("SERVER DATA:", data);

        if (!data.success) {
            console.error("❌ Backend error:", data.error);
            return;
        }

        // ----------- STORE PRODUCTS ----------- //
        allProducts = data.productList;
        currentFilteredProducts = [...allProducts];

        // ----------- CATEGORY DROPDOWN ----------- //
        const categorySelect = document.getElementById("category-select");
        categorySelect.innerHTML = "";

        const defaultOption = document.createElement("option");
        defaultOption.value = "";
        defaultOption.textContent = "Select a Category";
        categorySelect.appendChild(defaultOption);

        data.categoryList.forEach(category => {
            const option = document.createElement("option");
            option.value = category.id;
            option.textContent = category.category;
            categorySelect.appendChild(option);
        });

        // ----------- INITIAL DISPLAY ----------- //
        sortAndDisplayProducts(currentFilteredProducts);

        // ----------- SEARCH PRODUCTS ----------- //
        document.getElementById("search-button").addEventListener("click", () => {
            const searchName = document.getElementById("searchname").value.toLowerCase();
            const selectedCategoryId = categorySelect.value;
            const priceStart = parseFloat(document.getElementById("price-start").value) || 0;
            const priceEnd = parseFloat(document.getElementById("price-end").value) || Number.MAX_SAFE_INTEGER;

            // sub-functionality: filter products
            currentFilteredProducts = allProducts.filter(product => {
                const matchesName = product.name.toLowerCase().includes(searchName);
                const matchesCategory = !selectedCategoryId || product.category.id === parseInt(selectedCategoryId);
                const matchesPrice = product.price >= priceStart && product.price <= priceEnd;
                return matchesName && matchesCategory && matchesPrice;
            });

            sortAndDisplayProducts(currentFilteredProducts);
        });

        // ----------- REFRESH SEARCH ----------- //
        document.getElementById("refresh-button").addEventListener("click", () => {
            resetSearchOptions();
            currentFilteredProducts = [...allProducts];
            sortAndDisplayProducts(currentFilteredProducts);
        });

        // ----------- SORT PRODUCTS ----------- //
        document.getElementById("sortby").addEventListener("change", () => {
            sortAndDisplayProducts(currentFilteredProducts);
        });

    } catch (err) {
        console.error("❌ Fetch error:", err);
        alert("❌ Failed to load data from server");
    }

    // ----------- SORT + DISPLAY ----------- //
    function sortAndDisplayProducts(products) {
        const sortBy = document.getElementById("sortby").value;

        // sub-functionality: sort products
        const sortedProducts = [...products].sort((a, b) => {
            if (sortBy === "1")
                return a.price - b.price;
            if (sortBy === "2")
                return b.price - a.price;
            return 0;
        });

        displayProducts(sortedProducts);
    }

    // ----------- DISPLAY PRODUCTS IN CAROUSEL ----------- //
    function displayProducts(products) {
        const mainContainer = document.getElementById("category-row");
        mainContainer.innerHTML = "";

        if (products.length === 0) {
            mainContainer.innerHTML = "<p>No products found.</p>";
            return;
        }

        // sub-functionality: create single carousel container
        const row = document.createElement("div");
        row.classList.add("category-row");

        row.innerHTML = `
            <div class="carousel">
                <div class="carousel-container" id="carousel-all"></div>
                <div class="carousel-controls">
                    <button class="carousel-prev" data-carousel="all">&#10094;</button>
                    <button class="carousel-next" data-carousel="all">&#10095;</button>
                </div>
            </div>
        `;

        mainContainer.appendChild(row);
        const container = row.querySelector(".carousel-container");

        // sub-functionality: add product cards
        products.forEach(product => {
            const soldCount = product.sold || 0;

            const card = document.createElement("div");
            card.classList.add("card");

            card.innerHTML = `
                <img 
                    src="assets/products/${product.image ? product.image : 'chocoland.png'}" 
                    alt="${product.name}" 
                    onerror="this.src='assets/products/chocoland.png'" 
                    class="product-image">

                <div class="card-body">
                    <h5>${product.name}</h5>
                    <p class="category">${product.category ? product.category.category : ''}</p>
                    <p class="price"><strong>Rs. ${product.price}</strong></p>
                    <div style="display: flex; justify-content: space-between; align-items: center;">
                        <p class="stock">Stock: ${product.stock}</p>
                        <p class="sold-count">Sold: ${soldCount}</p>
                    </div>
                </div>

                <div class="card-footer">
                    <button onclick="goToProduct(${product.id})">
                        <i class="material-icons">payments</i> Buy Now
                    </button>
                </div>
            `;

            container.appendChild(card);
        });

        // sub-functionality: setup carousel navigation
        setupCarouselNavigation();
    }

    // ----------- HELPERS ----------- //
    function resetSearchOptions() {
        document.getElementById("searchname").value = "";
        document.getElementById("category-select").value = "";
        document.getElementById("price-start").value = "";
        document.getElementById("price-end").value = "";
        document.getElementById("sortby").value = "1";
    }

    function setupCarouselNavigation() {
        const container = document.querySelector(".carousel-container");
        const next = document.querySelector(".carousel-next");
        const prev = document.querySelector(".carousel-prev");

        if (!container || !next || !prev)
            return;

        let index = 0;
        const card = container.querySelector(".card");
        const cardStyle = card ? window.getComputedStyle(card) : null;
        const cardWidth = card ? card.offsetWidth + parseInt(cardStyle.marginRight || 10) : 260;

        next.onclick = () => {
            index++;
            const maxIndex = container.children.length - Math.floor(container.offsetWidth / cardWidth);
            if (index > maxIndex)
                index = maxIndex;
            container.style.transform = `translateX(-${index * cardWidth}px)`;
        };

        prev.onclick = () => {
            index = Math.max(0, index - 1);
            container.style.transform = `translateX(-${index * cardWidth}px)`;
        };
    }

});

// ----------- PRODUCT REDIRECT ----------- //
function goToProduct(productId) {
    const loggedEmail = localStorage.getItem("loggedUser");

    if (!loggedEmail) {
        // sub-functionality: save product ID before redirect
        localStorage.setItem("redirectProduct", productId);
        alert("⚠️ Please login to continue");
        window.location.href = "auth.html";
    } else {
        window.location.href = `product-detail.html?id=${productId}`;
    }
}