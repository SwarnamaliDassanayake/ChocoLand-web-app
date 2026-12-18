document.addEventListener('DOMContentLoaded', () => {

    // ----------- LOAD FOOTER ----------- //
    fetch('footer.html')
            .then(res => res.text())
            .then(data => {
                const footer = document.getElementById('footer-placeholder');
                if (footer)
                    footer.innerHTML = data;
            })
            .catch(err => console.error("❌ Failed to load footer:", err));

    // ----------- REGISTER FORM ----------- //
    const registerForm = document.getElementById("register");

    if (registerForm) {
        registerForm.addEventListener("submit", async (e) => {
            e.preventDefault();

            // sub-functionality: collect form data
            const name = document.getElementById("reg-name").value.trim();
            const mail = document.getElementById("reg-mail").value.trim();
            const mobile = document.getElementById("reg-mobile").value.trim();
            const password = generateRandomPassword();

            try {
                // sub-functionality: send registration request
                const res = await fetch('SaveUser', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify({name, mail, mobile, password})
                });
                const data = await res.json();

                if (data.success) {
                    alert("✅ Registration successful! Please check your email for the password.");
                    console.log("✅ User registered:", mail);
                    switchAuth("login");
                } else {
                    alert("⚠️ Already registered. Please login.");
                    console.log("❌ User already registered:", mail);
                    switchAuth("login");
                }
            } catch (err) {
                console.error("❌ Registration error:", err);
                alert("❌ Registration failed due to network or server error.");
            }
        });
    } else {
        console.log("❌ Register form not found");
    }

    // ----------- LOGIN FORM ----------- //
    const loginBtn = document.getElementById("login-btn");

    if (loginBtn) {
        loginBtn.addEventListener("click", async (e) => {
            e.preventDefault();

            // sub-functionality: collect login data
            const email = document.getElementById("login-mail").value.trim();
            const password = document.getElementById("login-password").value.trim();

            try {
                // sub-functionality: send login request
                const res = await fetch('LoginUser', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify({mail: email, password})
                });
                const data = await res.json();

                if (data.success) {
                    localStorage.setItem('loggedUser', email);
                    console.log("✅ User logged in:", email);

                    // sub-functionality: redirect if coming from product page
                    const productId = localStorage.getItem("redirectProduct");
                    if (productId) {
                        localStorage.removeItem("redirectProduct");
                        window.location.href = `product-detail.html?id=${productId}`;
                    } else {
                        window.location.href = "index.html";
                    }

                } else {
                    alert("❌ Invalid Password");
                    console.log("❌ Invalid login attempt for:", email);
                }
            } catch (err) {
                console.error("❌ Login error:", err);
                alert("❌ Server error");
            }
        });
    }

    // ----------- GENERATE RANDOM PASSWORD ----------- //
    function generateRandomPassword() {
        const upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        const lower = "abcdefghijklmnopqrstuvwxyz";
        const numbers = "0123456789";
        const symbols = "@#$&-";
        const allChars = upper + lower + numbers + symbols;

        const length = Math.floor(Math.random() * 4) + 5; // 5-8 chars
        let password = "";
        password += upper.charAt(Math.floor(Math.random() * upper.length));
        password += lower.charAt(Math.floor(Math.random() * lower.length));
        password += numbers.charAt(Math.floor(Math.random() * numbers.length));
        password += symbols.charAt(Math.floor(Math.random() * symbols.length));

        for (let i = password.length; i < length; i++) {
            password += allChars.charAt(Math.floor(Math.random() * allChars.length));
        }

        // shuffle password
        return password.split('').sort(() => 0.5 - Math.random()).join('');
    }

});