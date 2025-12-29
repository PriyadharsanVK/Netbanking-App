let selectedAccountId = null;

/* ---------- PAGINATION STATE ---------- */
let currentPage = 0;
const pageSize = 10;
let lastFilters = {};

/* ---------- INIT ---------- */

document.addEventListener("DOMContentLoaded", () => {
    requireAdmin();
    loadAllAccounts();
});

/* ================= LOAD & RENDER ================= */

function loadAllAccounts() {

    getAllAccountsAdminFilteredApi({
        ...lastFilters,
        page: currentPage,
        size: pageSize
    })
        .then(accounts => {
            console.log("RENDERING:", accounts);
            renderAccounts(accounts);
            renderPagination(accounts.length);
        })
        .catch(err => {
            console.error(err);
            showMessage("Failed to load accounts", true);
        });
}

function renderAccounts(accounts) {

    const tbody = document.getElementById("accountsTableBody");
    tbody.innerHTML = "";

    if (!accounts || accounts.length === 0) {
        tbody.innerHTML =
            "<tr><td colspan='6'>No accounts found</td></tr>";
        return;
    }

    accounts.forEach(acc => {

        const tr = document.createElement("tr");

        tr.innerHTML = `
            <td>${acc.accountNumber}</td>
            <td>${acc.email || "-"}</td>
            <td>${acc.accountType}</td>
            <td>₹ ${acc.balance}</td>
            <td>${acc.status}</td>
            <td>${renderActions(acc)}</td>
        `;

        tbody.appendChild(tr);
    });
}

/* ================= FILTERS ================= */

function applyFilters() {
    currentPage = 0;

    const searchEl = document.getElementById("search");
    const accountTypeEl = document.getElementById("accountType");
    const statusEl = document.getElementById("status");

    lastFilters = {
        search: searchEl && searchEl.value.trim() !== ""
            ? searchEl.value.trim()
            : null,

        accountType: accountTypeEl && accountTypeEl.value !== ""
            ? accountTypeEl.value
            : null,

        status: statusEl && statusEl.value !== ""
            ? statusEl.value
            : null
    };

    loadAllAccounts();
}

/* ================= PAGINATION ================= */

function renderPagination(listSize) {

    const container = document.getElementById("pagination");
    if (!container) return;

    container.innerHTML = "";

    const hasNext = listSize === pageSize;

    /* ---- PREV ---- */
    const prevBtn = document.createElement("button");
    prevBtn.innerText = "Prev";
    prevBtn.disabled = currentPage === 0;

    prevBtn.onclick = () => {
        currentPage--;
        loadAllAccounts();
    };

    container.appendChild(prevBtn);

    /* ---- PAGE INFO ---- */
    const pageInfo = document.createElement("span");
    pageInfo.className = "page-info";
    pageInfo.innerText = `Page ${currentPage + 1}`;
    container.appendChild(pageInfo);

    /* ---- NEXT ---- */
    const nextBtn = document.createElement("button");
    nextBtn.innerText = "Next";
    nextBtn.disabled = !hasNext;

    nextBtn.onclick = () => {
        currentPage++;
        loadAllAccounts();
    };

    container.appendChild(nextBtn);
}

/* ================= ACTION BUTTONS ================= */

function renderActions(acc) {

    let actions = `
        <button onclick="openCreditModal(
            ${acc.accountId},
            '${acc.accountNumber}'
        )">Credit</button>
    `;

    if (acc.status === "ACTIVE") {
        actions += `
            <button class="secondary"
                onclick="changeStatus(${acc.accountId}, 'FROZEN')">
                Freeze
            </button>
            <button class="danger"
                onclick="changeStatus(${acc.accountId}, 'CLOSED')">
                Close
            </button>
        `;
    }

    if (acc.status === "FROZEN") {
        actions += `
            <button
                onclick="changeStatus(${acc.accountId}, 'ACTIVE')">
                Unfreeze
            </button>
            <button class="danger"
                onclick="changeStatus(${acc.accountId}, 'CLOSED')">
                Close
            </button>
        `;
    }

    return actions;
}

/* ================= STATUS UPDATE ================= */

function changeStatus(accountId, status) {

    if (!confirm(`Are you sure you want to ${status.toLowerCase()} this account?`)) {
        return;
    }

    updateAccountStatusApi(accountId, status)
        .then(() => {
            showToast(`Account ${status.toLowerCase()} successfully`, "success");
            loadAllAccounts();
        })
        .catch(err => {
            showToast(err.message || "Action failed", "error");
        });
}

/* ================= ADMIN CREDIT ================= */

function openCreditModal(accountId, accountNumber) {

    selectedAccountId = accountId;

    document.getElementById("creditAccountInfo")
        .innerText = `Account: ${accountNumber}`;

    document.getElementById("creditAmount").value = "";
    document.getElementById("creditMessage").innerText = "";

    document.getElementById("creditModal")
        .classList.remove("hidden");
}

function closeCreditModal() {
    selectedAccountId = null;
    document.getElementById("creditModal")
        .classList.add("hidden");
}

function submitAdminCredit() {

    const amount =
        Number(document.getElementById("creditAmount").value);

    if (!amount || amount <= 0) {
        showToast("Enter a valid amount", "error");
        return;
    }

    adminCreditAccountApi({
        accountId: selectedAccountId,
        amount: amount
    })
        .then(() => {
            showToast("Amount credited successfully", "success");
            loadAllAccounts();
            setTimeout(closeCreditModal, 600);
        })
        .catch(err => {
            showToast(err.message || "Credit failed", "error");
        });
}

/* ================= HELPERS ================= */

function showMessage(msg, isError) {
    const el = document.getElementById("message");
    el.style.color = isError ? "red" : "green";
    el.innerText = msg;
}
