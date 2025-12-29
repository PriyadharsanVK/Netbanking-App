document.addEventListener("DOMContentLoaded", () => {

    requireLogin();
    const userId = sessionStorage.getItem("userId");

    getUserAccountsApi(userId)
        .then(accounts => {
            console.log("ACCOUNTS RESPONSE:", accounts);
            renderAccounts(accounts)});
        // .catch(() => {
        //     showToast("Failed to load accounts", "error");
        // });
});

function renderAccounts(accounts) {

    const container = document.getElementById("accounts");
    const continueBtn = document.getElementById("continueBtn");
    const requestBtn = document.getElementById("requestBtn");

    container.innerHTML = "";

    requestBtn.style.display = "block";

    if (accounts.length === 0) {
        continueBtn.style.display = "none";
        return;
    }

    accounts.forEach(acc => {
        const div = document.createElement("div");
        div.className = "account-card";
        div.innerHTML = `
            <input type="radio" name="account" value="${acc.accountId}">
            <div class="account-info">
                <h4>${maskAccount(acc.accountNumber)}</h4>
                <p>${acc.accountType} Account</p>
            </div>
        `;

        div.addEventListener("click", () => {
            div.querySelector("input").checked = true;
            highlightSelected();
        });

        container.appendChild(div);
    });

    continueBtn.style.display = "block";

    continueBtn.onclick = () => {
        const selected =
            document.querySelector("input[name='account']:checked");

        if (!selected) {
            showToast("Select an account to continue", "error");
            return;
        }

        sessionStorage.setItem("accountId", selected.value);
        window.location.href = "../../pages/user/user-dashboard.html";
    };
}

function highlightSelected() {
    document
        .querySelectorAll(".account-card")
        .forEach(c => c.classList.remove("selected"));

    const checked =
        document.querySelector("input[name='account']:checked");

    if (checked) {
        checked.closest(".account-card").classList.add("selected");
        document.getElementById("continueBtn").style.display = "block";
    }
}

function maskAccount(accNo) {
    return "XXXX-" + accNo.slice(-4);
}
