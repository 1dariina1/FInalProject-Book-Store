const AGE_GROUPS = ["CHILD", "TEEN", "ADULT", "OTHER"];
const LANGUAGES = ["ENGLISH", "SPANISH", "FRENCH", "GERMAN", "JAPANESE", "UKRAINIAN", "OTHER"];

const app = () => document.getElementById("app");

function esc(value) {
    if (value === null || value === undefined) return "";
    return String(value)
        .replaceAll("&", "&amp;").replaceAll("<", "&lt;").replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;").replaceAll("'", "&#39;");
}

function money(value) {
    if (value === null || value === undefined) return "-";
    return Number(value).toFixed(2);
}

function toast(message, type) {
    const el = document.getElementById("toast");
    el.textContent = message;
    el.className = "toast " + (type || "");
    setTimeout(() => el.classList.add("hidden"), 3200);
}

function handleError(err) {
    if (err && err.fieldErrors && Object.keys(err.fieldErrors).length) {
        for (const [field, msg] of Object.entries(err.fieldErrors)) {
            const holder = document.querySelector(`[data-error-for="${field}"]`);
            if (holder) holder.textContent = msg;
        }
        const first = err.body && err.body.message ? err.body.message : t("error.validation");
        toast(first, "error");
    } else {
        toast((err && err.message) || "Error", "error");
    }
}

const _EYE_OPEN = `<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>`;
const _EYE_OFF = `<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>`;

function togglePw(btn) {
    const input = btn.previousElementSibling;
    const show = input.type === "password";
    input.type = show ? "text" : "password";
    btn.innerHTML = show ? _EYE_OFF : _EYE_OPEN;
}

function pwInput(name) {
    return `<div class="pw-wrapper"><input name="${name}" type="password" required/><button type="button" class="pw-toggle" onclick="togglePw(this)" aria-label="Toggle password visibility">${_EYE_OPEN}</button></div>`;
}

function clearFieldErrors() {
    document.querySelectorAll(".field-error").forEach(e => e.textContent = "");
    const fe = document.querySelector(".form-error");
    if (fe) fe.textContent = "";
}

const Cart = {
    get items() {
        const raw = localStorage.getItem("bs_cart");
        return raw ? JSON.parse(raw) : [];
    },
    set items(v) { localStorage.setItem("bs_cart", JSON.stringify(v)); },
    add(name, price) {
        const items = this.items;
        const found = items.find(i => i.bookName === name);
        if (found) found.quantity += 1;
        else items.push({ bookName: name, price, quantity: 1 });
        this.items = items;
    },
    setQty(name, qty) {
        const items = this.items.map(i => i.bookName === name ? { ...i, quantity: qty } : i)
            .filter(i => i.quantity > 0);
        this.items = items;
    },
    remove(name) { this.items = this.items.filter(i => i.bookName !== name); },
    clear() { localStorage.removeItem("bs_cart"); },
    count() { return this.items.reduce((s, i) => s + i.quantity, 0); },
    total() { return this.items.reduce((s, i) => s + i.quantity * (i.price || 0), 0); }
};

function renderNavbar() {
    const nav = document.getElementById("navbar");
    const lang = getLang();
    const links = [];

    if (Auth.isLoggedIn()) {
        links.push(`<a href="#/books">${t("nav.books")}</a>`);
        if (Auth.isCustomer()) {
            links.push(`<a href="#/cart">${t("nav.cart")} (${Cart.count()})</a>`);
            links.push(`<a href="#/orders">${t("nav.orders")}</a>`);
            links.push(`<a href="#/profile">${t("nav.profile")}</a>`);
        }
        if (Auth.isEmployee()) {
            links.push(`<a href="#/orders">${t("nav.orders")}</a>`);
            links.push(`<a href="#/clients">${t("nav.clients")}</a>`);
            links.push(`<a href="#/stats">${t("nav.stats")}</a>`);
        }
        if (Auth.isAdmin()) {
            links.push(`<a href="#/employees">${t("nav.employees")}</a>`);
        }
    }

    const userPart = Auth.isLoggedIn()
        ? `<span class="user-chip">${esc(Auth.user.name)}</span>
           <a href="#/logout" class="btn small secondary">${t("nav.logout")}</a>`
        : `<a href="#/login" class="btn small secondary">${t("nav.login")}</a>
           <a href="#/register" class="btn small">${t("nav.register")}</a>`;

    nav.className = "nav";
    nav.innerHTML = `
        <div class="nav-inner">
            <a href="#/books" class="brand">📚 ${t("app.title")}</a>
            <div class="nav-links">${links.join("")}</div>
            <div class="nav-right">
                <span class="lang-switch">
                    <button data-lang="en" class="${lang === "en" ? "active" : ""}">EN</button>
                    <button data-lang="uk" class="${lang === "uk" ? "active" : ""}">UK</button>
                </span>
                ${userPart}
            </div>
        </div>`;

    nav.querySelectorAll(".lang-switch button").forEach(btn => {
        btn.onclick = () => { setLang(btn.dataset.lang); render(); };
    });
}

function requireAuth() {
    if (!Auth.isLoggedIn()) { location.hash = "#/login"; return false; }
    return true;
}

async function viewLogin() {
    if (Auth.isLoggedIn()) { location.hash = "#/books"; return; }
    app().innerHTML = `
        <div class="auth-wrapper card">
            <h1>${t("login.title")}</h1>
            <p class="form-error"></p>
            <form id="login-form" novalidate>
                <label>${t("login.email")}</label>
                <input name="email" type="email" required/>
                <div class="field-error" data-error-for="email"></div>
                <label>${t("login.password")}</label>
                ${pwInput("password")}
                <div class="field-error" data-error-for="password"></div>
                <br/>
                <button class="btn" type="submit">${t("login.submit")}</button>
            </form>
            <p class="muted">${t("login.noAccount")}
                <a href="#/register">${t("login.registerLink")}</a></p>
        </div>`;

    document.getElementById("login-form").onsubmit = async (e) => {
        e.preventDefault();
        clearFieldErrors();
        const f = e.target;
        try {
            const res = await Api.login(f.email.value.trim(), f.password.value);
            Auth.save(res);
            location.hash = "#/books";
        } catch (err) { handleError(err); }
    };
}

async function viewRegister() {
    if (Auth.isLoggedIn()) { location.hash = "#/books"; return; }
    app().innerHTML = `
        <div class="auth-wrapper card">
            <h1>${t("register.title")}</h1>
            <p class="form-error"></p>
            <form id="reg-form" novalidate>
                <label>${t("register.name")}</label>
                <input name="name" required/>
                <div class="field-error" data-error-for="name"></div>
                <label>${t("register.email")}</label>
                <input name="email" type="email" required/>
                <div class="field-error" data-error-for="email"></div>
                <label>${t("register.password")}</label>
                ${pwInput("password")}
                <div class="field-error" data-error-for="password"></div>
                <small class="muted">${t("register.passwordHint")}</small>
                <label>${t("register.confirm")}</label>
                ${pwInput("confirmPassword")}
                <div class="field-error" data-error-for="confirmPassword"></div>
                <br/>
                <button class="btn" type="submit">${t("register.submit")}</button>
            </form>
            <p class="muted">${t("register.hasAccount")}
                <a href="#/login">${t("register.loginLink")}</a></p>
        </div>`;

    document.getElementById("reg-form").onsubmit = async (e) => {
        e.preventDefault();
        clearFieldErrors();
        const f = e.target;
        if (f.password.value !== f.confirmPassword.value) {
            document.querySelector('[data-error-for="confirmPassword"]').textContent = t("register.passwordsNoMatch");
            return;
        }
        try {
            const res = await Api.register({
                name: f.name.value.trim(),
                email: f.email.value.trim(),
                password: f.password.value,
                confirmPassword: f.confirmPassword.value
            });
            Auth.save(res);
            location.hash = "#/books";
        } catch (err) {
            const msg = err && err.message ? err.message.toLowerCase() : "";
            if (msg.includes("password") || msg.includes("match")) {
                document.querySelector('[data-error-for="confirmPassword"]').textContent = t("register.passwordsNoMatch");
            } else {
                handleError(err);
            }
        }
    };
}

let booksState = { query: "", page: 0, sort: "name", dir: "asc" };

async function viewBooks() {
    if (!requireAuth()) return;
    app().innerHTML = `<div class="card">${t("common.loading")}</div>`;
    let pageData;
    try {
        pageData = await Api.books(booksState.query, booksState.page, 8, booksState.sort, booksState.dir);
    } catch (err) { handleError(err); return; }

    const addBtn = Auth.isEmployee()
        ? `<a href="#/books/new" class="btn">${t("books.add")}</a>` : "";

    const cards = (pageData.content || []).map(b => {
        const actions = Auth.isCustomer()
            ? `<button class="btn small" data-add="${esc(b.name)}" data-price="${b.price}">${t("books.addToCart")}</button>`
            : `<a class="btn small secondary" href="#/books/edit/${encodeURIComponent(b.name)}">${t("books.edit")}</a>
               <button class="btn small danger" data-del="${esc(b.name)}">${t("books.delete")}</button>`;
        return `
            <div class="card book-card">
                <h3>${esc(b.name)}</h3>
                <div class="meta">${esc(b.author)} · ${esc(b.genre)}</div>
                <div class="meta">${t("books.language")}: ${esc(b.language)} · ${esc(b.ageGroup)}</div>
                <div class="price">$${money(b.price)}</div>
                <div class="spacer"></div>
                <div class="row">${actions}</div>
            </div>`;
    }).join("");

    const totalPages = pageData.totalPages || 1;
    app().innerHTML = `
        <div class="row between">
            <h1>${t("books.title")}</h1>
            ${addBtn}
        </div>
        <form class="search-bar" id="search-form">
            <input name="q" placeholder="${t("books.search")}" value="${esc(booksState.query)}"/>
            <select name="sort">
                <option value="name" ${booksState.sort === "name" ? "selected" : ""}>${t("books.sortName")}</option>
                <option value="price" ${booksState.sort === "price" ? "selected" : ""}>${t("books.sortPrice")}</option>
                <option value="author" ${booksState.sort === "author" ? "selected" : ""}>${t("books.sortAuthor")}</option>
            </select>
            <button type="button" id="dir-btn" class="btn small secondary">${booksState.dir === "asc" ? t("books.sortAsc") : t("books.sortDesc")}</button>
            <button class="btn" type="submit">${t("books.searchBtn")}</button>
        </form>
        <div class="grid">${cards || `<p class="muted">${t("books.empty")}</p>`}</div>
        <div class="pagination">
            <button class="btn small secondary" id="prev" ${booksState.page <= 0 ? "disabled" : ""}>${t("common.prev")}</button>
            <span>${t("common.page")} ${booksState.page + 1} ${t("common.of")} ${totalPages}</span>
            <button class="btn small secondary" id="next" ${booksState.page >= totalPages - 1 ? "disabled" : ""}>${t("common.next")}</button>
        </div>`;

    document.getElementById("search-form").onsubmit = (e) => {
        e.preventDefault();
        booksState.query = e.target.q.value.trim();
        booksState.sort = e.target.sort.value;
        booksState.page = 0;
        viewBooks();
    };
    document.getElementById("dir-btn").onclick = () => {
        booksState.dir = booksState.dir === "asc" ? "desc" : "asc";
        booksState.page = 0;
        viewBooks();
    };
    const prev = document.getElementById("prev");
    const next = document.getElementById("next");
    if (prev) prev.onclick = () => { booksState.page--; viewBooks(); };
    if (next) next.onclick = () => { booksState.page++; viewBooks(); };

    app().querySelectorAll("[data-add]").forEach(btn => {
        btn.onclick = () => {
            Cart.add(btn.dataset.add, Number(btn.dataset.price));
            renderNavbar();
            toast(t("books.addToCart") + " ✓", "success");
        };
    });
    app().querySelectorAll("[data-del]").forEach(btn => {
        btn.onclick = async () => {
            try {
                await Api.deleteBook(btn.dataset.del);
                toast(t("common.deleted"), "success");
                viewBooks();
            } catch (err) {
                if (err.status === 409 && err.body && err.body.dependencies) {
                    showBookDependencyModal(btn.dataset.del, err.body.dependencies);
                } else {
                    handleError(err);
                }
            }
        };
    });
}

function showBookDependencyModal(bookName, orders) {
    const existing = document.getElementById("dep-modal");
    if (existing) existing.remove();

    const rows = orders.map(o =>
        `<li>${t("books.orderId")}${o.orderId} — ${esc(o.clientEmail)} — ${o.orderDate.substring(0, 10)}</li>`
    ).join("");

    const modal = document.createElement("div");
    modal.id = "dep-modal";
    modal.className = "modal-overlay";
    modal.innerHTML = `
        <div class="modal-box card">
            <h3>${t("books.deleteWithOrders")}</h3>
            <ul>${rows}</ul>
            <div class="row">
                <button class="btn secondary" id="dep-cancel">${t("form.cancel")}</button>
                <button class="btn danger" id="dep-confirm">${t("books.deleteAnyway")}</button>
            </div>
        </div>`;
    document.body.appendChild(modal);

    document.getElementById("dep-cancel").onclick = () => modal.remove();
    document.getElementById("dep-confirm").onclick = async () => {
        modal.remove();
        try {
            await Api.deleteBook(bookName, true);
            toast(t("common.deleted"), "success");
            viewBooks();
        } catch (err) { handleError(err); }
    };
}

function showEmployeeDependencyModal(email, orders) {
    const existing = document.getElementById("emp-dep-modal");
    if (existing) existing.remove();

    const rows = orders.map(o =>
        `<li>${t("employees.orderId")}${o.orderId} — ${esc(o.clientEmail)} — ${(o.orderDate || "").substring(0, 10)}</li>`
    ).join("");

    const modal = document.createElement("div");
    modal.id = "emp-dep-modal";
    modal.className = "modal-overlay";
    modal.innerHTML = `
        <div class="modal-box card">
            <h3>${t("employees.deleteWithOrders")}</h3>
            <ul>${rows}</ul>
            <div class="row">
                <button class="btn secondary" id="emp-dep-cancel">${t("form.cancel")}</button>
                <button class="btn danger" id="emp-dep-confirm">${t("employees.deleteAnyway")}</button>
            </div>
        </div>`;
    document.body.appendChild(modal);

    document.getElementById("emp-dep-cancel").onclick = () => modal.remove();
    document.getElementById("emp-dep-confirm").onclick = async () => {
        modal.remove();
        try {
            await Api.deleteEmployee(email, true);
            toast(t("common.deleted"), "success");
            viewEmployees();
        } catch (err) { handleError(err); }
    };
}

function bookFormHtml(book) {
    const opt = (arr, sel) => arr.map(v => `<option value="${v}" ${v === sel ? "selected" : ""}>${v}</option>`).join("");
    book = book || {};
    return `
        <label>${t("books.name")}</label>
        <input name="name" value="${esc(book.name)}" required/>
        <div class="field-error" data-error-for="name"></div>
        <label>${t("books.author")}</label>
        <input name="author" value="${esc(book.author)}" required/>
        <div class="field-error" data-error-for="author"></div>
        <label>${t("books.genre")}</label>
        <input name="genre" value="${esc(book.genre)}" required/>
        <div class="field-error" data-error-for="genre"></div>
        <div class="row">
            <div style="flex:1">
                <label>${t("books.ageGroup")}</label>
                <select name="ageGroup">${opt(AGE_GROUPS, book.ageGroup)}</select>
            </div>
            <div style="flex:1">
                <label>${t("books.language")}</label>
                <select name="language">${opt(LANGUAGES, book.language)}</select>
            </div>
        </div>
        <div class="row">
            <div style="flex:1">
                <label>${t("books.price")}</label>
                <input name="price" type="number" step="0.01" min="0" value="${esc(book.price)}" required/>
                <div class="field-error" data-error-for="price"></div>
            </div>
            <div style="flex:1">
                <label>${t("books.pages")}</label>
                <input name="pages" type="number" min="1" value="${esc(book.pages)}" required/>
                <div class="field-error" data-error-for="pages"></div>
            </div>
            <div style="flex:1">
                <label>${t("books.publicationDate")}</label>
                <input name="publicationDate" type="date" value="${esc(book.publicationDate)}" required/>
                <div class="field-error" data-error-for="publicationDate"></div>
            </div>
        </div>
        <label>${t("books.characteristics")}</label>
        <input name="characteristics" value="${esc(book.characteristics)}"/>
        <label>${t("books.description")}</label>
        <textarea name="description">${esc(book.description)}</textarea>
        <div class="field-error" data-error-for="description"></div>`;
}

function collectBookForm(f) {
    return {
        name: f.name.value.trim(),
        author: f.author.value.trim(),
        genre: f.genre.value.trim(),
        ageGroup: f.ageGroup.value,
        language: f.language.value,
        price: f.price.value ? Number(f.price.value) : null,
        pages: f.pages.value ? Number(f.pages.value) : null,
        publicationDate: f.publicationDate.value || null,
        characteristics: f.characteristics.value.trim(),
        description: f.description.value.trim()
    };
}

async function viewBookNew() {
    if (!requireAuth() || !Auth.isEmployee()) { location.hash = "#/books"; return; }
    app().innerHTML = `
        <div class="card">
            <h1>${t("books.add")}</h1>
            <p class="form-error"></p>
            <form id="book-form" novalidate>${bookFormHtml(null)}
                <br/>
                <button class="btn" type="submit">${t("form.create")}</button>
                <a class="btn secondary" href="#/books">${t("form.cancel")}</a>
            </form>
        </div>`;
    document.getElementById("book-form").onsubmit = async (e) => {
        e.preventDefault();
        clearFieldErrors();
        try {
            await Api.addBook(collectBookForm(e.target));
            toast(t("common.saved"), "success");
            location.hash = "#/books";
        } catch (err) { handleError(err); }
    };
}

async function viewBookEdit(name) {
    if (!requireAuth() || !Auth.isEmployee()) { location.hash = "#/books"; return; }
    app().innerHTML = `<div class="card">${t("common.loading")}</div>`;
    let book;
    try {
        const data = await Api.books(name, 0, 50);
        book = (data.content || []).find(b => b.name === name);
        if (!book) throw new ApiError(404, { message: t("books.empty") });
    } catch (err) { handleError(err); return; }

    app().innerHTML = `
        <div class="card">
            <h1>${t("books.edit")}: ${esc(name)}</h1>
            <p class="form-error"></p>
            <form id="book-form" novalidate>${bookFormHtml(book)}
                <br/>
                <button class="btn" type="submit">${t("form.save")}</button>
                <a class="btn secondary" href="#/books">${t("form.cancel")}</a>
            </form>
        </div>`;
    document.getElementById("book-form").onsubmit = async (e) => {
        e.preventDefault();
        clearFieldErrors();
        try {
            await Api.updateBook(name, collectBookForm(e.target));
            toast(t("common.saved"), "success");
            location.hash = "#/books";
        } catch (err) { handleError(err); }
    };
}

async function viewCart() {
    if (!requireAuth() || !Auth.isCustomer()) { location.hash = "#/books"; return; }
    const items = Cart.items;
    if (!items.length) {
        app().innerHTML = `<div class="card"><h1>${t("cart.title")}</h1><p class="muted">${t("cart.empty")}</p></div>`;
        return;
    }

    let balance = null;
    try { const profile = await Api.myProfile(); balance = profile.balance ?? null; } catch (_) {}

    const total = Cart.total();
    const insufficient = balance !== null && total > balance;

    const rows = items.map(i => `
        <tr>
            <td>${esc(i.bookName)}</td>
            <td>$${money(i.price)}</td>
            <td><input type="number" min="0" value="${i.quantity}" data-qty="${esc(i.bookName)}" style="width:80px"/></td>
            <td>$${money(i.price * i.quantity)}</td>
            <td><button class="btn small danger" data-rm="${esc(i.bookName)}">${t("cart.remove")}</button></td>
        </tr>`).join("");

    app().innerHTML = `
        <div class="card">
            <h1>${t("cart.title")}</h1>
            <table>
                <thead><tr>
                    <th>${t("books.name")}</th><th>${t("books.price")}</th>
                    <th>${t("cart.qty")}</th><th>${t("cart.total")}</th><th></th>
                </tr></thead>
                <tbody>${rows}</tbody>
            </table>
            <div class="row between" style="margin-top:16px">
                <div>
                    <strong>${t("cart.total")}: $${money(total)}</strong>
                    ${balance !== null ? `<span class="muted" style="margin-left:16px">${t("cart.balance")}: $${money(balance)}</span>` : ""}
                    ${insufficient ? `<p class="text-danger" style="margin-top:6px">${t("cart.insufficientBalance")}</p>` : ""}
                </div>
                <button class="btn success" id="checkout" ${insufficient ? "disabled" : ""}>${t("cart.checkout")}</button>
            </div>
        </div>`;

    app().querySelectorAll("[data-qty]").forEach(inp => {
        inp.onchange = () => { Cart.setQty(inp.dataset.qty, Number(inp.value)); renderNavbar(); viewCart(); };
    });
    app().querySelectorAll("[data-rm]").forEach(btn => {
        btn.onclick = () => { Cart.remove(btn.dataset.rm); renderNavbar(); viewCart(); };
    });
    document.getElementById("checkout").onclick = async () => {
        try {
            await Api.placeOrder(Cart.items.map(i => ({ bookName: i.bookName, quantity: i.quantity })));
            Cart.clear();
            renderNavbar();
            toast(t("cart.cleared"), "success");
            location.hash = "#/orders";
        } catch (err) { handleError(err); }
    };
}

function orderItemsText(o) {
    return (o.bookItems || []).map(i => `${esc(i.bookName)} ×${i.quantity}`).join(", ");
}

async function viewOrders() {
    if (!requireAuth()) return;
    app().innerHTML = `<div class="card">${t("common.loading")}</div>`;

    if (Auth.isCustomer()) {
        let orders;
        try { orders = await Api.myOrders(); } catch (err) { handleError(err); return; }
        const rows = orders.map(o => `
            <tr>
                <td>${esc((o.orderDate || "").replace("T", " ").substring(0, 16))}</td>
                <td>${orderItemsText(o)}</td>
                <td>$${money(o.price)}</td>
                <td>${o.employeeEmail
                    ? `<span class="badge green">${t("orders.confirmed")}</span>`
                    : `<span class="badge gray">${t("orders.pending")}</span>`}</td>
            </tr>`).join("");
        app().innerHTML = `
            <div class="card">
                <h1>${t("orders.my")}</h1>
                ${orders.length ? `<table><thead><tr>
                    <th>${t("orders.date")}</th><th>${t("orders.items")}</th>
                    <th>${t("orders.total")}</th><th>${t("orders.status")}</th>
                </tr></thead><tbody>${rows}</tbody></table>` : `<p class="muted">${t("orders.empty")}</p>`}
            </div>`;
        return;
    }

    let orders;
    try { orders = await Api.allOrders(); } catch (err) { handleError(err); return; }
    const rows = orders.map(o => `
        <tr>
            <td>${esc((o.orderDate || "").replace("T", " ").substring(0, 16))}</td>
            <td>${esc(o.clientEmail)}</td>
            <td>${orderItemsText(o)}</td>
            <td>$${money(o.price)}</td>
            <td>${o.employeeEmail
                ? `<span class="badge green">${esc(o.employeeEmail)}</span>`
                : `<span class="badge gray">${t("orders.pending")}</span>`}</td>
            <td>${o.employeeEmail ? "" : `<button class="btn small success" data-confirm="${o.id}">${t("orders.confirm")}</button>`}</td>
        </tr>`).join("");

    app().innerHTML = `
        <div class="card">
            <h1>${t("orders.all")}</h1>
            ${orders.length ? `<table><thead><tr>
                <th>${t("orders.date")}</th><th>${t("orders.client")}</th><th>${t("orders.items")}</th>
                <th>${t("orders.total")}</th><th>${t("orders.employee")}</th><th></th>
            </tr></thead><tbody>${rows}</tbody></table>` : `<p class="muted">${t("orders.empty")}</p>`}
        </div>`;

    app().querySelectorAll("[data-confirm]").forEach(btn => {
        btn.onclick = async () => {
            try { await Api.confirmOrder(btn.dataset.confirm); toast(t("orders.confirmed"), "success"); viewOrders(); }
            catch (err) { handleError(err); }
        };
    });
}

async function viewClients() {
    if (!requireAuth() || !Auth.isEmployee()) { location.hash = "#/books"; return; }
    app().innerHTML = `<div class="card">${t("common.loading")}</div>`;
    let clients;
    try { clients = await Api.clients(); } catch (err) { handleError(err); return; }

    const rows = clients.map(c => `
        <tr>
            <td>${esc(c.name)}</td>
            <td>${esc(c.email)}</td>
            <td>$${money(c.balance)}</td>
            <td>${c.blocked
                ? `<span class="badge red">${t("clients.blocked")}</span>`
                : `<span class="badge green">${t("clients.active")}</span>`}</td>
            <td>${c.blocked
                ? `<button class="btn small secondary" data-unblock="${esc(c.email)}">${t("clients.unblock")}</button>`
                : `<button class="btn small danger" data-block="${esc(c.email)}">${t("clients.block")}</button>`}</td>
        </tr>`).join("");

    app().innerHTML = `
        <div class="card">
            <h1>${t("clients.title")}</h1>
            <table><thead><tr>
                <th>${t("clients.name")}</th><th>${t("clients.email")}</th>
                <th>${t("clients.balance")}</th><th>${t("clients.status")}</th><th>${t("clients.actions")}</th>
            </tr></thead><tbody>${rows}</tbody></table>
        </div>`;

    app().querySelectorAll("[data-block]").forEach(btn => {
        btn.onclick = async () => {
            try { await Api.blockClient(btn.dataset.block); toast(t("common.saved"), "success"); viewClients(); }
            catch (err) { handleError(err); }
        };
    });
    app().querySelectorAll("[data-unblock]").forEach(btn => {
        btn.onclick = async () => {
            try { await Api.unblockClient(btn.dataset.unblock); toast(t("common.saved"), "success"); viewClients(); }
            catch (err) { handleError(err); }
        };
    });
}

async function viewEmployees() {
    if (!requireAuth() || !Auth.isAdmin()) { location.hash = "#/books"; return; }
    app().innerHTML = `<div class="card">${t("common.loading")}</div>`;
    let employees;
    try { employees = await Api.employees(); } catch (err) { handleError(err); return; }

    const rows = employees.map(e => `
        <tr>
            <td>${esc(e.name)}</td>
            <td>${esc(e.email)}</td>
            <td>${esc(e.phone)}</td>
            <td>${esc(e.birthDate)}</td>
            <td><button class="btn small danger" data-del="${esc(e.email)}">${t("employees.delete")}</button></td>
        </tr>`).join("");

    app().innerHTML = `
        <div class="card">
            <div class="row between"><h1>${t("employees.title")}</h1></div>
            <table><thead><tr>
                <th>${t("employees.name")}</th><th>${t("employees.email")}</th>
                <th>${t("employees.phone")}</th><th>${t("employees.birthDate")}</th><th>${t("employees.actions")}</th>
            </tr></thead><tbody>${rows}</tbody></table>
        </div>
        <div class="card">
            <h2>${t("employees.add")}</h2>
            <p class="form-error"></p>
            <form id="emp-form" novalidate>
                <label>${t("employees.name")}</label>
                <input name="name" required/>
                <div class="field-error" data-error-for="name"></div>
                <label>${t("employees.email")}</label>
                <input name="email" type="email" required/>
                <div class="field-error" data-error-for="email"></div>
                <label>${t("employees.password")}</label>
                ${pwInput("password")}
                <div class="field-error" data-error-for="password"></div>
                <small class="muted">${t("register.passwordHint")}</small>
                <label>${t("employees.phone")}</label>
                <input name="phone"/>
                <div class="field-error" data-error-for="phone"></div>
                <label>${t("employees.birthDate")}</label>
                <input name="birthDate" type="date"/>
                <div class="field-error" data-error-for="birthDate"></div>
                <br/>
                <button class="btn" type="submit">${t("form.create")}</button>
            </form>
        </div>`;

    app().querySelectorAll("[data-del]").forEach(btn => {
        btn.onclick = async () => {
            if (!confirm(t("employees.confirmDelete"))) return;
            try {
                await Api.deleteEmployee(btn.dataset.del);
                toast(t("common.deleted"), "success");
                viewEmployees();
            } catch (err) {
                if (err.status === 409 && err.body && err.body.dependencies) {
                    showEmployeeDependencyModal(btn.dataset.del, err.body.dependencies);
                } else {
                    handleError(err);
                }
            }
        };
    });

    document.getElementById("emp-form").onsubmit = async (e) => {
        e.preventDefault();
        clearFieldErrors();
        const f = e.target;
        const pwPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$/;
        let valid = true;
        if (!f.name.value.trim()) {
            document.querySelector('[data-error-for="name"]').textContent = t("validation.name.required");
            valid = false;
        }
        if (!f.email.value.trim()) {
            document.querySelector('[data-error-for="email"]').textContent = t("validation.email.required");
            valid = false;
        }
        if (!f.password.value) {
            document.querySelector('[data-error-for="password"]').textContent = t("validation.password.required");
            valid = false;
        } else if (!pwPattern.test(f.password.value)) {
            document.querySelector('[data-error-for="password"]').textContent = t("validation.password.invalid");
            valid = false;
        }
        const phonePattern = /^\+?[\d\s\-\(\)]{7,20}$/;
        if (f.phone.value.trim() && !phonePattern.test(f.phone.value.trim())) {
            document.querySelector('[data-error-for="phone"]').textContent = t("validation.phone.invalid");
            valid = false;
        }
        if (!valid) return;
        try {
            await Api.addEmployee({
                name: f.name.value.trim(),
                email: f.email.value.trim(),
                password: f.password.value,
                phone: f.phone.value.trim() || null,
                birthDate: f.birthDate.value || null
            });
            toast(t("common.saved"), "success");
            viewEmployees();
        } catch (err) { handleError(err); }
    };
}

async function viewProfile() {
    if (!requireAuth() || !Auth.isCustomer()) { location.hash = "#/books"; return; }
    app().innerHTML = `<div class="card">${t("common.loading")}</div>`;
    let me;
    try { me = await Api.myProfile(); } catch (err) { handleError(err); return; }

    app().innerHTML = `
        <div class="card">
            <h1>${t("profile.title")}</h1>
            <p class="form-error"></p>
            <form id="profile-form" novalidate>
                <label>${t("profile.email")}</label>
                <input value="${esc(me.email)}" disabled/>
                <label>${t("profile.name")}</label>
                <input name="name" value="${esc(me.name)}" required/>
                <div class="field-error" data-error-for="name"></div>
                <label>${t("profile.balance")}</label>
                <input value="$${money(me.balance)}" disabled/>
                <br/>
                <button class="btn" type="submit">${t("profile.save")}</button>
            </form>
            <hr/>
            <button class="btn danger" id="del-account">${t("profile.delete")}</button>
        </div>`;

    document.getElementById("profile-form").onsubmit = async (e) => {
        e.preventDefault();
        clearFieldErrors();
        const f = e.target;
        const dto = { email: me.email, name: f.name.value.trim(), balance: me.balance };
        try {
            await Api.updateProfile(dto);
            const u = Auth.user; u.name = dto.name;
            localStorage.setItem("bs_user", JSON.stringify(u));
            toast(t("profile.saved"), "success");
            render();
        } catch (err) { handleError(err); }
    };

    document.getElementById("del-account").onclick = () => {
        const existing = document.getElementById("del-account-modal");
        if (existing) existing.remove();

        const modal = document.createElement("div");
        modal.id = "del-account-modal";
        modal.className = "modal-overlay";
        modal.innerHTML = `
            <div class="modal-box card">
                <h3>${t("profile.confirmDelete")}</h3>
                <p class="muted">${t("profile.confirmDeleteWarning")}</p>
                <div class="row">
                    <button class="btn secondary" id="del-account-cancel">${t("form.cancel")}</button>
                    <button class="btn danger" id="del-account-confirm">${t("profile.confirmDeleteBtn")}</button>
                </div>
            </div>`;
        document.body.appendChild(modal);

        document.getElementById("del-account-cancel").onclick = () => modal.remove();
        document.getElementById("del-account-confirm").onclick = async () => {
            modal.remove();
            try {
                await Api.deleteAccount();
                Auth.clear(); Cart.clear();
                location.hash = "#/login";
            } catch (err) { handleError(err); }
        };
    };
}

async function viewStats() {
    if (!requireAuth() || !Auth.isEmployee()) { location.hash = "#/books"; return; }
    app().innerHTML = `<div class="card">${t("common.loading")}</div>`;
    let stats;
    try { stats = await Api.stats(); } catch (err) { handleError(err); return; }

    const summaryCards = `
        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-value">${stats.totalOrders}</div>
                <div class="stat-label">${t("stats.totalOrders")}</div>
            </div>
            <div class="stat-card green">
                <div class="stat-value">${stats.confirmedOrders}</div>
                <div class="stat-label">${t("stats.confirmed")}</div>
            </div>
            <div class="stat-card gray">
                <div class="stat-value">${stats.pendingOrders}</div>
                <div class="stat-label">${t("stats.pending")}</div>
            </div>
            <div class="stat-card">
                <div class="stat-value">$${money(stats.totalRevenue)}</div>
                <div class="stat-label">${t("stats.revenue")}</div>
            </div>
            <div class="stat-card">
                <div class="stat-value">${stats.totalBooks}</div>
                <div class="stat-label">${t("stats.books")}</div>
            </div>
            <div class="stat-card">
                <div class="stat-value">${stats.totalClients}</div>
                <div class="stat-label">${t("stats.clients")}</div>
            </div>
        </div>`;

    const noData = `<tr><td colspan="4" class="muted" style="text-align:center;padding:16px;">${t("stats.noData")}</td></tr>`;

    const topBooksRows = (stats.topBooks || []).length
        ? stats.topBooks.map((b, i) => `
            <tr>
                <td><span class="badge ${i === 0 ? "green" : "gray"}">${i + 1}</span></td>
                <td>${esc(b.bookName)}</td>
                <td><strong>${b.quantitySold}</strong></td>
            </tr>`).join("")
        : noData;

    const topClientsRows = (stats.topClients || []).length
        ? stats.topClients.map((c, i) => `
            <tr>
                <td><span class="badge ${i === 0 ? "green" : "gray"}">${i + 1}</span></td>
                <td>${esc(c.name)}</td>
                <td class="muted">${esc(c.email)}</td>
                <td><strong>$${money(c.totalSpent)}</strong></td>
            </tr>`).join("")
        : noData;

    const monthNames = ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"];
    const maxRev = Math.max(...(stats.monthlySales || []).map(m => Number(m.revenue)), 1);
    const bars = (stats.monthlySales || []).map((m, i) => {
        const pct = Math.max(Math.round((Number(m.revenue) / maxRev) * 100), 0);
        const label = pct > 20 ? `<span class="chart-bar-val">$${money(m.revenue)}</span>` : "";
        return `
            <div class="chart-bar-wrap">
                <div class="chart-bar" style="height:${pct}%" title="$${money(m.revenue)} · ${m.ordersCount} orders">${label}</div>
                <div class="chart-bar-label">${monthNames[i]}</div>
            </div>`;
    }).join("");

    app().innerHTML = `
        <div class="container">
            <h1>${t("stats.title")}</h1>
            ${summaryCards}
            <div class="row" style="gap:16px;align-items:flex-start;flex-wrap:wrap;">
                <div class="card" style="flex:1;min-width:260px;">
                    <h2>${t("stats.topBooks")}</h2>
                    <table>
                        <thead><tr><th>#</th><th>${t("books.name")}</th><th>${t("stats.sold")}</th></tr></thead>
                        <tbody>${topBooksRows}</tbody>
                    </table>
                </div>
                <div class="card" style="flex:1;min-width:260px;">
                    <h2>${t("stats.topClients")}</h2>
                    <table>
                        <thead><tr><th>#</th><th>${t("clients.name")}</th><th>${t("clients.email")}</th><th>${t("stats.spent")}</th></tr></thead>
                        <tbody>${topClientsRows}</tbody>
                    </table>
                </div>
            </div>
            <div class="card">
                <h2>${t("stats.monthly")}</h2>
                <div class="chart">${bars}</div>
            </div>
        </div>`;
}

function viewLogout() {
    Auth.clear();
    Cart.clear();
    location.hash = "#/login";
}

function viewNotFound() {
    app().innerHTML = `
        <div class="card" style="text-align:center;padding:3rem 2rem;">
            <h1 style="font-size:5rem;margin:0;color:var(--muted);">404</h1>
            <h2>${t("notfound.title")}</h2>
            <p class="muted">${t("notfound.message")}</p>
            <a href="#/books" class="btn" style="display:inline-block;margin-top:1rem;">${t("notfound.back")}</a>
        </div>`;
}

function render() {
    renderNavbar();
    const hash = location.hash || "#/books";
    const parts = hash.replace(/^#\//, "").split("/");
    const route = parts[0];

    switch (route) {
        case "login":     return parts[1] ? viewNotFound() : viewLogin();
        case "register":  return parts[1] ? viewNotFound() : viewRegister();
        case "logout":    return viewLogout();
        case "books":
            if (!parts[1])               return viewBooks();
            if (parts[1] === "new")      return viewBookNew();
            if (parts[1] === "edit")     return viewBookEdit(decodeURIComponent(parts.slice(2).join("/")));
            return viewNotFound();
        case "cart":      return parts[1] ? viewNotFound() : viewCart();
        case "orders":    return parts[1] ? viewNotFound() : viewOrders();
        case "clients":   return parts[1] ? viewNotFound() : viewClients();
        case "employees": return parts[1] ? viewNotFound() : viewEmployees();
        case "stats":     return parts[1] ? viewNotFound() : viewStats();
        case "profile":   return parts[1] ? viewNotFound() : viewProfile();
        default:          return viewNotFound();
    }
}

window.addEventListener("hashchange", render);
window.addEventListener("DOMContentLoaded", () => {
    if (!location.hash) location.hash = Auth.isLoggedIn() ? "#/books" : "#/login";
    render();
});
