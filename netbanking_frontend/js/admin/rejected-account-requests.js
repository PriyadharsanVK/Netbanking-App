let currentPage = 0;
const pageSize = 5;
let lastFilters = {};

document.addEventListener("DOMContentLoaded", () => {
    requireAdmin();
    loadRejectedRequests();
});

function loadRejectedRequests(filters = lastFilters) {
    lastFilters = filters;

    getRejectedAccountRequestsApi({
        ...filters,
        page: currentPage,
        size: pageSize
    })
        .then(response => {
            const data = response;   // backend returns array

            if (data.length === 0 && currentPage > 0) {
                currentPage--;
                loadRejectedRequests();
                return;
            }

            renderRequests(data);

            renderPagination(
                document.getElementById("pagination"),
                data.length,         // totalItems
                pageSize,
                currentPage,
                page => {
                    currentPage = page;
                    loadRejectedRequests();
                }
            );
        })

        .catch(err => {
            console.error(err);

            const container = document.getElementById("requests");
            if (container.children.length === 0) {
                showToast("Failed to load rejected requests", "error");
            }
        });
}

function applyFilters() {
    currentPage = 0;

    loadRejectedRequests({
        search: document.getElementById("search").value.trim() || null,
        accountType: document.getElementById("accountType").value || null,
        order: document.getElementById("sort").value || "desc"
    });

}

function renderRequests(requests) {
    const container = document.getElementById("requests");
    container.innerHTML = "";

    if (!requests || requests.length === 0) {
        container.innerHTML = "<p>No rejected requests found</p>";
        const p = document.getElementById("pagination");
        if (p) p.innerHTML = "";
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
            <p style="color:red"><b>Status:</b> REJECTED</p>
            <hr>
        `;
        container.appendChild(div);
    });
}

function formatDate(d) {
    if (Array.isArray(d)) {
        return `${d[2]}/${d[1]}/${d[0]}`;
    }
    return d;
}

function goBack() {
    window.location.href = "account-requests.html";
}
