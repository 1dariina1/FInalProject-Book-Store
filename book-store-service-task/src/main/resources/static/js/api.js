const TOKEN_KEY = "bs_token";
const USER_KEY = "bs_user";

const Auth = {
    get token() { return localStorage.getItem(TOKEN_KEY); },
    get user() {
        const raw = localStorage.getItem(USER_KEY);
        return raw ? JSON.parse(raw) : null;
    },
    save(authResponse) {
        localStorage.setItem(TOKEN_KEY, authResponse.token);
        localStorage.setItem(USER_KEY, JSON.stringify({
            email: authResponse.email,
            role: authResponse.role,
            name: authResponse.name
        }));
    },
    clear() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
    },
    isLoggedIn() { return !!this.token; },
    isEmployee() { return this.user && (this.user.role === "ROLE_EMPLOYEE" || this.user.role === "ROLE_ADMIN"); },
    isCustomer() { return this.user && this.user.role === "ROLE_CUSTOMER"; },
    isAdmin()    { return this.user && this.user.role === "ROLE_ADMIN"; }
};

class ApiError extends Error {
    constructor(status, body) {
        super((body && body.message) || ("HTTP " + status));
        this.status = status;
        this.body = body || {};
        this.fieldErrors = (body && body.fieldErrors) || {};
    }
}

async function request(method, url, body) {
    const headers = { "Accept-Language": getLang() };
    if (body !== undefined) headers["Content-Type"] = "application/json";
    if (Auth.token) headers["Authorization"] = "Bearer " + Auth.token;

    const res = await fetch(url, {
        method,
        headers,
        body: body !== undefined ? JSON.stringify(body) : undefined
    });

    let data = null;
    const text = await res.text();
    if (text) {
        try { data = JSON.parse(text); } catch (e) { data = { message: text }; }
    }

    if (res.status === 401) {
        Auth.clear();
        if (location.hash !== "#/login") {
            location.hash = "#/login";
            throw new ApiError(401, { message: t("error.unauthorized") });
        }
        throw new ApiError(401, { message: t("error.invalidCredentials") });
    }

    if (!res.ok) throw new ApiError(res.status, data);
    return data;
}

const Api = {
    login: (email, password) => request("POST", "/api/auth/login", { email, password }),
    register: (form) => request("POST", "/api/auth/register", form),

    books: (query, page, size, sort, dir) =>
        request("GET", `/api/books?query=${encodeURIComponent(query || "")}&page=${page || 0}&size=${size || 8}&sort=${sort || "name"}&dir=${dir || "asc"}`),
    book: (id) => request("GET", `/api/books/${id}`),
    addBook: (book) => request("POST", "/api/books", book),
    updateBook: (name, book) => request("PUT", `/api/books/${encodeURIComponent(name)}`, book),
    deleteBook: (name, force) => request("DELETE", `/api/books/${encodeURIComponent(name)}${force ? '?force=true' : ''}`),

    clients: () => request("GET", "/api/clients"),
    blockClient: (email) => request("POST", `/api/clients/${encodeURIComponent(email)}/block`),
    unblockClient: (email) => request("POST", `/api/clients/${encodeURIComponent(email)}/unblock`),
    myProfile: () => request("GET", "/api/clients/me"),
    updateProfile: (dto) => request("PUT", "/api/clients/me", dto),
    deleteAccount: () => request("DELETE", "/api/clients/me"),

    employees: () => request("GET", "/api/employees"),
    addEmployee: (dto) => request("POST", "/api/employees", dto),
    updateEmployee: (email, dto) => request("PUT", `/api/employees/${encodeURIComponent(email)}`, dto),
    deleteEmployee: (email, force) => request("DELETE", `/api/employees/${encodeURIComponent(email)}${force ? '?force=true' : ''}`),

    stats: () => request("GET", "/api/stats"),

    placeOrder: (items) => request("POST", "/api/orders", { bookItems: items }),
    myOrders: () => request("GET", "/api/orders/my"),
    allOrders: () => request("GET", "/api/orders"),
    unconfirmedOrders: () => request("GET", "/api/orders/unconfirmed"),
    confirmOrder: (id) => request("POST", `/api/orders/${id}/confirm`)
};
