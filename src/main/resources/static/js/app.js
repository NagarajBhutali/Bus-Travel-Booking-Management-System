const API = "/api/v1/bus-bookings";

const els = {
    body: document.getElementById("ticketBody"),
    form: document.getElementById("ticketForm"),
    formError: document.getElementById("formError"),
    modalTitle: document.getElementById("modalTitle"),
    statCount: document.getElementById("statCount"),
    statFare: document.getElementById("statFare"),
    statView: document.getElementById("statView"),
    confirmText: document.getElementById("confirmText"),
};
const FIELDS = ["passengerName", "busNumber", "source", "destination", "travelDate", "seatNumber", "ticketFare"];

const ticketModal = new bootstrap.Modal(document.getElementById("ticketModal"));
const confirmModal = new bootstrap.Modal(document.getElementById("confirmModal"));
const toast = new bootstrap.Toast(document.getElementById("appToast"), { delay: 3000 });

let currentView = { label: "All tickets", url: API };
let pendingCancelId = null;

// ------------------------------------------------------------------ helpers
function todayISO() {
    const d = new Date();
    d.setMinutes(d.getMinutes() - d.getTimezoneOffset());
    return d.toISOString().slice(0, 10);
}

function escapeHtml(v) {
    return String(v ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

function showToast(msg, type = "success") {
    const t = document.getElementById("appToast");
    t.className = `toast align-items-center border-0 text-white bg-${type}`;
    document.getElementById("toastMsg").textContent = msg;
    toast.show();
}

async function request(url, options = {}) {
    const res = await fetch(url, { headers: { "Content-Type": "application/json" }, ...options });
    if (res.status === 204) return null;
    const data = await res.json().catch(() => null);
    if (!res.ok) {
        const err = new Error(data?.message || `Request failed (${res.status})`);
        err.fieldErrors = data?.fieldErrors || null;
        throw err;
    }
    return data;
}

// ------------------------------------------------------------------ table
function render(list) {
    els.statCount.textContent = list.length;
    const total = list.reduce((s, t) => s + Number(t.ticketFare || 0), 0);
    els.statFare.textContent = "₹" + total.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    els.statView.textContent = currentView.label;

    if (!list.length) {
        els.body.innerHTML = `<tr><td colspan="8" class="text-center text-muted py-4">No tickets found.</td></tr>`;
        return;
    }
    els.body.innerHTML = list.map(t => `
        <tr>
            <td class="text-muted">#${t.bookingId}</td>
            <td class="fw-semibold">${escapeHtml(t.passengerName)}</td>
            <td><code>${escapeHtml(t.busNumber)}</code></td>
            <td>${escapeHtml(t.source)}<i class="bi bi-arrow-right route-arrow"></i>${escapeHtml(t.destination)}</td>
            <td>${escapeHtml(t.travelDate)}</td>
            <td class="text-center"><span class="badge badge-seat">${t.seatNumber}</span></td>
            <td class="text-end">${Number(t.ticketFare).toFixed(2)}</td>
            <td class="text-center">
                <button class="btn btn-sm btn-outline-primary me-1" data-edit="${t.bookingId}" title="Edit"><i class="bi bi-pencil"></i> Edit</button>
                <button class="btn btn-sm btn-outline-danger" data-cancel="${t.bookingId}" data-name="${escapeHtml(t.passengerName)}" title="Cancel"><i class="bi bi-x-circle"></i> Cancel</button>
            </td>
        </tr>`).join("");
}

async function load(view = currentView) {
    currentView = view;
    try {
        render(await request(view.url));
    } catch (e) {
        els.body.innerHTML = `<tr><td colspan="8" class="text-center text-danger py-4">${escapeHtml(e.message)}</td></tr>`;
        showToast(e.message, "danger");
    }
}

// ------------------------------------------------------------------ form
function clearFormErrors() {
    els.formError.classList.add("d-none");
    FIELDS.forEach(f => {
        document.getElementById(f).classList.remove("is-invalid");
        document.querySelector(`[data-for="${f}"]`).textContent = "";
    });
}

function setFieldError(field, msg) {
    document.getElementById(field).classList.add("is-invalid");
    document.querySelector(`[data-for="${field}"]`).textContent = msg;
}

function clientValidate(dto) {
    let ok = true;
    const req = { passengerName: "Passenger name", busNumber: "Bus number", source: "Source", destination: "Destination", travelDate: "Travel date" };
    for (const [k, label] of Object.entries(req)) {
        if (!dto[k]) { setFieldError(k, `${label} is required`); ok = false; }
    }
    if (dto.passengerName && !/^[A-Za-z ]+$/.test(dto.passengerName)) {
        setFieldError("passengerName", "Name can contain only letters (A-Z, a-z)"); ok = false;
    }
    if (dto.source && dto.destination && dto.source.toLowerCase() === dto.destination.toLowerCase()) {
        setFieldError("destination", "Source and destination cannot be the same"); ok = false;
    }
    if (dto.travelDate && dto.travelDate < todayISO()) {
        setFieldError("travelDate", "Travel date must be today or a future date"); ok = false;
    }
    if (!Number.isInteger(dto.seatNumber) || dto.seatNumber < 1 || dto.seatNumber > 50) {
        setFieldError("seatNumber", "Seat number must be between 1 and 50"); ok = false;
    }
    if (!(dto.ticketFare > 0)) {
        setFieldError("ticketFare", "Ticket fare must be greater than 0"); ok = false;
    }
    return ok;
}

// ---- Name fields: only letters (a-z, A-Z) and spaces are allowed, enforced while typing ----
const NAME_ALLOWED = /^[A-Za-z ]*$/;
const NAME_STRIP = /[^A-Za-z ]/g;

function restrictToLetters(input) {
    // Blocks the keystroke / paste / drop before it reaches the field
    input.addEventListener("beforeinput", e => {
        if (e.data && !NAME_ALLOWED.test(e.data)) e.preventDefault();
    });
    // Safety net (older browsers, autofill, IME): strip anything that slipped through
    input.addEventListener("input", () => {
        if (!NAME_ALLOWED.test(input.value)) input.value = input.value.replace(NAME_STRIP, "");
    });
    input.addEventListener("paste", e => {
        e.preventDefault();
        const text = (e.clipboardData || window.clipboardData).getData("text").replace(NAME_STRIP, "");
        input.setRangeText(text, input.selectionStart, input.selectionEnd, "end");
        input.dispatchEvent(new Event("input", { bubbles: true }));
    });
}
restrictToLetters(document.getElementById("passengerName"));
restrictToLetters(document.getElementById("rPassenger"));

function openForm(ticket = null) {
    els.form.reset();
    clearFormErrors();
    document.getElementById("travelDate").min = todayISO();
    document.getElementById("bookingId").value = ticket?.bookingId ?? "";
    els.modalTitle.textContent = ticket ? `Edit Ticket #${ticket.bookingId}` : "New Ticket";
    if (ticket) FIELDS.forEach(f => document.getElementById(f).value = ticket[f]);
    ticketModal.show();
}

els.form.addEventListener("submit", async e => {
    e.preventDefault();
    clearFormErrors();
    const id = document.getElementById("bookingId").value;
    const dto = {
        passengerName: document.getElementById("passengerName").value.trim(),
        busNumber: document.getElementById("busNumber").value.trim(),
        source: document.getElementById("source").value.trim(),
        destination: document.getElementById("destination").value.trim(),
        travelDate: document.getElementById("travelDate").value,
        seatNumber: Number(document.getElementById("seatNumber").value),
        ticketFare: Number(document.getElementById("ticketFare").value),
    };
    if (!clientValidate(dto)) return;

    try {
        if (id) {
            await request(`${API}/${id}`, { method: "PUT", body: JSON.stringify(dto) });
            showToast(`Ticket #${id} updated`);
        } else {
            const saved = await request(API, { method: "POST", body: JSON.stringify(dto) });
            showToast(`Ticket #${saved.bookingId} booked`);
        }
        ticketModal.hide();
        load();
    } catch (err) {
        if (err.fieldErrors) Object.entries(err.fieldErrors).forEach(([f, m]) => FIELDS.includes(f) && setFieldError(f, m));
        els.formError.textContent = err.message;
        els.formError.classList.remove("d-none");
    }
});

// ------------------------------------------------------------------ table actions
els.body.addEventListener("click", async e => {
    const editBtn = e.target.closest("[data-edit]");
    const cancelBtn = e.target.closest("[data-cancel]");
    if (editBtn) {
        try { openForm(await request(`${API}/${editBtn.dataset.edit}`)); }
        catch (err) { showToast(err.message, "danger"); }
    } else if (cancelBtn) {
        pendingCancelId = cancelBtn.dataset.cancel;
        els.confirmText.textContent = `Cancel ticket #${pendingCancelId} for ${cancelBtn.dataset.name}?`;
        confirmModal.show();
    }
});

document.getElementById("btnConfirmCancel").addEventListener("click", async () => {
    try {
        await request(`${API}/${pendingCancelId}`, { method: "DELETE" });
        showToast(`Ticket #${pendingCancelId} cancelled`);
        confirmModal.hide();
        load();
    } catch (err) {
        showToast(err.message, "danger");
    }
});

// ------------------------------------------------------------------ reports
document.getElementById("repRoute").addEventListener("submit", e => {
    e.preventDefault();
    const s = document.getElementById("rSource").value.trim();
    const d = document.getElementById("rDest").value.trim();
    load({ label: `Route: ${s} → ${d}`, url: `${API}/reports/route?source=${encodeURIComponent(s)}&dest=${encodeURIComponent(d)}` });
});
document.getElementById("repDate").addEventListener("submit", e => {
    e.preventDefault();
    const d = document.getElementById("rDate").value;
    load({ label: `Date: ${d}`, url: `${API}/reports/date?travelDate=${encodeURIComponent(d)}` });
});
document.getElementById("repPassenger").addEventListener("submit", e => {
    e.preventDefault();
    const p = document.getElementById("rPassenger").value.trim();
    load({ label: `Passenger: ${p}`, url: `${API}/reports/passenger?passengerName=${encodeURIComponent(p)}` });
});
document.querySelectorAll(".btn-reset").forEach(b => b.addEventListener("click", () => {
    b.closest("form").reset();
    load({ label: "All tickets", url: API });
}));

document.getElementById("btnNew").addEventListener("click", () => openForm());
document.getElementById("btnRefresh").addEventListener("click", () => load());

load();
