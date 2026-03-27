/* PAYMENT FUNCTION */
function startPayment() {

    let amount = document.getElementById("amount").value;

    if (!amount || amount <= 0) {
        alert("Enter valid amount");
        return;
    }

    fetch(`http://localhost:8080/payment/create-order?amount=${amount}`)
        .then(res => {
            if (!res.ok) {
                return res.text().then(err => { throw new Error(err); });
            }
            return res.json();
        })
        .then(data => {

            var options = {
                "key": "rzp_test_YOURKEY",
                "amount": data.amount * 100,
                "currency": "INR",
                "name": "PaySecure",
                "description": "Secure Payment",
                "order_id": data.orderId,

                handler: function (response) {

                    fetch("http://localhost:8080/payment/verify", {
                        method: "POST",
                        headers: {
                            "Content-Type": "application/x-www-form-urlencoded"
                        },
                        body: `orderId=${response.razorpay_order_id}&paymentId=${response.razorpay_payment_id}&signature=${response.razorpay_signature}`
                    })
                        .then(() => {
                            alert("✅ Payment Successful");
                        });
                }
            };

            new Razorpay(options).open();
        })
        .catch(err => {
            alert(err.message);
        });
}

/* NAVIGATION */
function showDashboard() {
    document.getElementById("paymentSection").classList.add("hidden");
    document.getElementById("dashboardSection").classList.remove("hidden");
    loadTransactions();
}

function showPayment() {
    document.getElementById("dashboardSection").classList.add("hidden");
    document.getElementById("paymentSection").classList.remove("hidden");
}

/* DASHBOARD */
function loadTransactions() {

    fetch("http://localhost:8080/payment/all")
        .then(res => res.json())
        .then(data => {

            let table = document.getElementById("table");

            table.innerHTML = `
                <tr>
                    <th>Order ID</th>
                    <th>Amount</th>
                    <th>Status</th>
                    <th>Suspicious</th>
                    <th>Time</th>
                </tr>
            `;

            data.forEach(txn => {

                let statusClass = txn.status.toLowerCase();
                let suspicious = txn.suspicious ? "⚠️ Suspicious" : "✔ Safe";

                let date = new Date(txn.createdAt);
                let formattedTime = date.toLocaleString();

                table.innerHTML += `
                    <tr>
                        <td>${txn.orderId}</td>
                        <td>${txn.amount}</td>
                        <td class="${statusClass}">${txn.status}</td>
                        <td>${suspicious}</td>
                        <td>${formattedTime}</td>
                    </tr>
                `;
            });
        });
}