document.addEventListener("DOMContentLoaded", () => {
    requireLogin();

    const accountId = sessionStorage.getItem("accountId");
    if (!accountId) {
        window.location.href = "account-select.html";
        return;
    }

    loadBeneficiaries();

    document
        .getElementById("beneficiaryForm")
        .addEventListener("submit", addBeneficiary);
});

/* ---------- LOAD ---------- */

function loadBeneficiaries() {
    const accountId = sessionStorage.getItem("accountId");
    const userId = sessionStorage.getItem("userId");

    getBeneficiariesApi(accountId, userId   )
        .then(list => renderBeneficiaries(list))
        .catch(() => {
            showMessage("Failed to load beneficiaries", true);
            showToast("Failed to load beneficiaries", "error");
        });
}

/* ---------- ADD ---------- */

function addBeneficiary(e) {
    e.preventDefault();

    const accountId = sessionStorage.getItem("accountId");
    const userId = sessionStorage.getItem("userId");

    const payload = {
        nickname: document.getElementById("name").value,
        beneficiaryAccountNumber: document.getElementById("accountNumber").value,
    };

    addBeneficiaryApi(accountId, userId, payload)
        .then(() => {
            showMessage("Beneficiary added successfully", false);
            showToast("Beneficiary added successfully", "success");
            document.getElementById("beneficiaryForm").reset();
            loadBeneficiaries();
        })
        .catch(err => showMessage(err.message, true));
}

/* ---------- DELETE ---------- */

function deleteBeneficiary(beneficiaryId) {
    const accountId = sessionStorage.getItem("accountId");
    const userId = sessionStorage.getItem("userId");

    if (!confirm("Delete this beneficiary?")) return;

    deleteBeneficiaryApi(accountId, userId, beneficiaryId)
        .then(() => {
            showMessage("Beneficiary deleted", false);
            showToast("Beneficiary deleted", "success");
            loadBeneficiaries();
        })
        .catch(() => showMessage("Delete failed", true));
}

/* ---------- RENDER ---------- */

function renderBeneficiaries(list) {
    const container = document.getElementById("beneficiaryList");
    container.innerHTML = "";

    if (!list || list.length === 0) {
        container.innerHTML = "<p>No beneficiaries added</p>";
        return;
    }

    list.forEach(b => {
        const div = document.createElement("div");
        div.className = "card";

        div.innerHTML = `
            <p><b>Name:</b> ${b.nickname}</p>
            <p><b>Account:</b> ${b.beneficiaryAccountNumber}</p>

            <button class="secondary"
                onclick="deleteBeneficiary(${b.beneficiaryId})">
                Delete
            </button>
            <hr>
        `;

        container.appendChild(div);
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
