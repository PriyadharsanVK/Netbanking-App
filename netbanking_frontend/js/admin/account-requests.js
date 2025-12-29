let currentPage = 0;
const pageSize = 5;
let lastFilters = {};

document.addEventListener("DOMContentLoaded", () => {
    requireAdmin();
    loadRequests();
    loadCounts();
});

function loadRequests(filters = lastFilters) {
    lastFilters = filters;

    getPendingAccountRequestsApi({
        ...filters,
        page: currentPage,
        size: pageSize
    })
        .then(response => {
            if (!Array.isArray(response)) {
                throw new Error("Invalid pending requests response");
            }

            if (response.length === 0 && currentPage > 0) {
                currentPage--;
                loadRequests();
                return;
            }

            renderRequests(response);

            renderPagination(
                document.getElementById("pagination"),
                response.length,       // totalItems
                pageSize,
                currentPage,
                page => {
                    currentPage = page;
                    loadRequests();
                }
            );
        })
        .catch(err => {
            console.error(err);
            showMessage("Failed to load pending requests", "red");
        });
}

function applyFilters() {
    currentPage = 0;

    loadRequests({
        search: document.getElementById("search")?.value.trim() || null,
        accountType: document.getElementById("accountType")?.value || null,
        order: document.getElementById("sort")?.value || "desc"
    });
}

function renderRequests(requests) {
    const container = document.getElementById("requests");
    container.innerHTML = "";

    if (requests.length === 0) {
        container.innerHTML = "<p>No pending requests found</p>";
        document.getElementById("pagination").innerHTML = "";
        return;
    }

    requests.forEach(r => {
        const div = document.createElement("div");
        div.className = "card";
        div.innerHTML = `
            <p><b>Name:</b> ${r.fullName}</p>
            <p><b>Email:</b> ${r.email}</p>
            <p><b>Phone:</b> ${r.phone}</p>
            <p><b>Account Type:</b> ${r.accountType}</p>
            <p><b>Applied At:</b> ${formatDate(r.appliedAt)}</p>

            <button onclick="approveRequest(${r.applicationId})">Approve</button>
            <button onclick="rejectRequest(${r.applicationId})">Reject</button>
            <hr>
        `;
        container.appendChild(div);
    });
}
function approveRequest(id) {
    decideAccountRequestApi(id, true)
        .then(() => {
            showMessage("Request approved", "green");
            reloadWithPageCorrection();
            loadCounts();
        })
        .catch(err => showMessage(err.message, "red"));
}

function rejectRequest(id) {
    decideAccountRequestApi(id, false)
        .then(() => {
            showMessage("Request rejected", "orange");
            reloadWithPageCorrection();
            loadCounts();
        })
        .catch(err => showMessage(err.message, "red"));
}

function reloadWithPageCorrection() {

    getPendingAccountRequestsApi({
        ...lastFilters,
        page: currentPage,
        size: pageSize
    })
        .then(list => {

            // if page is empty and not first page → go back
            if (list.length === 0 && currentPage > 0) {
                currentPage--;
            }

            loadRequests();
        })
        .catch(() => loadRequests());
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

function showMessage(msg, color) {
    const m = document.getElementById("message");
    m.style.color = color;
    showToast(msg, color === "green" ? "success" : "error");
}

function formatDate(d) {
    if (Array.isArray(d)) {
        return `${d[2]}/${d[1]}/${d[0]}`;
    }
    return d;
}

function goBack() {
    window.location.href = "admin-dashboard.html";
}

function goToRejected() {
    window.location.href = "rejected-account-requests.html";
}