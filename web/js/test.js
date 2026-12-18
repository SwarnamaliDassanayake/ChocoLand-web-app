// =========================
// ✅ PAYHERE PAYMENT INTEGRATION
// =========================
try {
    const payHereResponse = await fetch("http://localhost:8080/chocoland/PayHerePayment", {
        method: "POST",
        headers: {"Content-Type": "application/x-www-form-urlencoded"},
        body: new URLSearchParams({
            orderId: orderId,
            amount: parseFloat(totalPrice.replace("Rs", "").trim()).toFixed(2),
            firstName: name.split(" ")[0],
            lastName: name.split(" ")[1] || "",
            email: email,
            phone: mobile,
            address: address,
            city: city
        })
    });

} catch (err) {
    console.error("PayHere fetch error:", err);
    alert("❌ Error initializing PayHere payment. Check console.");
}
