const BASE_URL = "http://localhost:8080/netbanking_backend_war_exploded/api";

function registerUser(user) {
    fetch(`${BASE_URL}/users/register`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(user)
    })
        .then(async res => {
            const data = await res.json();
            if (!res.ok) {
                throw new Error(data.error);
            }
            return data;
        })
        .then(() => {
            const msg = document.getElementById("message");
            msg.style.color = "green";
            showToast("Registration successful. Please login.", "success");
        })
        .catch(err => {
            const msg = document.getElementById("message");
            msg.style.color = "red";
            showMessage()
            showToast(err.message, "error");
        });
}

function loginUserApi(credentials) {
    return fetch(`${BASE_URL}/users/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(credentials)
    })
        .then(async res => {
            const text = await res.text();
            const data = JSON.parse(text);
            if (!res.ok) throw new Error(data.error || "Login failed");
            return data;
        });
}

function loginAdminApi(credentials) {
    return fetch(`${BASE_URL}/admin/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(credentials)
    })
        .then(async res => {
            const text = await res.text();
            const data = JSON.parse(text);
            if (!res.ok) throw new Error(data.error || "Login failed");
            return data;
        });
}
function getUserAccountsApi(userId) {
    return fetch(`${BASE_URL}/accounts/my?userId=${userId}`)
        .then(res => res.json());
}
function togglePassword(inputId, el) {
    const input = document.getElementById(inputId);

    if (input.type === "password") {
        input.type = "text";
        el.innerText = "Hide";
    } else {
        input.type = "password";
        el.innerText = "Show";
    }
}

function submitAccountRequestApi(request) {
    return fetch(`${BASE_URL}/users/account-application`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(request)
    })
        .then(async res => {
            const data = await res.json();

            if (!res.ok) {
                throw new Error(
                    data.error || "Account request failed"
                );
            }

            return data;
        });
}

function getPendingAccountRequestsApi(filters = {}) {

    const params = new URLSearchParams();

    params.append("status", "PENDING");

    if (filters.page !== undefined) {
        params.append("page", filters.page);
    }

    if (filters.size !== undefined) {
        params.append("size", filters.size);
    }

    if (filters.search) {
        params.append("search", filters.search);
    }

    if (filters.accountType) {
        params.append("accountType", filters.accountType);
    }

    if (filters.order) {
        params.append("order", filters.order);
    }

    return fetch(
        `${BASE_URL}/admin/account-applications?${params.toString()}`
    ).then(res => {
        if (!res.ok) {
            throw new Error("Failed to fetch pending requests");
        }
        return res.json(); // backend returns ARRAY
    });
}


function decideAccountRequestApi(applicationId, approve) {
    return fetch(`${BASE_URL}/admin/account-applications/decision`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            applicationId: applicationId,
            approve: approve
        })
    }).then(async res => {
        const data = await res.json();
        if (!res.ok) {
            throw new Error(data.error || "Decision failed");
        }
        return data;
    });
}

function getRejectedAccountRequestsApi(filters = {}) {
    const params = new URLSearchParams();

    params.append("status", "REJECTED");
    params.append("page", filters.page ?? 0);
    params.append("size", filters.size ?? 5);

    if (filters.search) {
        params.append("search", filters.search);
    }

    if (filters.accountType) {
        params.append("accountType", filters.accountType);
    }

    if (filters.order) {
        params.append("order", filters.order);
    }

    return fetch(`${BASE_URL}/admin/account-applications?${params}`)
        .then(res => {
            if (!res.ok) {
                throw new Error("Failed to fetch rejected requests");
            }
            return res.json();
        });
}
function goToPage(page) {
    currentPage = page;
    loadRejectedRequests();
} 

function getAllAccountsAdminApi() {
    return fetch(`${BASE_URL}/admin/accounts`)
        .then(async res => {
            const data = await res.json();
            if (!res.ok) throw new Error(data.error);
            return data;
        });
}

function adminCreditAccountApi(payload) {
    return fetch(`${BASE_URL}/admin/credit-account`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(payload)
    })
        .then(async res => {
            const data = await res.json();
            if (!res.ok) throw new Error(data.error);
            return data;
        });
}
/* ================= ADMIN - ACCOUNT STATUS ================= */

/**
 * Update account status (FREEZE / UNFREEZE / CLOSE)
 *
 * @param {number} accountId
 * @param {string} status - ACTIVE | FROZEN | CLOSED
 */
function updateAccountStatusApi(accountId, status) {
    return fetch(`${BASE_URL}/admin/accounts/${accountId}/status`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({ status })
    })
        .then(res => {
            if (!res.ok) {
                return res.json().then(err => {
                    throw new Error(err.error || "Status update failed");
                });
            }
            return;
        });
}

/* ===== Convenience wrappers (clean usage in UI) ===== */

function freezeAccountApi(accountId) {
    return updateAccountStatusApi(accountId, "FROZEN");
}

function unfreezeAccountApi(accountId) {
    return updateAccountStatusApi(accountId, "ACTIVE");
}

function closeAccountApi(accountId) {
    return updateAccountStatusApi(accountId, "CLOSED");
}

function getUserAccountByIdApi(userId, accountId) {

    return fetch(
        `${BASE_URL}/accounts/my?userId=${userId}`
    )
        .then(res => res.json())
        .then(accounts => {

            const account = accounts.find(
                a => String(a.accountId) === String(accountId)
            );

            if (!account) {
                throw new Error("Account not found");
            }

            return account;
        });
}
function getTransactionsApi(params) {

    const { accountId, ...queryParams } = params;

    const query = new URLSearchParams(queryParams).toString();

    return fetch(
        `${BASE_URL}/accounts/${accountId}/transactions?${query}`
    )
        .then(res => {
            if (!res.ok) {
                throw new Error("Failed to fetch transactions");
            }
            return res.json();
        })
        .then(data => {
            if (!Array.isArray(data)) {
                throw new Error("Invalid transactions response");
            }
            return data;
        });
}
/* ---------- BENEFICIARIES (ACCOUNT + USER BASED) ---------- */

function getBeneficiariesApi(accountId, userId) {
    return fetch(
        `${BASE_URL}/accounts/${accountId}/beneficiaries?userId=${userId}`
    ).then(res => {
        if (res.status === 403) {
            throw new Error("Unauthorized access");
        }
        if (!res.ok) {
            throw new Error("Failed to fetch beneficiaries");
        }
        return res.json();
    });
}

function addBeneficiaryApi(accountId, userId, payload) {
    return fetch(
        `${BASE_URL}/accounts/${accountId}/beneficiaries?userId=${userId}`,
        {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        }
    ).then(res => {
        if (res.status === 403) {
            throw new Error("Unauthorized access");
        }
        if (!res.ok) {
            return res.json().then(e => {
                throw new Error(e.error || "Add failed");
            });
        }
        return res.json();
    });
}

function deleteBeneficiaryApi(accountId, userId, beneficiaryId) {
    return fetch(
        `${BASE_URL}/accounts/${accountId}/beneficiaries/${beneficiaryId}?userId=${userId}`,
        { method: "DELETE" }
    ).then(res => {
        if (res.status === 403) {
            throw new Error("Unauthorized access");
        }
        if (!res.ok) {
            throw new Error("Delete failed");
        }
    });
}
/* ---------- TRANSFER ---------- */

function transferApi(payload) {
    return fetch(`${BASE_URL}/accounts/transfer`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(payload)
    })
        .then(async res => {
            if (!res.ok) {
                const err = await res.json();
                throw new Error(err.error || "Transfer failed");
            }
            return res.json();
        });
}

/* ---------- ADMIN - ALL ACCOUNTS (FILTER + PAGINATION) ---------- */

function getAllAccountsAdminFilteredApi(filters = {}) {

    const params = new URLSearchParams();

    if (filters.search) {
        params.append("search", filters.search);
    }

    if (filters.accountType) {
        params.append("accountType", filters.accountType);
    }

    if (filters.status) {
        params.append("status", filters.status);
    }

    // pagination (IMPORTANT: backend returns only array)
    params.append("page", filters.page ?? 0);
    params.append("size", filters.size ?? 10);

    return fetch(`${BASE_URL}/admin/accounts?${params.toString()}`)
        .then(async res => {
            if (!res.ok) {
                const err = await res.text();
                throw new Error(err || "Failed to fetch accounts");
            }
            return res.json(); // ✅ returns ARRAY ONLY
        })
        .then(data => {
            if (!Array.isArray(data)) {
                throw new Error("Invalid accounts response");
            }
            return data;
        });
}
/* ---------- CARDS ---------- */

function getCardsByAccountApi(accountId) {
    return fetch(`${BASE_URL}/cards/accounts/${accountId}/my`)
        .then(res => {
            if (!res.ok) throw new Error("Failed to fetch cards");
            return res.json();
        })
        .then(data => {
            if (!Array.isArray(data)) {
                throw new Error("Invalid cards response");
            }
            return data;
        });
}

function requestCardApi(accountId, payload) {
    return fetch(`${BASE_URL}/cards/accounts/${accountId}/card-request`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    })
        .then(async res => {
            if (!res.ok) {
                const err = await res.json();
                throw new Error(err.error || "Request failed");
            }
            return res.json();
        });
}
/* =====================================================
   ADMIN – CARD REQUESTS
===================================================== */

/**
 * Get all pending card requests
 */
function getPendingCardRequestsApi() {
    return fetch(`${BASE_URL}/cards/admin/card-requests`)
        .then(async res => {
            if (!res.ok) {
                const err = await res.json();
                throw new Error(err.error || "Failed to load pending card requests");
            }
            return res.json(); // returns array
        });
}

function getRejectedCardRequestsApi() {
    return fetch(`${BASE_URL}/cards/admin/card-requests?status=REJECTED`)
        .then(async res => {
            if (!res.ok) {
                const err = await res.json();
                throw new Error(err.error || "Failed to load rejected card requests");
            }
            return res.json(); // returns array
        });
}

/**
 * Approve / Reject card request
 *
 * @param {number} cardId
 * @param {boolean} approve
 */
function decideCardRequestApi(cardId, approve) {
    return fetch(`${BASE_URL}/cards/admin/card-requests/${cardId}/decision`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({ approve })
    })
        .then(async res => {
            if (!res.ok) {
                const err = await res.json();
                throw new Error(err.error || "Decision failed");
            }
            return res.json();
        });
}
