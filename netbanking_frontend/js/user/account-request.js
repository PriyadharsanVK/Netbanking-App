document.addEventListener("DOMContentLoaded", () => {

    requireLogin();

    const emailInput = document.getElementById("email");
    if (emailInput) {
        emailInput.value = sessionStorage.getItem("email");
    }

    document
        .getElementById("accountRequestForm")
        .addEventListener("submit", submitRequest);
});

function submitRequest(e) {
    e.preventDefault();

    const request = {
        userId: sessionStorage.getItem("userId"),
        fullName: document.getElementById("fullName").value,
        phone: document.getElementById("phone").value,
        email: document.getElementById("email").value,
        accountType: document.getElementById("accountType").value
    };

    submitAccountRequestApi(request)
        .then(() => {
            const msg = document.getElementById("message");
            msg.style.color = "green";
            showToast("Account request submitted successfully", "success");
        })
        .catch(err => {
            const msg = document.getElementById("message");
            msg.style.color = "red";
            showToast(err.message, "error");
        });
}
