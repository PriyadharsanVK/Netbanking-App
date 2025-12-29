document.addEventListener("DOMContentLoaded", () => {

    requireAdmin();
    loadCounts();

    // 🔐 Role check
    if (sessionStorage.getItem("role") !== "ADMIN") {
        logout();
        return;
    }
});

function goToAccountRequests() {
    window.location.href = "account-requests.html";
}

function goToAllAccounts() {
    window.location.href = "all-accounts.html";
}

function loadCounts() {

    // Pending count
    getPendingAccountRequestsApi()
        .then(list => {
            updateBadge("pendingCount", list.length);
        })
        .catch(() => {});

    // Rejected count
    getRejectedAccountRequestsApi({ status: "REJECTED" })
        .then(list => {
            updateBadge("rejectedCount", list.length);
        })
        .catch(() => {});

    // Card requests count
    getPendingCardRequestsApi()
        .then(list => {
            updateBadge("cardRequestCount", list.length);
        })
        .catch(() => {});
}

function updateBadge(id, count) {
    const el = document.getElementById(id);
    if (!el) return;

    if (count === 0) {
        el.style.display = "none";   // 👈 hide badge
    } else {
        el.style.display = "inline-block";
        el.innerText = count;
    }
}

