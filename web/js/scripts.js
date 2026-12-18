document.addEventListener('DOMContentLoaded', () => {

    // ----------- LOAD HEADER ----------- //
    fetch('header.html')
            .then(response => {
                if (!response.ok) {
                    throw new Error(`HTTP error! status: ${response.status}`);
                }
                return response.text();
            })
            .then(data => {
                const headerPlaceholder = document.getElementById('header-placeholder');
                if (headerPlaceholder) {
                    headerPlaceholder.innerHTML = data;

                    // ----------- LOAD LOGGED-IN EMAIL ----------- //
                    const userSpan = document.getElementById('userLOggedMail');
                    const loggedEmail = localStorage.getItem('loggedUser');

                    if (userSpan) {
                        if (loggedEmail) {
                            userSpan.textContent = loggedEmail;

                            // ----------- ROLE-BASED LINKS ----------- //
                            const profileLink = document.querySelector('.nav-profile');
                            const adminLink = document.querySelector('.nav-admin');

                            // hide both first
                            if (profileLink)
                                profileLink.style.display = 'none';
                            if (adminLink)
                                adminLink.style.display = 'none';

                            // show according to role
                            if (loggedEmail === "contact.bigmate@gmail.com") {
                                // admin user
                                if (adminLink)
                                    adminLink.style.display = 'block';
                            } else {
                                // normal user
                                if (profileLink)
                                    profileLink.style.display = 'block';
                            }

                        } else {
                            // not logged in
                            userSpan.textContent = 'mail';
                        }
                    }
                }
            })
            .catch(error => {
                console.error('❌ Error loading header:', error);
            });

    // ----------- LOAD FOOTER ----------- //
    fetch('footer.html')
            .then(response => {
                if (!response.ok) {
                    throw new Error(`HTTP error! status: ${response.status}`);
                }
                return response.text();
            })
            .then(data => {
                const footerPlaceholder = document.getElementById('footer-placeholder');
                if (footerPlaceholder) {
                    footerPlaceholder.innerHTML = data;
                }
            })
            .catch(error => {
                console.error('❌ Error loading footer:', error);
            });

});