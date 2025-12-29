document.addEventListener("DOMContentLoaded", () => {

    requireLogin();

    const accountId = sessionStorage.getItem("accountId");
    const userId = sessionStorage.getItem("userId");

    if (!accountId || !userId) {
        window.location.href = "account-select.html";
        return;
    }

    loadAccountDetails(userId, accountId);
});

function loadAccountDetails(userId, accountId) {

    getUserAccountByIdApi(userId, accountId)
        .then(account => renderAccount(account))
        .catch(() => {
            document.getElementById("message").innerText =
                "Failed to load account details";
        });
}

function renderAccount(acc) {

    const container = document.getElementById("accountSummary");

    container.innerHTML = `
        <h3>${acc.accountType} Account</h3>

        <p><b>Account Number:</b> ${acc.accountNumber}</p>
        <p><b>Balance:</b> ₹ ${acc.balance}</p>
        <p><b>Status:</b> ACTIVE </p>
    `;
}

/* ---------- NAVIGATION ---------- */

function goToTransactions() {
    window.location.href = "transactions.html";
}

function goToBeneficiaries() {
    window.location.href = "beneficiaries.html";
}

function goToTransfer() {
    window.location.href = "transfer.html";
}

function goToCards() {
    window.location.href = "cards.html";
}

/* ---------- SWITCH ACCOUNT ---------- */
function switchAccount() {
    sessionStorage.removeItem("accountId");
    window.location.href = "account-select.html";
}
