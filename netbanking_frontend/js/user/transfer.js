document.addEventListener("DOMContentLoaded", () => {
    requireLogin();

    const accountId = sessionStorage.getItem("accountId");
    if (!accountId) {
        window.location.href = "account-select.html";
        return;
    }

    loadBeneficiaries();

    document
        .getElementById("transferForm")
        .addEventListener("submit", submitTransfer);
});

/* ---------- LOAD BENEFICIARIES ---------- */

function loadBeneficiaries() {

    const accountId = sessionStorage.getItem("accountId");
    const userId = sessionStorage.getItem("userId");

    getBeneficiariesApi(accountId, userId)
        .then(list => {
            console.log("BENEFICIARIES:", list);

            const select =
                document.getElementById("beneficiarySelect");

            select.innerHTML =
                `<option value="">Select Beneficiary</option>`;

            if (!list || list.length === 0) {
                select.innerHTML =
                    `<option value="">No beneficiaries added</option>`;
                return;
            }

            list.forEach(b => {
                const opt = document.createElement("option");

                opt.innerText =
                    `${b.nickname} - ${b.beneficiaryAccountNumber}`;

                // 🔑 IMPORTANT: store toAccountId
                opt.dataset.toAccountId = b.beneficiaryAccountId;

                select.appendChild(opt);
            });
        })
        .catch(() => {
            showMessage("Failed to load beneficiaries", true);
        });
}

/* ---------- SUBMIT TRANSFER ---------- */

function submitTransfer(e) {
    e.preventDefault();

    const fromAccountId =
        Number(sessionStorage.getItem("accountId"));

    const selected =
        document.getElementById("beneficiarySelect")
            .selectedOptions[0];

    if (!selected || !selected.dataset.toAccountId) {
        showMessage("Select a valid beneficiary", true);
        return;
    }

    const toAccountId =
        Number(selected.dataset.toAccountId);

    const amount =
        Number(document.getElementById("amount").value);

    if (!amount || amount <= 0) {
        showMessage("Enter a valid amount", true);
        return;
    }

    const payload = {
        fromAccountId,
        toAccountId,
        amount
    };

    transferApi(payload)
        .then(() => {
            showMessage("Transfer successful", false);
            document.getElementById("transferForm").reset();
        })
        .catch(err => {
            showMessage(err.message || "Transfer failed", true);
        });
}

/* ---------- HELPERS ---------- */

function showMessage(msg, isError) {
    const el = document.getElementById("message");
    el.style.color = isError ? "red" : "green";
    el.innerText = msg;
}

function goBack() {
    window.location.href = "user-dashboard.html";
}
