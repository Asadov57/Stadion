/* Məktəb Stadionu — Saatlıq Rezervasiya Sistemi (Vanilla JS) */
(() => {
    "use strict";

    const KEYS = { THEME: "stadium_theme", TOKEN: "stadium_admin_token", USER: "stadium_admin_username" };
    const API = {
        SUMMARY: "/api/stadium/summary",
        RESERVE: "/api/reservations",
        CANCEL_REQ: "/api/reservations/cancel-request",
        LOGIN: "/api/admin/login",
        LOGOUT: "/api/admin/logout",
        ME: "/api/admin/me",
        SCHEDULE: "/api/admin/schedule",
        RESERVATIONS: "/api/admin/reservations",
        BLOCKED: "/api/admin/blocked",
        STATUS: "/api/admin/stadium/status"
    };
    const EMAIL_DOMAIN = "std.beu.edu.az";
    const ICON_SUN = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="5"/><path d="M12 1v2M12 21v2M4.2 4.2l1.4 1.4M18.4 18.4l1.4 1.4M1 12h2M21 12h2M4.2 19.8l1.4-1.4M18.4 5.6l1.4-1.4"/></svg>';
    const ICON_MOON = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>';

    const state = {
        view: "student",
        summary: null,
        selectedSlot: null,
        token: sessionStorage.getItem(KEYS.TOKEN),
        username: sessionStorage.getItem(KEYS.USER),
        schedule: [],
        history: [],
        blocked: [],
        selectedStatus: "OPEN",
        modalCallback: null
    };

    const $ = (id) => document.getElementById(id);
    const dom = {};

    document.addEventListener("DOMContentLoaded", init);

    function init() {
        [
            "sidebar", "sidebar-backdrop", "menu-toggle-btn", "sidebar-close-btn", "nav-student", "nav-admin",
            "nav-admin-label", "nav-admin-badge", "view-student", "view-admin", "topbar-title", "topbar-subtitle",
            "topbar-status-pill", "topbar-status-label", "topbar-admin-btn", "topbar-admin-btn-label",
            "global-refresh-btn", "topbar-theme-toggle", "topbar-theme-icon", "sidebar-theme-toggle",
            "sidebar-theme-icon", "sidebar-theme-label", "sidebar-status-dot", "sidebar-status-text",
            "sidebar-spots-text", "sidebar-progress-fill", "hero-status-pill", "hero-status-label",
            "hero-status-desc", "hero-status-note", "free-slots-number", "total-slots-number",
            "approved-count-number", "pending-count-number", "slot-segments", "form-state-badge", "slot-grid",
            "registration-closed-alert", "closed-state-title", "closed-state-message", "reservation-form",
            "selected-slot-box", "form-global-error", "firstName", "lastName", "email", "grade",
            "submit-reservation-btn", "submit-spinner", "submit-btn-text", "cancel-form", "cancel-global-error",
            "cancelFirstName", "cancelLastName", "cancelEmail", "cancelReason", "cancel-submit-btn",
            "admin-login-section", "admin-dashboard-section", "admin-login-form", "admin-login-error",
            "adminUsername", "adminPassword", "toggle-password-btn", "admin-login-btn", "admin-login-spinner",
            "admin-username-display", "admin-refresh-btn", "admin-logout-btn", "kpi-free", "kpi-pending",
            "kpi-cancel", "kpi-blocked", "reset-all-btn", "admin-schedule-tbody", "admin-history-tbody",
            "block-form", "blockEmail", "blockFullName", "blockReason", "blocked-list", "adminStatusNote",
            "save-status-btn", "confirm-modal", "modal-title", "modal-message", "modal-cancel-btn",
            "modal-confirm-btn", "toast-container"
        ].forEach((id) => { dom[id] = $(id); });
        dom.statusOptions = document.querySelectorAll(".status-option");

        initTheme();
        bindEvents();
        start();
        setInterval(() => {
            loadSummary(true);
            if (state.view === "admin" && state.token) loadAdminData(true);
        }, 15000);
    }

    async function start() {
        await loadSummary();
        if (state.token) {
            try {
                const me = await api(API.ME, { auth: true });
                state.username = me.username;
            } catch {
                clearSession();
            }
        }
        updateAdminNav();
        if (location.hash === "#admin") await switchView("admin");
    }

    /* ---------- Tema ---------- */
    function initTheme() {
        const saved = localStorage.getItem(KEYS.THEME);
        const prefersDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
        applyTheme(saved || (prefersDark ? "dark" : "light"));
    }

    function applyTheme(theme) {
        document.documentElement.setAttribute("data-theme", theme);
        localStorage.setItem(KEYS.THEME, theme);
        const dark = theme === "dark";
        dom["topbar-theme-icon"].innerHTML = dark ? ICON_SUN : ICON_MOON;
        dom["sidebar-theme-icon"].innerHTML = dark ? ICON_SUN : ICON_MOON;
        dom["sidebar-theme-label"].textContent = dark ? "İşıqlı Tema" : "Qaranlıq Tema";
    }

    function toggleTheme() {
        applyTheme(document.documentElement.getAttribute("data-theme") === "dark" ? "light" : "dark");
    }

    /* ---------- Hadisələr ---------- */
    function bindEvents() {
        dom["menu-toggle-btn"].addEventListener("click", () => toggleSidebar(true));
        dom["sidebar-close-btn"].addEventListener("click", () => toggleSidebar(false));
        dom["sidebar-backdrop"].addEventListener("click", () => toggleSidebar(false));
        dom["nav-student"].addEventListener("click", () => switchView("student"));
        dom["nav-admin"].addEventListener("click", () => switchView("admin"));
        dom["topbar-admin-btn"].addEventListener("click", () => switchView(state.view === "admin" ? "student" : "admin"));
        window.addEventListener("hashchange", () => {
            const target = location.hash === "#admin" ? "admin" : "student";
            if (target !== state.view) switchView(target);
        });
        dom["topbar-theme-toggle"].addEventListener("click", toggleTheme);
        dom["sidebar-theme-toggle"].addEventListener("click", toggleTheme);
        dom["global-refresh-btn"].addEventListener("click", async () => {
            await loadSummary();
            if (state.view === "admin" && state.token) await loadAdminData();
        });

        dom["slot-grid"].addEventListener("click", (e) => {
            const btn = e.target.closest("[data-slot]");
            if (!btn || btn.disabled) return;
            state.selectedSlot = btn.dataset.slot;
            setFieldError("timeSlot", "");
            renderSlotGrid();
        });

        dom["reservation-form"].addEventListener("submit", submitReservation);
        ["firstName", "lastName", "email", "grade"].forEach((f) => {
            dom[f].addEventListener("input", () => setFieldError(f, ""));
        });
        dom["cancel-form"].addEventListener("submit", submitCancelRequest);

        dom["admin-login-form"].addEventListener("submit", adminLogin);
        dom["toggle-password-btn"].addEventListener("click", () => {
            dom.adminPassword.type = dom.adminPassword.type === "password" ? "text" : "password";
        });
        dom["admin-logout-btn"].addEventListener("click", adminLogout);
        dom["admin-refresh-btn"].addEventListener("click", () => loadAdminData());
        dom["reset-all-btn"].addEventListener("click", () => confirmAction(
            "Bütün Rezervləri Sıfırla",
            "Bütün rezervasiyalar (tarixçə daxil) silinəcək. Davam etmək istəyirsiniz?",
            "Sıfırla",
            () => adminAction(API.RESERVATIONS, "DELETE")
        ));
        dom["admin-schedule-tbody"].addEventListener("click", handleTableAction);
        dom["admin-history-tbody"].addEventListener("click", handleTableAction);
        dom["block-form"].addEventListener("submit", submitBlock);
        dom["blocked-list"].addEventListener("click", (e) => {
            const btn = e.target.closest("[data-unblock]");
            if (!btn) return;
            adminAction(`${API.BLOCKED}/${btn.dataset.unblock}`, "DELETE");
        });
        dom.statusOptions.forEach((btn) => btn.addEventListener("click", () => {
            state.selectedStatus = btn.dataset.status;
            renderStatusSelector();
        }));
        dom["save-status-btn"].addEventListener("click", saveStatus);

        dom["modal-cancel-btn"].addEventListener("click", closeModal);
        dom["confirm-modal"].addEventListener("click", (e) => { if (e.target === dom["confirm-modal"]) closeModal(); });
        dom["modal-confirm-btn"].addEventListener("click", async () => {
            const cb = state.modalCallback;
            closeModal();
            if (cb) await cb();
        });
        document.addEventListener("keydown", (e) => {
            if (e.key === "Escape") { closeModal(); toggleSidebar(false); }
        });
    }

    function toggleSidebar(open) {
        dom.sidebar.classList.toggle("open", open);
        dom["sidebar-backdrop"].classList.toggle("open", open);
    }

    async function switchView(view) {
        state.view = view;
        toggleSidebar(false);
        const isStudent = view === "student";
        dom["nav-student"].classList.toggle("active", isStudent);
        dom["nav-admin"].classList.toggle("active", !isStudent);
        dom["view-student"].classList.toggle("active", isStudent);
        dom["view-admin"].classList.toggle("active", !isStudent);

        if (isStudent) {
            if (location.hash === "#admin") history.replaceState(null, "", location.pathname);
            dom["topbar-title"].textContent = "Stadion Rezervasiyası";
            dom["topbar-subtitle"].textContent = "Saatlıq stadion rezervasiyası (09:00 – 17:00)";
            await loadSummary();
        } else {
            if (location.hash !== "#admin") history.replaceState(null, "", "#admin");
            dom["topbar-subtitle"].textContent = "Rezervasiyaların təsdiqi və idarəedilməsi";
            await renderAdminView();
        }
        updateAdminNav();
    }

    /* ---------- API ---------- */
    async function api(url, options = {}) {
        const headers = { Accept: "application/json" };
        if (options.body) headers["Content-Type"] = "application/json";
        if (options.auth && state.token) headers.Authorization = `Bearer ${state.token}`;

        const res = await fetch(url, { method: options.method || "GET", body: options.body, headers });
        const isJson = (res.headers.get("content-type") || "").includes("application/json");
        const data = isJson ? await res.json() : null;

        if (!res.ok) {
            if (res.status === 401 && options.auth) {
                clearSession();
                updateAdminNav();
                if (state.view === "admin") renderAdminView();
            }
            const err = new Error((data && data.message) || "Serverlə əlaqədə xəta baş verdi.");
            err.fieldErrors = data && data.fieldErrors;
            throw err;
        }
        return data;
    }

    /* ---------- Şagird bölməsi ---------- */
    async function loadSummary(silent = false) {
        try {
            state.summary = await api(API.SUMMARY);
            renderSummary();
        } catch (err) {
            if (!silent) toast(err.message, "error");
        }
    }

    function statusMod(status) {
        return status === "MAINTENANCE" ? "maintenance" : status === "CLOSED" ? "closed" : "open";
    }

    function renderSummary() {
        const s = state.summary;
        if (!s) return;
        const mod = statusMod(s.status);
        const used = s.totalSlots - s.availableSlots;

        [["topbar-status-pill", "topbar-status-label"], ["hero-status-pill", "hero-status-label"]].forEach(([p, l]) => {
            dom[p].className = `status-pill status-pill--${mod}` + (p === "topbar-status-pill" ? " topbar-status-pill" : "");
            dom[l].textContent = s.statusLabel;
        });
        dom["sidebar-status-dot"].className = `status-dot status-dot--${mod}`;
        dom["sidebar-status-text"].textContent = s.statusLabel;
        dom["sidebar-spots-text"].textContent = `${s.availableSlots} / ${s.totalSlots} boş saat`;
        dom["sidebar-progress-fill"].style.width = `${Math.round((used / s.totalSlots) * 100)}%`;

        if (s.status !== "OPEN") {
            dom["hero-status-desc"].textContent = s.statusDescription;
        } else {
            dom["hero-status-desc"].textContent = "Boş saatı seçin, məlumatlarınızı daxil edin. Rezervasiya müəllim tərəfindən təsdiqləndikdən sonra qüvvəyə minir.";
        }
        dom["hero-status-note"].classList.toggle("hidden", !s.statusNote);
        dom["hero-status-note"].textContent = s.statusNote ? `Admin qeydi: ${s.statusNote}` : "";

        dom["free-slots-number"].textContent = s.availableSlots;
        dom["total-slots-number"].textContent = s.totalSlots;
        dom["approved-count-number"].textContent = s.approvedSlots;
        dom["pending-count-number"].textContent = s.pendingSlots + s.cancelRequestedSlots;

        dom["slot-segments"].innerHTML = s.slots.map((slot) => {
            let cls = "slot-segment";
            if (slot.slotStatus === "APPROVED" || slot.slotStatus === "CANCEL_REQUESTED") cls += " slot-segment--filled";
            if (slot.slotStatus === "PENDING") cls += " slot-segment--pending";
            return `<span class="${cls}" title="${esc(slot.label)}"></span>`;
        }).join("");

        if (state.selectedSlot) {
            const sel = s.slots.find((x) => x.slot === state.selectedSlot);
            if (!sel || !sel.available) state.selectedSlot = null;
        }
        renderSlotGrid();
        renderFormAvailability();
        if (state.token) renderKpis();
    }

    function renderSlotGrid() {
        const s = state.summary;
        if (!s) return;
        dom["slot-grid"].innerHTML = s.slots.map((slot) => {
            let cls = "slot-btn";
            let sub;
            if (slot.slotStatus === "AVAILABLE") {
                cls += slot.available ? " slot-btn--free" : " slot-btn--taken";
                sub = slot.available ? "Boşdur" : "Bağlıdır";
            } else if (slot.slotStatus === "PENDING") {
                cls += " slot-btn--pending";
                sub = `Təsdiq gözləyir · ${slot.studentGrade || ""}`;
            } else {
                cls += " slot-btn--taken";
                sub = `${slot.slotStatusLabel} · ${slot.studentGrade || ""}`;
            }
            if (slot.slot === state.selectedSlot) cls += " slot-btn--selected";
            return `<button type="button" class="${cls}" data-slot="${slot.slot}" ${slot.available ? "" : "disabled"}>
                        <strong>${esc(slot.label)}</strong><small>${esc(sub)}</small>
                    </button>`;
        }).join("");

        const box = dom["selected-slot-box"];
        const sel = s.slots.find((x) => x.slot === state.selectedSlot);
        box.textContent = sel ? `Seçilmiş saat: ${sel.label}` : "Saat seçilməyib — yuxarıdan boş saat seçin";
        box.classList.toggle("selected-slot-box--active", Boolean(sel));
    }

    function renderFormAvailability() {
        const s = state.summary;
        const badge = dom["form-state-badge"];
        const alertBox = dom["registration-closed-alert"];
        if (s.registrationOpen) {
            badge.className = "badge badge--green";
            badge.textContent = "Rezervasiya Açıqdır";
            alertBox.classList.add("hidden");
            dom["reservation-form"].classList.remove("hidden");
            return;
        }
        dom["reservation-form"].classList.add("hidden");
        alertBox.classList.remove("hidden");
        if (s.status !== "OPEN") {
            badge.className = s.status === "MAINTENANCE" ? "badge badge--amber" : "badge badge--red";
            badge.textContent = s.statusLabel;
            dom["closed-state-title"].textContent = `Stadion hazırda "${s.statusLabel}" statusundadır`;
            dom["closed-state-message"].textContent = s.statusNote || s.statusDescription;
        } else {
            badge.className = "badge badge--red";
            badge.textContent = "Bütün saatlar doludur";
            dom["closed-state-title"].textContent = "Bu gün üçün bütün saatlar tutulub";
            dom["closed-state-message"].textContent = "Saat boşaldıqda (ləğv və ya rədd olunduqda) rezervasiya yenidən açılacaq.";
        }
    }

    function isSchoolEmail(email) {
        return /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(email)
            && email.split("@")[1] === EMAIL_DOMAIN;
    }

    function setFieldError(field, msg) {
        const input = dom[field];
        const errEl = $(`error-${field}`);
        if (input) input.classList.toggle("is-invalid", Boolean(msg));
        if (errEl) errEl.textContent = msg || "";
        if (!msg) dom["form-global-error"].classList.add("hidden");
    }

    async function submitReservation(e) {
        e.preventDefault();
        const payload = {
            timeSlot: state.selectedSlot,
            firstName: dom.firstName.value.trim(),
            lastName: dom.lastName.value.trim(),
            email: dom.email.value.trim().toLowerCase(),
            grade: dom.grade.value.trim()
        };

        const errors = {};
        if (!payload.timeSlot) errors.timeSlot = "Zəhmət olmasa boş saat seçin";
        if (payload.firstName.length < 2) errors.firstName = "Ad ən azı 2 simvol olmalıdır";
        if (payload.lastName.length < 2) errors.lastName = "Soyad ən azı 2 simvol olmalıdır";
        if (!isSchoolEmail(payload.email)) errors.email = `Yalnız @${EMAIL_DOMAIN} məktəb ünvanı qəbul olunur`;
        if (!payload.grade) errors.grade = "Sinif sahəsi məcburidir";

        ["timeSlot", "firstName", "lastName", "email", "grade"].forEach((f) => setFieldError(f, errors[f] || ""));
        if (Object.keys(errors).length) {
            toast("Zəhmət olmasa formdakı xətaları düzəldin.", "warning");
            return;
        }

        setSubmitting(true);
        try {
            const res = await api(API.RESERVE, { method: "POST", body: JSON.stringify(payload) });
            dom["reservation-form"].reset();
            state.selectedSlot = null;
            toast(`${res.fullName}: ${res.timeSlotLabel} rezervasiyası göndərildi. Müəllim təsdiqi gözlənilir.`, "success");
            await loadSummary();
        } catch (err) {
            if (err.fieldErrors) Object.entries(err.fieldErrors).forEach(([f, m]) => setFieldError(f, m));
            dom["form-global-error"].textContent = err.message;
            dom["form-global-error"].classList.remove("hidden");
            toast(err.message, "error");
            await loadSummary(true);
        } finally {
            setSubmitting(false);
        }
    }

    function setSubmitting(loading) {
        dom["submit-reservation-btn"].disabled = loading;
        dom["submit-spinner"].classList.toggle("hidden", !loading);
        dom["submit-btn-text"].textContent = loading ? "Göndərilir..." : "Rezervasiya Göndər";
    }

    async function submitCancelRequest(e) {
        e.preventDefault();
        const errBox = dom["cancel-global-error"];
        errBox.classList.add("hidden");
        const payload = {
            firstName: dom.cancelFirstName.value.trim(),
            lastName: dom.cancelLastName.value.trim(),
            email: dom.cancelEmail.value.trim().toLowerCase(),
            reason: dom.cancelReason.value.trim()
        };

        let msg = "";
        if (payload.firstName.length < 2 || payload.lastName.length < 2) msg = "Ad və soyad daxil edilməlidir.";
        else if (!isSchoolEmail(payload.email)) msg = `Yalnız @${EMAIL_DOMAIN} məktəb ünvanı qəbul olunur.`;
        else if (payload.reason.length < 3) msg = "Ləğv səbəbini yazın.";
        if (msg) {
            errBox.textContent = msg;
            errBox.classList.remove("hidden");
            return;
        }

        dom["cancel-submit-btn"].disabled = true;
        try {
            const res = await api(API.CANCEL_REQ, { method: "POST", body: JSON.stringify(payload) });
            dom["cancel-form"].reset();
            toast(`${res.timeSlotLabel} üçün ləğv müraciətiniz adminə göndərildi. Müəllim təsdiqi gözlənilir.`, "success");
            await loadSummary();
        } catch (err) {
            errBox.textContent = err.message;
            errBox.classList.remove("hidden");
            toast(err.message, "error");
        } finally {
            dom["cancel-submit-btn"].disabled = false;
        }
    }

    /* ---------- Admin girişi ---------- */
    function clearSession() {
        state.token = null;
        state.username = null;
        sessionStorage.removeItem(KEYS.TOKEN);
        sessionStorage.removeItem(KEYS.USER);
    }

    function updateAdminNav() {
        const loggedIn = Boolean(state.token);
        dom["nav-admin-label"].textContent = loggedIn ? "Admin Paneli" : "Admin Girişi";
        dom["nav-admin-badge"].classList.toggle("hidden", !loggedIn);
        dom["topbar-admin-btn-label"].textContent = state.view === "admin"
            ? "Rezervasiya"
            : (loggedIn ? "Admin Paneli" : "Admin Girişi");
        if (state.view === "admin") {
            dom["topbar-title"].textContent = loggedIn ? "Admin Paneli" : "Admin Girişi";
        }
    }

    async function renderAdminView() {
        const loggedIn = Boolean(state.token);
        dom["admin-login-section"].classList.toggle("hidden", loggedIn);
        dom["admin-dashboard-section"].classList.toggle("hidden", !loggedIn);
        updateAdminNav();
        if (loggedIn) {
            dom["admin-username-display"].textContent = state.username || "";
            await loadAdminData();
        }
    }

    async function adminLogin(e) {
        e.preventDefault();
        const errBox = dom["admin-login-error"];
        errBox.classList.add("hidden");
        const username = dom.adminUsername.value.trim();
        const password = dom.adminPassword.value;
        if (!username || !password) {
            errBox.textContent = "İstifadəçi adı və şifrə daxil edilməlidir.";
            errBox.classList.remove("hidden");
            return;
        }

        dom["admin-login-btn"].disabled = true;
        dom["admin-login-spinner"].classList.remove("hidden");
        try {
            const res = await api(API.LOGIN, { method: "POST", body: JSON.stringify({ username, password }) });
            state.token = res.token;
            state.username = res.username;
            sessionStorage.setItem(KEYS.TOKEN, res.token);
            sessionStorage.setItem(KEYS.USER, res.username);
            dom["admin-login-form"].reset();
            toast(res.message, "success");
            await renderAdminView();
        } catch (err) {
            errBox.textContent = err.message;
            errBox.classList.remove("hidden");
        } finally {
            dom["admin-login-btn"].disabled = false;
            dom["admin-login-spinner"].classList.add("hidden");
        }
    }

    async function adminLogout() {
        try { await api(API.LOGOUT, { method: "POST", auth: true }); } catch { /* ignore */ }
        clearSession();
        toast("Admin sessiyasından çıxış edildi.", "success");
        await renderAdminView();
    }

    /* ---------- Admin məlumatları ---------- */
    async function loadAdminData(silent = false) {
        if (!state.token) return;
        try {
            const [summary, schedule, history, blocked] = await Promise.all([
                api(API.SUMMARY),
                api(API.SCHEDULE, { auth: true }),
                api(API.RESERVATIONS, { auth: true }),
                api(API.BLOCKED, { auth: true })
            ]);
            state.summary = summary;
            state.schedule = schedule;
            state.history = history;
            state.blocked = blocked;
            renderSummary();
            renderSchedule();
            renderHistory();
            renderBlocked();
            if (!silent) {
                state.selectedStatus = summary.status;
                renderStatusSelector();
                if (document.activeElement !== dom.adminStatusNote) dom.adminStatusNote.value = summary.statusNote || "";
            }
        } catch (err) {
            if (!silent) toast(err.message, "error");
        }
    }

    function renderKpis() {
        const s = state.summary;
        dom["kpi-free"].textContent = s.availableSlots;
        dom["kpi-pending"].textContent = s.pendingSlots;
        dom["kpi-cancel"].textContent = s.cancelRequestedSlots;
        dom["kpi-blocked"].textContent = state.blocked.length;
    }

    function badge(status, label) {
        return `<span class="status-badge status-badge--${status}">${esc(label)}</span>`;
    }

    function actionButtons(item, id, email, fullName, blocked) {
        const btns = [];
        if (item === "PENDING") {
            btns.push(`<button class="btn btn--success btn--xs" data-act="approve" data-id="${id}" data-name="${esc(fullName)}">Təsdiqlə</button>`);
            btns.push(`<button class="btn btn--outline-danger btn--xs" data-act="reject" data-id="${id}" data-name="${esc(fullName)}">Rədd et</button>`);
        }
        if (item === "CANCEL_REQUESTED") {
            btns.push(`<button class="btn btn--success btn--xs" data-act="cancel-approve" data-id="${id}" data-name="${esc(fullName)}">Ləğvi təsdiqlə</button>`);
            btns.push(`<button class="btn btn--ghost btn--xs" data-act="cancel-reject" data-id="${id}" data-name="${esc(fullName)}">Ləğvi rədd et</button>`);
        }
        if (!blocked && email) {
            btns.push(`<button class="btn btn--danger btn--xs" data-act="block" data-email="${esc(email)}" data-name="${esc(fullName)}">Blokla</button>`);
        }
        btns.push(`<button class="btn btn--ghost btn--xs" data-act="delete" data-id="${id}" data-name="${esc(fullName)}">Sil</button>`);
        return `<div class="action-group">${btns.join("")}</div>`;
    }

    function renderSchedule() {
        dom["admin-schedule-tbody"].innerHTML = state.schedule.map((row) => {
            if (row.available) {
                return `<tr><td><strong>${esc(row.label)}</strong></td><td class="muted-text" colspan="5">Boşdur</td><td></td></tr>`;
            }
            const blockedTag = row.blocked ? '<span class="blocked-tag">Bloklanıb</span>' : "";
            const reason = row.cancelReason
                ? `${esc(row.cancelReason)}<br><small class="muted-text">${esc(row.cancelRequesterName || "")} · ${esc(fmt(row.cancelRequestedAt))}</small>`
                : '<span class="muted-text">—</span>';
            return `<tr>
                <td><strong>${esc(row.label)}</strong></td>
                <td>${esc(row.fullName)}${blockedTag}</td>
                <td><span class="grade-pill">${esc(row.grade)}</span></td>
                <td>${esc(row.email)}</td>
                <td>${badge(row.reservationStatus, row.statusLabel)}</td>
                <td class="cancel-reason-cell">${reason}</td>
                <td class="td-actions">${actionButtons(row.reservationStatus, row.reservationId, row.email, row.fullName, row.blocked)}</td>
            </tr>`;
        }).join("");
    }

    function renderHistory() {
        if (!state.history.length) {
            dom["admin-history-tbody"].innerHTML = '<tr><td colspan="7" class="table-empty-cell">Hələ heç bir müraciət yoxdur.</td></tr>';
            return;
        }
        dom["admin-history-tbody"].innerHTML = state.history.map((r) => {
            const blockedTag = r.blocked ? '<span class="blocked-tag">Bloklanıb</span>' : "";
            const blockBtn = !r.blocked
                ? `<button class="btn btn--danger btn--xs" data-act="block" data-email="${esc(r.email)}" data-name="${esc(r.fullName)}">Blokla</button>`
                : "";
            return `<tr>
                <td>${esc(r.timeSlotLabel)}</td>
                <td>${esc(r.fullName)}${blockedTag}</td>
                <td><span class="grade-pill">${esc(r.grade)}</span></td>
                <td>${esc(r.email)}</td>
                <td>${badge(r.status, r.statusLabel)}</td>
                <td>${esc(fmt(r.registeredAt))}</td>
                <td class="td-actions"><div class="action-group">${blockBtn}
                    <button class="btn btn--ghost btn--xs" data-act="delete" data-id="${r.id}" data-name="${esc(r.fullName)}">Sil</button></div></td>
            </tr>`;
        }).join("");
    }

    function renderBlocked() {
        renderKpis();
        if (!state.blocked.length) {
            dom["blocked-list"].innerHTML = '<p class="muted-text">Bloklanmış şagird yoxdur.</p>';
            return;
        }
        dom["blocked-list"].innerHTML = state.blocked.map((b) => `
            <div class="blocked-item">
                <div class="blocked-item-info">
                    <strong>${esc(b.email)}</strong>
                    <small>${esc(b.fullName || "")}${b.reason ? " · " + esc(b.reason) : ""} · ${esc(fmt(b.blockedAt))}</small>
                </div>
                <button class="btn btn--ghost btn--xs" data-unblock="${b.id}">Bloku götür</button>
            </div>`).join("");
    }

    function handleTableAction(e) {
        const btn = e.target.closest("[data-act]");
        if (!btn) return;
        const id = btn.dataset.id;
        const name = btn.dataset.name || "";
        const base = `${API.RESERVATIONS}/${id}`;

        switch (btn.dataset.act) {
            case "approve": return adminAction(`${base}/approve`, "POST");
            case "reject": return confirmAction("Rezervasiyanı rədd et", `${name} adlı şagirdin rezervasiyası rədd edilsin?`, "Rədd et", () => adminAction(`${base}/reject`, "POST"));
            case "cancel-approve": return confirmAction("Ləğvi təsdiqlə", `${name} adlı şagirdin rezervasiyası ləğv edilsin və saat boşaldılsın?`, "Təsdiqlə", () => adminAction(`${base}/cancel/approve`, "POST"));
            case "cancel-reject": return adminAction(`${base}/cancel/reject`, "POST");
            case "delete": return confirmAction("Qeydi sil", `${name} adlı şagirdin qeydi tamamilə silinsin?`, "Sil", () => adminAction(base, "DELETE"));
            case "block": return confirmAction(
                "Şagirdi blokla",
                `${btn.dataset.email} ünvanı bloklansın? Aktiv rezervasiyası ləğv olunacaq və bir daha rezerv edə bilməyəcək.`,
                "Blokla",
                () => adminAction(API.BLOCKED, "POST", { email: btn.dataset.email, fullName: name })
            );
            default: return undefined;
        }
    }

    async function submitBlock(e) {
        e.preventDefault();
        const email = dom.blockEmail.value.trim().toLowerCase();
        if (!isSchoolEmail(email)) {
            toast(`Yalnız @${EMAIL_DOMAIN} ünvanı bloklana bilər.`, "warning");
            return;
        }
        const ok = await adminAction(API.BLOCKED, "POST", {
            email,
            fullName: dom.blockFullName.value.trim() || null,
            reason: dom.blockReason.value.trim() || null
        });
        if (ok) dom["block-form"].reset();
    }

    async function adminAction(url, method, body) {
        try {
            const res = await api(url, { method, auth: true, body: body ? JSON.stringify(body) : undefined });
            const msg = res && res.message
                ? res.message
                : res && res.statusLabel
                    ? `${res.fullName}: ${res.statusLabel}`
                    : res && res.email ? `${res.email} bloklandı.` : "Əməliyyat uğurla icra olundu.";
            toast(msg, "success");
            await loadAdminData(true);
            return true;
        } catch (err) {
            toast(err.message, "error");
            return false;
        }
    }

    function renderStatusSelector() {
        dom.statusOptions.forEach((btn) => btn.classList.toggle("selected", btn.dataset.status === state.selectedStatus));
    }

    async function saveStatus() {
        dom["save-status-btn"].disabled = true;
        try {
            const res = await api(API.STATUS, {
                method: "PUT",
                auth: true,
                body: JSON.stringify({ status: state.selectedStatus, statusNote: dom.adminStatusNote.value.trim() || null })
            });
            state.summary = res;
            renderSummary();
            toast(`Stadion statusu "${res.statusLabel}" olaraq yeniləndi.`, "success");
        } catch (err) {
            toast(err.message, "error");
        } finally {
            dom["save-status-btn"].disabled = false;
        }
    }

    /* ---------- Modal və bildirişlər ---------- */
    function confirmAction(title, message, label, cb) {
        dom["modal-title"].textContent = title;
        dom["modal-message"].textContent = message;
        dom["modal-confirm-btn"].textContent = label;
        state.modalCallback = cb;
        dom["confirm-modal"].classList.remove("hidden");
    }

    function closeModal() {
        dom["confirm-modal"].classList.add("hidden");
        state.modalCallback = null;
    }

    function toast(message, type = "success") {
        const el = document.createElement("div");
        el.className = `toast toast--${type}`;
        el.innerHTML = `<span>${esc(message)}</span><button type="button" class="toast-close" aria-label="Bağla">&times;</button>`;
        const remove = () => el.remove();
        el.querySelector(".toast-close").addEventListener("click", remove);
        dom["toast-container"].appendChild(el);
        setTimeout(remove, 5000);
    }

    function fmt(iso) {
        if (!iso) return "-";
        const d = new Date(iso);
        if (Number.isNaN(d.getTime())) return iso;
        const p = (n) => String(n).padStart(2, "0");
        return `${p(d.getDate())}.${p(d.getMonth() + 1)}.${d.getFullYear()} ${p(d.getHours())}:${p(d.getMinutes())}`;
    }

    function esc(str) {
        return String(str ?? "")
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }
})();
