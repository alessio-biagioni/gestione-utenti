const API_BASE = "http://localhost:8080";

// authHeader e role sono definiti in index.html (script in <head>)
let currentPage = 0;
let totalPages = 1;
let pageSize = 10;
let sortField = "id";
let sortDirection = "asc";
let debounceTimer = null;

document.addEventListener("DOMContentLoaded", () => {
    // Messaggio benvenuto
    const welcome = document.getElementById("welcome");
    if (welcome && typeof role !== "undefined") {
        welcome.innerText = "Benvenuto, " + (role === "ADMIN" ? "Amministratore" : "Utente");
    }

    // Nascondi card creazione se non admin
    const createCard = document.getElementById("create-card");
    if (createCard && role !== "ADMIN") {
        createCard.style.display = "none";
    }

    // Carica lista iniziale
    if (typeof authHeader !== "undefined" && authHeader) {
        loadUsers();
    }
});

// ==============================
// LOGOUT / CAMBIO ACCOUNT
// ==============================
function logout() {
    localStorage.removeItem("authHeader");
    localStorage.removeItem("role");
    window.location.href = "login.html";
}

function changeAccount() {
    logout();
}

// ==============================
// VALIDAZIONE FORM CREAZIONE
// ==============================
function validateForm(dto) {
    let valid = true;

    document.querySelectorAll(".error").forEach(e => e.innerText = "");
    ["nome", "cognome", "codiceFiscale", "dataNascita"].forEach(id => {
        const el = document.getElementById(id);
        if (el) el.classList.remove("invalid");
    });

    if (!dto.nome || dto.nome.trim() === "") {
        document.getElementById("err-nome").innerText = "Il nome è obbligatorio";
        document.getElementById("nome").classList.add("invalid");
        valid = false;
    }

    if (!dto.cognome || dto.cognome.trim() === "") {
        document.getElementById("err-cognome").innerText = "Il cognome è obbligatorio";
        document.getElementById("cognome").classList.add("invalid");
        valid = false;
    }

    if (!dto.codiceFiscale || dto.codiceFiscale.length !== 16) {
        document.getElementById("err-codiceFiscale").innerText = "Deve avere 16 caratteri";
        document.getElementById("codiceFiscale").classList.add("invalid");
        valid = false;
    }

    if (!dto.dataNascita) {
        document.getElementById("err-dataNascita").innerText = "Data obbligatoria";
        document.getElementById("dataNascita").classList.add("invalid");
        valid = false;
    } else if (new Date(dto.dataNascita) >= new Date()) {
        document.getElementById("err-dataNascita").innerText = "La data deve essere nel passato";
        document.getElementById("dataNascita").classList.add("invalid");
        valid = false;
    }

    return valid;
}

// ==============================
// GESTIONE ERRORI BACKEND
// ==============================
async function handleErrorResponse(res, container) {
    if (res.ok) return true;

    let text = await res.text();

    try {
        const json = JSON.parse(text);
        if (json.errors && json.errors.length > 0) {
            text = json.errors.join(", ");
        } else if (json.message) {
            text = json.message;
        }
    } catch (e) {
        // non era JSON, ok così
    }

    container.innerText = "Errore: " + text;
    container.style.color = "crimson";
    return false;
}

// ==============================
// CREA UTENTE
// ==============================
async function createUser() {
    const dto = {
        nome: document.getElementById("nome").value,
        cognome: document.getElementById("cognome").value,
        codiceFiscale: document.getElementById("codiceFiscale").value,
        dataNascita: document.getElementById("dataNascita").value
    };

    if (!validateForm(dto)) return;

    const res = await fetch(`${API_BASE}/utenti`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": authHeader
        },
        body: JSON.stringify(dto)
    });

    const msg = document.getElementById("create-msg");
    msg.style.color = "#e6edf3";

    if (!await handleErrorResponse(res, msg)) {
        return;
    }

    msg.style.color = "lightgreen";
    msg.innerText = "Utente creato con successo!";

    document.getElementById("nome").value = "";
    document.getElementById("cognome").value = "";
    document.getElementById("codiceFiscale").value = "";
    document.getElementById("dataNascita").value = "";

    loadUsers();
}

// ==============================
// CARICA UTENTI PAGINATI
// ==============================
async function loadUsers() {
    const loader = document.getElementById("loader");
    const tbody = document.querySelector("#userTable tbody");

    loader.style.display = "flex";
    tbody.innerHTML = "";

    try {
        const response = await fetch(
            `${API_BASE}/utenti?page=${currentPage}&size=${pageSize}&sort=${sortField},${sortDirection}`,
            {
                headers: { "Authorization": authHeader }
            }
        );

        const data = await response.json();

        loader.style.display = "none";

        totalPages = data.totalPages || 1;
        updatePaginationUI();
        updateSortIcons();

        data.content.forEach(u => {
            const tr = document.createElement("tr");

            const actions = `
                <button class="btn secondary small" onclick="openDetailsModal(${u.id})">Dettagli</button>
                ${role === "ADMIN" ? `
                <button class="btn primary small" onclick="openUpdateModal(${u.id})">Modifica</button>
                <button class="btn danger small" onclick="openDeleteModal(${u.id})">Elimina</button>
                ` : ""}
            `;

            tr.innerHTML = `
                <td class="hidden-id">${u.id}</td>
                <td>${u.nome}</td>
                <td>${u.cognome}</td>
                <td>${u.codiceFiscale}</td>
                <td>${u.dataNascita}</td>
                <td>${actions}</td>
            `;

            tbody.appendChild(tr);
        });

    } catch (e) {
        loader.style.display = "none";
        console.error("Errore nel caricamento utenti", e);
    }
}

// ==============================
// PAGINAZIONE
// ==============================
function updatePaginationUI() {
    const info = document.getElementById("page-info");
    const prev = document.getElementById("prev-btn");
    const next = document.getElementById("next-btn");

    if (info) info.innerText = `Pagina ${currentPage + 1} di ${totalPages}`;
    if (prev) prev.disabled = currentPage === 0;
    if (next) next.disabled = currentPage >= totalPages - 1;
}

function prevPage() {
    if (currentPage > 0) {
        currentPage--;
        loadUsers();
    }
}

function nextPage() {
    if (currentPage < totalPages - 1) {
        currentPage++;
        loadUsers();
    }
}

function changePageSize() {
    const select = document.getElementById("page-size");
    pageSize = parseInt(select.value);
    currentPage = 0;
    loadUsers();
}

// ==============================
// ORDINAMENTO COLONNE
// ==============================
function sortBy(field) {
    if (sortField === field) {
        sortDirection = sortDirection === "asc" ? "desc" : "asc";
    } else {
        sortField = field;
        sortDirection = "asc";
    }
    currentPage = 0;
    loadUsers();
}

function updateSortIcons() {
    const ths = document.querySelectorAll("th");

    ths.forEach(th => {
        const text = th.innerText.replace(" ↑", "").replace(" ↓", "");
        th.innerText = text;
        const onclick = th.getAttribute("onclick");
        if (!onclick) return;

        const match = onclick.match(/'(.+)'/);
        if (!match) return;
        const name = match[1];

        if (name === sortField) {
            th.innerText = text + (sortDirection === "asc" ? " ↑" : " ↓");
        }
    });
}

// ==============================
// RICERCA FULLTEXT + MATCH ESATTO CF (LIVE + DEBOUNCE)
// ==============================
function liveSearch() {
    const q = document.getElementById("searchQuery").value.trim();

    clearTimeout(debounceTimer);

    debounceTimer = setTimeout(() => {
        if (q === "") {
            currentPage = 0;
            loadUsers();
            document.getElementById("exact-msg").innerText = "";
            return;
        }

        if (q.length === 16) {
            searchExactCF_live(q);
            return;
        }

        document.getElementById("exact-msg").innerText = "";
        searchUsers();
    }, 300);
}

async function searchUsers() {
    const q = document.getElementById("searchQuery").value;
    const loader = document.getElementById("loader");
    const tbody = document.querySelector("#userTable tbody");

    loader.style.display = "flex";
    tbody.innerHTML = "";

    const res = await fetch(`${API_BASE}/utenti/fulltext?query=${encodeURIComponent(q)}`, {
        headers: { "Authorization": authHeader }
    });

    const list = await res.json();
    loader.style.display = "none";

    totalPages = 1;
    updatePaginationUI();
    updateSortIcons();

    list.forEach(u => {
        const actions = `
            <button class="btn secondary small" onclick="openDetailsModal(${u.id})">Dettagli</button>
            ${role === "ADMIN" ? `
            <button class="btn primary small" onclick="openUpdateModal(${u.id})">Modifica</button>
            <button class="btn danger small" onclick="openDeleteModal(${u.id})">Elimina</button>
            ` : ""}
        `;

        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td class="hidden-id">${u.id}</td>
            <td>${u.nome}</td>
            <td>${u.cognome}</td>
            <td>${u.codiceFiscale}</td>
            <td>${u.dataNascita}</td>
            <td>${actions}</td>
        `;
        tbody.appendChild(tr);
    });
}

// Match esatto CF live
async function searchExactCF_live(cf) {
    const tbody = document.querySelector("#userTable tbody");
    const loader = document.getElementById("loader");
    const msg = document.getElementById("exact-msg");

    loader.style.display = "flex";
    tbody.innerHTML = "";
    msg.innerText = "";

    currentPage = 0;
    totalPages = 1;

    const res = await fetch(`${API_BASE}/utenti/searchExact?codiceFiscale=${encodeURIComponent(cf)}`, {
        headers: { "Authorization": authHeader }
    });

    loader.style.display = "none";

    if (res.status === 404) {
        msg.innerText = "Nessun utente trovato con questo codice fiscale (match esatto).";
        msg.style.color = "crimson";
        const tr = document.createElement("tr");
        tr.innerHTML = `<td colspan="6" style="text-align:center; color:crimson;">Nessun utente trovato.</td>`;
        tbody.appendChild(tr);
        return;
    }

    if (!res.ok) {
        msg.innerText = "Errore nella ricerca CF esatta.";
        msg.style.color = "crimson";
        return;
    }

    msg.innerText = "Ricerca per CF esatto.";
    msg.style.color = "#e6edf3";

    const u = await res.json();

    const actions = `
        <button class="btn secondary small" onclick="openDetailsModal(${u.id})">Dettagli</button>
        ${role === "ADMIN" ? `
        <button class="btn primary small" onclick="openUpdateModal(${u.id})">Modifica</button>
        <button class="btn danger small" onclick="openDeleteModal(${u.id})">Elimina</button>
        ` : ""}
    `;

    const tr = document.createElement("tr");
    tr.innerHTML = `
        <td class="hidden-id">${u.id}</td>
        <td>${u.nome}</td>
        <td>${u.cognome}</td>
        <td>${u.codiceFiscale}</td>
        <td>${u.dataNascita}</td>
        <td>${actions}</td>
    `;
    tbody.appendChild(tr);
}

// ==============================
// MODAL DETTAGLI
// ==============================
async function openDetailsModal(id) {
    const res = await fetch(`${API_BASE}/utenti/${id}`, {
        headers: { "Authorization": authHeader }
    });

    const u = await res.json();

    document.getElementById("det-id").innerText = u.id;
    document.getElementById("det-nome").innerText = u.nome;
    document.getElementById("det-cognome").innerText = u.cognome;
    document.getElementById("det-codiceFiscale").innerText = u.codiceFiscale;
    document.getElementById("det-dataNascita").innerText = u.dataNascita;
    document.getElementById("det-creation").innerText = u.creationDate ?? "—";
    document.getElementById("det-lastModify").innerText = u.lastModifyDate ?? "—";

    document.getElementById("detailsModal").style.display = "flex";
}

function closeDetailsModal() {
    document.getElementById("detailsModal").style.display = "none";
}

// ==============================
// MODAL UPDATE
// ==============================
async function openUpdateModal(id) {
    const res = await fetch(`${API_BASE}/utenti/${id}`, {
        headers: { "Authorization": authHeader }
    });

    const u = await res.json();

    document.getElementById("edit-id").value = u.id;
    document.getElementById("edit-nome").value = u.nome;
    document.getElementById("edit-cognome").value = u.cognome;
    document.getElementById("edit-codiceFiscale").value = u.codiceFiscale;
    document.getElementById("edit-dataNascita").value = u.dataNascita;

    document.getElementById("update-msg").innerText = "";
    document.getElementById("updateModal").style.display = "flex";
}

function closeModal() {
    document.getElementById("updateModal").style.display = "none";
    document.getElementById("update-msg").innerText = "";
}

async function confirmUpdate() {
    const id = document.getElementById("edit-id").value;

    const dto = {
        nome: document.getElementById("edit-nome").value,
        cognome: document.getElementById("edit-cognome").value,
        codiceFiscale: document.getElementById("edit-codiceFiscale").value,
        dataNascita: document.getElementById("edit-dataNascita").value
    };

    const res = await fetch(`${API_BASE}/utenti/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            "Authorization": authHeader
        },
        body: JSON.stringify(dto)
    });

    const msg = document.getElementById("update-msg");
    msg.style.color = "#e6edf3";

    if (!await handleErrorResponse(res, msg)) {
        return;
    }

    msg.style.color = "lightgreen";
    msg.innerText = "Utente aggiornato con successo!";
    loadUsers();
    setTimeout(closeModal, 800);
}

// ==============================
// MODAL DELETE
// ==============================
function openDeleteModal(id) {
    document.getElementById("delete-id").value = id;
    document.getElementById("deleteModal").style.display = "flex";
}

function closeDeleteModal() {
    document.getElementById("deleteModal").style.display = "none";
}

async function confirmDelete() {
    const id = document.getElementById("delete-id").value;

    const res = await fetch(`${API_BASE}/utenti/${id}`, {
        method: "DELETE",
        headers: { "Authorization": authHeader }
    });

    if (!res.ok) {
        alert("Errore durante l'eliminazione. L'utente potrebbe non esistere più.");
        return;
    }

    closeDeleteModal();
    loadUsers();
}
