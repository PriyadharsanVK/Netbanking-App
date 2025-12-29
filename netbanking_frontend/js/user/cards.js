document.addEventListener("DOMContentLoaded", () => {
    requireLogin();

    const accountId = sessionStorage.getItem("accountId");
    if (!accountId) {
        window.location.href = "account-select.html";
        return;
    }

    loadCards();

    document
        .getElementById("cardRequestForm")
        .addEventListener("submit", requestCard);
});

/* ================= LOAD ================= */

function loadCards() {
    const accountId = sessionStorage.getItem("accountId");

    getCardsByAccountApi(accountId)
        .then(cards =>{
            console.log(cards);
            renderCards(cards);
        })
        .catch(err =>{
            console.error(err);
            showToast("Failed to load cards", "error");
        });
}

/* ================= RENDER ================= */

function renderCards(cards) {
    const container = document.getElementById("cards");
    container.innerHTML = "";

    if (!Array.isArray(cards) || cards.length === 0) {
        container.innerHTML = "<p>No cards found</p>";
        return;
    }

    const activeCards = cards.filter(
        card => card.status === "ACTIVE"
    );

    if (activeCards.length === 0) {
        container.innerHTML =
            "<p>No active cards available</p>";
        return;
    }

    activeCards.forEach(c => {
        const div = document.createElement("div");
        div.className = "cards-container";

        div.innerHTML = `
            <p><b>Type:</b> ${c.cardType}</p>
            <p><b>Number:</b> ${maskCardNumber(c.cardNumber)}</p>
            <p><b>Status:</b>
                <span class="status ${c.status.toLowerCase()}">
                    ${c.status}
                </span>
            </p>
            <p><b>Expiry:</b> ${formatDate(c.expiryDate)}</p>
        `;

        container.appendChild(div);
    });
}

/* ================= REQUEST ================= */

function requestCard(e) {
    e.preventDefault();

    const accountId = sessionStorage.getItem("accountId");
    const cardType = document.getElementById("cardType").value;

    if (!cardType) {
        showToast("Select a card type", "error");
        return;
    }

    requestCardApi(accountId, { cardType })
        .then(() => {
            showToast("Card request submitted", "success");
            document.getElementById("cardRequestForm").reset();
            loadCards();
        })
        .catch(err => showToast(err.message, "error"));
}

/* ================= HELPERS ================= */

function showMessage(msg, isError) {
    const el = document.getElementById("message");
    el.style.color = isError ? "red" : "green";
    el.innerText = msg;
}

function formatDate(d) {
    if (Array.isArray(d)) {
        return `${d[1]}/${d[0]}`;
    }
    return d;
}

function goBack() {
    window.location.href = "user-dashboard.html";
}

function maskCardNumber(cardNumber) {
    if (!cardNumber) return "Not issued";
    return "XXXX-XXXX-XXXX-" + cardNumber.slice(-4);
}