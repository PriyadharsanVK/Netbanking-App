let currentPage = 0;
const pageSize = 10;
let lastFilters = {};

document.addEventListener("DOMContentLoaded", () => {

    requireLogin();

    const accountId = sessionStorage.getItem("accountId");
    const userId = sessionStorage.getItem("userId");

    if (!accountId || !userId) {
        window.location.href = "account-select.html";
        return;
    }

    loadTransactions();
});

function loadTransactions(filters = lastFilters) {

    lastFilters = filters;

    const accountId = sessionStorage.getItem("accountId");
    const userId = sessionStorage.getItem("userId");

    getTransactionsApi({
        userId,
        accountId,
        page: currentPage,
        size: pageSize,
        ...filters
    })
        .then(list => {
            renderTransactions(list);
            renderSimplePagination(list.length);
        })
        .catch(() => {
            document.getElementById("message").innerText =
                "Failed to load transactions";
                showToast("Failed to load transactions", "error");
        });
}


function applyFilters() {
    currentPage = 0;

    const filters = {};

    const type = document.getElementById("typeFilter").value;
    const order = document.getElementById("orderFilter").value;

    if (type) filters.type = type;
    if (order) filters.order = order;

    loadTransactions(filters);
}

function renderTransactions(list) {

    const tbody = document.getElementById("transactionsBody");
    tbody.innerHTML = "";

    if (!list || list.length === 0) {
        tbody.innerHTML =
            "<tr><td colspan='5'>No transactions found</td></tr>";
        return;
    }

    list.forEach(tx => {
        const tr = document.createElement("tr");

        tr.innerHTML = `
            <td>${formatDate(tx.date)}</td>
            <td>${tx.type}</td>
            <td>₹ ${tx.amount}</td>
            <td>₹ ${tx.balanceAfter}</td>
            <td>${tx.description}</td>
        `;

        tbody.appendChild(tr);
    });
}

/* ---------- SIMPLE PAGINATION ---------- */

function renderSimplePagination(listSize) {

    const pagination = document.getElementById("pagination");
    pagination.innerHTML = "";

    // If results < pageSize → no next page
    const hasNext = listSize === pageSize;

    const prevBtn = document.createElement("button");
    prevBtn.innerText = "Prev";
    prevBtn.disabled = currentPage === 0;

    prevBtn.onclick = () => {
        currentPage--;
        loadTransactions();
    };

    pagination.appendChild(prevBtn);

    /* ---- Page Number ---- */
    const pageInfo = document.createElement("span");
    pageInfo.className = "page-info";
    pageInfo.innerText = `Page ${currentPage + 1}`;

    pagination.appendChild(pageInfo);

    const nextBtn = document.createElement("button");
    nextBtn.innerText = "Next";
    nextBtn.disabled = !hasNext;

    nextBtn.onclick = () => {
        currentPage++;
        loadTransactions();
    };

    pagination.appendChild(nextBtn);
}

function formatDate(d) {
    if (Array.isArray(d)) {
        return `${d[2]}/${d[1]}/${d[0]}`;
    }
    return d;
}

function goBack() {
    window.location.href = "user-dashboard.html";
}
