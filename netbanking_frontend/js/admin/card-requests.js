let currentPage = 0;
const pageSize = 5;
let allRequests = [];

document.addEventListener("DOMContentLoaded", () => {
    requireAdmin();
    loadCardRequests();
});

/* ================= LOAD ================= */

function loadCardRequests() {
    getPendingCardRequestsApi()
        .then(cards => {
            allRequests = Array.isArray(cards) ? cards : [];
            currentPage = 0; // ✅ reset on reload
            render();
        })
        .catch(() => showMessage("Failed to load card requests", true));
}

/* ================= RENDER ================= */

function render() {
    renderCount();
    renderRequests();
    renderPagination();
}

function renderCount() {
    const h2 = document.querySelector("h2");
    if (!h2) return;

    h2.innerText = `Pending Card Requests (${allRequests.length})`;
}

function renderRequests() {
    const container = document.getElementById("cardRequests");
    if (!container) return;

    container.innerHTML = "";

    if (allRequests.length === 0) {
        container.innerHTML = "<p>No pending card requests</p>";
        return;
    }

    const totalPages = Math.ceil(allRequests.length / pageSize);

    // ✅ Clamp page index
    if (currentPage >= totalPages) {
        currentPage = totalPages - 1;
    }
    if (currentPage < 0) currentPage = 0;

    const start = currentPage * pageSize;
    const pageItems = allRequests.slice(start, start + pageSize);

    pageItems.forEach(c => {
        const div = document.createElement("div");
        div.className = "card request-card";

        div.innerHTML = `
            <p><b>Account ID:</b> ${c.accountId}</p>
            <p><b>Card Type:</b> ${c.cardType}</p>
            <p><b>Card No:</b> ${maskCardNumber(c.cardNumber)}</p>
            <p><b>Requested:</b> ${formatDate(c.createdAt)}</p>

            <div class="actions">
                <button onclick="decide(${c.cardId}, true)">Approve</button>
                <button class="danger"
                        onclick="decide(${c.cardId}, false)">
                    Reject
                </button>
            </div>
        `;

        container.appendChild(div);
    });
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
        if (currentPage > 0) {
            currentPage--;
            reloadCurrentPage();
        }
    };
    container.appendChild(prevBtn);

    /* ---- PAGE INFO (CENTER) ---- */
    const pageInfo = document.createElement("span");
    pageInfo.className = "page-info";
    pageInfo.innerText = `Page ${currentPage + 1}`;
    container.appendChild(pageInfo);

    /* ---- NEXT ---- */
    const nextBtn = document.createElement("button");
    nextBtn.innerText = "Next";
    nextBtn.disabled = !hasNext;
    nextBtn.onclick = () => {
        if (hasNext) {
            currentPage++;
            reloadCurrentPage();
        }
    };
    container.appendChild(nextBtn);
}
function reloadCurrentPage() {
    renderRequests();
    renderPagination();
}

/* ================= DECISION ================= */

function decide(cardId, approve) {
    decideCardRequestApi(cardId, approve)
        .then(() => {
            showToast(
                approve ? "Card approved" : "Card rejected",
                approve ? "success" : "error"
            );
            loadCardRequests(); // ✅ reload + reset page
        })
        .catch(err => showToast(err.message, "error"));
}

/* ================= HELPERS ================= */

function showMessage(msg, isError) {
    const el = document.getElementById("message");
    if (!el) return;
    el.style.color = isError ? "red" : "green";
    el.innerText = msg;
}

function formatDate(d) {
    if (Array.isArray(d)) {
        return `${d[2]}/${d[1]}/${d[0]}`;
    }
    return d;
}

function maskCardNumber(cardNumber) {
    if (!cardNumber) return "Not issued";
    return "XXXX-XXXX-XXXX-" + cardNumber.slice(-4);
}

function goToRejectedCards() {
    window.location.href = "rejected-cards-requests.html";
}