let currentPage = 0;
const pageSize = 5;
let allRejected = [];
let lastFilters = {};

document.addEventListener("DOMContentLoaded", () => {
    requireAdmin();
    loadRejectedCards();
});

/* ================= LOAD ================= */

function loadRejectedCards(filters = lastFilters) {
    lastFilters = filters;

    getRejectedCardRequestsApi()
        .then(cards => {
            allRejected = (Array.isArray(cards) ? cards : [])
            currentPage = 0; // reset on reload
            applyClientFilters();
        })
        .catch(() =>
            showToast("Failed to load rejected cards", "error")
        );
}

/* ================= FILTER ================= */

function applyFilters() {
    currentPage = 0;
    applyClientFilters();
}

function applyClientFilters() {
    let list = [...allRejected];

    const search = document.getElementById("search")?.value.toLowerCase();
    const cardType = document.getElementById("cardType")?.value;

    if (search) {
        list = list.filter(c =>
            String(c.accountId).includes(search) ||
            c.cardType.toLowerCase().includes(search)
        );
    }

    if (cardType) {
        list = list.filter(c => c.cardType === cardType);
    }

    render(list);
}

/* ================= RENDER ================= */

function render(list) {
    renderRequests(list);
    renderPagination(list.length);
}

function renderRequests(list) {
    const container = document.getElementById("cardRequests");
    container.innerHTML = "";

    if (list.length === 0) {
        container.innerHTML = "<p>No rejected card requests</p>";
        document.getElementById("pagination").innerHTML = "";
        return;
    }

    const start = currentPage * pageSize;
    const pageItems = list.slice(start, start + pageSize);

    pageItems.forEach(c => {
        const div = document.createElement("div");
        div.className = "card request-card rejected";

        div.innerHTML = `
            <p><b>Account ID:</b> ${c.accountId}</p>
            <p><b>Card Type:</b> ${c.cardType}</p>
            <p><b>Card No:</b> ${maskCardNumber(c.cardNumber)}</p>
            <p><b>Status:</b> REJECTED</p>
            <p><b>Requested:</b> ${formatDate(c.createdAt)}</p>
        `;

        container.appendChild(div);
    });
}

/* ================= PAGINATION ================= */

function reloadCurrentPage() {
    applyClientFilters();
}

function renderPagination(listSize) {
    const container = document.getElementById("pagination");
    container.innerHTML = "";

    const hasNext = listSize > (currentPage + 1) * pageSize;

    const prev = document.createElement("button");
    prev.innerText = "Prev";
    prev.disabled = currentPage === 0;
    prev.onclick = () => {
        currentPage--;
        reloadCurrentPage();
    };
    container.appendChild(prev);

    const info = document.createElement("span");
    info.className = "page-info";
    info.innerText = `Page ${currentPage + 1}`;
    container.appendChild(info);

    const next = document.createElement("button");
    next.innerText = "Next";
    next.disabled = !hasNext;
    next.onclick = () => {
        currentPage++;
        reloadCurrentPage();
    };
    container.appendChild(next);
}

/* ================= HELPERS ================= */

function formatDate(d) {
    if (Array.isArray(d)) {
        return `${d[2]}/${d[1]}/${d[0]}`;
    }
    return d;
}

function maskCardNumber(num) {
    if (!num) return "Not issued";
    return "XXXX-XXXX-XXXX-" + num.slice(-4);
}

function goBack() {
    window.location.href = "admin-card-requests.html";
}