document.addEventListener("DOMContentLoaded", async () => {

    // ----------- UPDATE USER INFO IN HEADER ----------- //
    async function updateUserHeader() {
        try {
            // sub-functionality: check session from backend
            const response = await fetch("CheckSession");
            if (!response.ok)
                throw new Error("HTTP error: " + response.status);

            const data = await response.json();

            const userSpan = document.getElementById("user");
            if (!userSpan)
                return;

            if (data.loggedIn) {
                // sub-functionality: display logged-in user email
                userSpan.textContent = data.mail;
                userSpan.style.display = "inline";
                console.log("✅ User logged in:", data.mail);
            } else {
                // sub-functionality: hide user info if not logged in
                userSpan.style.display = "none";
                console.log("❌ No user session found");
            }
        } catch (err) {
            console.error("❌ Failed to update user header:", err);
        }
    }

    // sub-functionality: run header update on page load
    updateUserHeader();

});