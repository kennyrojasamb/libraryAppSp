/**
 * main.js — Frontend collegato all'API Spring Boot
 *
 * Endpoint usati:
 *   GET  /api/libri            → lista tutti i libri
 *   GET  /api/libri/{id}       → dettaglio libro
 *   GET  /api/libri/cerca?titolo=xxx → ricerca per titolo
 *   GET  /api/libri/isbn/{isbn}→ ricerca per ISBN
 *
 * I libri del DB hanno: id, titolo, isbn, anno_pubblicazione, id_autore
 * Il frontend arricchisce con autore (da /api/autori) e categoria/prezzo
 * se presenti, altrimenti usa fallback.
 */

// ── CONFIGURAZIONE ────────────────────────────────────────────────
const API_BASE = '';   // stesso host Spring Boot — non serve prefisso
const PRICE_FALLBACK = 14.90;

// ── STATO ────────────────────────────────────────────────────────
let allBooks = [];
let allAutori = [];
let currentCategory = 'Tutti';
let searchQuery = '';
let cart = JSON.parse(localStorage.getItem('bibliometa_cart') || '[]');

// ── COLORI COPERTINE ──────────────────────────────────────────────
const COVER_COLORS = [
    { bg: '#003366', text: '#ffffff' },
    { bg: '#e30613', text: '#ffffff' },
    { bg: '#00435c', text: '#ffffff' },
    { bg: '#1a3a1f', text: '#ffffff' },
    { bg: '#3a1a00', text: '#ffffff' },
    { bg: '#1a003a', text: '#ffffff' },
    { bg: '#3a001a', text: '#ffffff' },
    { bg: '#003a3a', text: '#ffffff' },
];
function coverColor(id) {
    return COVER_COLORS[Number(id) % COVER_COLORS.length];
}

// ── ICONE SVG ────────────────────────────────────────────────────
const icons = {
    library: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m16 6 4 14"/><path d="M12 6v14"/><path d="M8 8v12"/><path d="M4 4v16"/></svg>`,
    search: `<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>`,
    user: `<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>`,
    cart: `<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="8" cy="21" r="1"/><circle cx="19" cy="21" r="1"/><path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12"/></svg>`,
    truck: `<svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 18V6a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2v11a1 1 0 0 0 1 1h2"/><path d="M15 18H9"/><path d="M19 18h2a1 1 0 0 0 1-1v-3.65a1 1 0 0 0-.22-.624l-2.18-2.725A1 1 0 0 0 18.82 9H15"/><circle cx="7" cy="18" r="2"/><circle cx="17" cy="18" r="2"/></svg>`,
    headphones: `<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 14h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-7a9 9 0 0 1 18 0v7a2 2 0 0 1-2 2h-1a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2h3"/></svg>`,
    star: `<svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>`,
    creditCard: `<svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="20" height="14" x="2" y="5" rx="2"/><line x1="2" x2="22" y1="10" y2="10"/></svg>`,
    ticket: `<svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 9a3 3 0 0 1 0 6v2a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-2a3 3 0 0 1 0-6V7a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2Z"/></svg>`,
    close: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 6 6 18"/><path d="m6 6 12 12"/></svg>`,
    chevron: `<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="m9 18 6-6-6-6"/></svg>`,
    spinner: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12a9 9 0 1 1-6.219-8.56"/></svg>`,
};

// ── INIT ICONS ────────────────────────────────────────────────────
function initIcons() {
    const map = {
        'truck-icon': icons.truck,
        'headphones-icon': icons.headphones,
        'lu-logo-icon': icons.library,
        'search-icon': icons.search,
        'user-icon': icons.user,
        'cart-icon': icons.cart,
        'truck-icon-feature': icons.truck,
        'star-icon-feature': icons.star,
        'credit-card-icon-feature': icons.creditCard,
        'ticket-icon-feature': icons.ticket,
        'close-icon': icons.close,
        'book-icon-empty': `<div style="width:64px;height:64px;margin:0 auto;opacity:0.3">${icons.library}</div>`,
        'loading-spinner-icon': icons.spinner,
    };
    Object.entries(map).forEach(([id, html]) => {
        const el = document.getElementById(id);
        if (el) el.innerHTML = html;
    });
}

// ── API CALLS ─────────────────────────────────────────────────────

/**
 * Chiama GET /api/libri e arricchisce con i dati autore.
 * La risposta Spring Boot ha la forma:
 * [{ id, titolo, isbn, anno_pubblicazione, id_autore, categoria?, prezzo? }, ...]
 * oppure
 * [{ id, titolo, isbn, annoPubblicazione, autore: { id, nome, nazionalita } }, ...]
 * Il codice gestisce entrambi i casi.
 */
async function fetchLibri() {
    const res = await fetch(`${API_BASE}/api/libri`);
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    return res.json();
}

async function fetchAutori() {
    try {
        const res = await fetch(`${API_BASE}/api/autori`);
        if (!res.ok) return [];
        return res.json();
    } catch { return []; }
}

async function searchLibri(titolo) {
    const res = await fetch(`${API_BASE}/api/libri/cerca?titolo=${encodeURIComponent(titolo)}`);
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    return res.json();
}

/**
 * Normalizza un libro proveniente dall'API in un oggetto uniforme.
 * Gestisce sia snake_case che camelCase e oggetti annidati.
 */
function normalizeBook(b, autoriMap) {
    // autore: potrebbe essere un oggetto nested o solo un id
    let autoreNome = 'Autore sconosciuto';
    let autoreNaz = '';

    if (b.autore && typeof b.autore === 'object') {
        autoreNome = b.autore.nome || autoreNome;
        autoreNaz = b.autore.nazionalita || '';
    } else {
        const idAutore = b.id_autore || b.idAutore || b.autoreId;
        if (idAutore && autoriMap[idAutore]) {
            autoreNome = autoriMap[idAutore].nome;
            autoreNaz = autoriMap[idAutore].nazionalita || '';
        }
    }

    const anno = b.anno_pubblicazione || b.annoPubblicazione || b.anno || '—';
    const prezzo = b.prezzo != null ? parseFloat(b.prezzo) : PRICE_FALLBACK;
    const categoria = b.categoria || 'Narrativa';

    return {
        id: b.id,
        titolo: b.titolo || 'Senza titolo',
        isbn: b.isbn || '—',
        anno,
        autore: autoreNome,
        nazionalita: autoreNaz,
        categoria,
        prezzo,
    };
}

// ── CATEGORIE ─────────────────────────────────────────────────────
function getCategories(books) {
    const cats = [...new Set(books.map(b => b.categoria))].sort();
    return ['Tutti', ...cats];
}

// ── RENDER NAV ────────────────────────────────────────────────────
function renderNav(categories) {
    // Main top nav — prime 8 categorie
    const mainMenu = document.getElementById('main-menu');
    if (mainMenu) {
        mainMenu.innerHTML = categories.slice(0, 9).map(cat => `
            <button class="nav-link-lu ${currentCategory === cat ? 'text-lu-red font-bold' : ''}"
                data-category="${cat}">${cat}</button>
        `).join('');
        mainMenu.querySelectorAll('button').forEach(btn => {
            btn.addEventListener('click', () => {
                currentCategory = btn.dataset.category;
                searchQuery = '';
                document.getElementById('search-input').value = '';
                renderNav(categories);
                renderBooks();
                window.scrollTo({ top: 0, behavior: 'smooth' });
            });
        });
    }

    // Sidebar — tutte le categorie
    const sidebar = document.getElementById('sidebar-nav');
    if (sidebar) {
        sidebar.innerHTML = categories.map(cat => `
            <li>
                <button class="w-full text-left px-6 py-3 hover:bg-gray-50 border-b border-gray-100 transition-colors flex justify-between items-center
                    ${currentCategory === cat ? 'text-lu-red font-bold bg-red-50' : 'text-gray-600'}"
                    data-category="${cat}">
                    ${cat}
                    <span style="opacity:0.3;font-size:10px;">▶</span>
                </button>
            </li>
        `).join('');
        sidebar.querySelectorAll('button').forEach(btn => {
            btn.addEventListener('click', () => {
                currentCategory = btn.dataset.category;
                searchQuery = '';
                document.getElementById('search-input').value = '';
                renderNav(categories);
                renderBooks();
                window.scrollTo({ top: 0, behavior: 'smooth' });
            });
        });
    }
}

// ── RENDER BOOKS ──────────────────────────────────────────────────
function renderBooks(overrideList) {
    const bookGrid = document.getElementById('book-grid');
    const noResults = document.getElementById('no-results');
    const countEl = document.getElementById('results-count');
    const catLabel = document.getElementById('current-category-label');

    let books = overrideList || allBooks;

    // Filtro categoria
    if (currentCategory !== 'Tutti') {
        books = books.filter(b => b.categoria === currentCategory);
    }

    // Filtro ricerca locale
    if (searchQuery && !overrideList) {
        const q = searchQuery.toLowerCase();
        books = books.filter(b =>
            b.titolo.toLowerCase().includes(q) ||
            b.autore.toLowerCase().includes(q) ||
            b.isbn.includes(q)
        );
    }

    // Ordinamento
    const sort = document.getElementById('sort-select')?.value || 'default';
    if (sort === 'title') books = [...books].sort((a, b) => a.titolo.localeCompare(b.titolo));
    if (sort === 'price-asc') books = [...books].sort((a, b) => a.prezzo - b.prezzo);
    if (sort === 'price-desc') books = [...books].sort((a, b) => b.prezzo - a.prezzo);
    if (sort === 'year') books = [...books].sort((a, b) => Number(b.anno) - Number(a.anno));

    if (catLabel) catLabel.textContent = currentCategory;
    if (countEl) countEl.textContent = books.length;

    if (books.length === 0) {
        bookGrid.innerHTML = '';
        noResults.classList.remove('hidden');
        return;
    }

    noResults.classList.add('hidden');
    bookGrid.innerHTML = books.map(book => bookCardHTML(book)).join('');

    // Attach click listeners
    bookGrid.querySelectorAll('[data-book-id]').forEach(el => {
        el.addEventListener('click', () => openModal(Number(el.dataset.bookId)));
    });
    bookGrid.querySelectorAll('[data-add-cart]').forEach(el => {
        el.addEventListener('click', e => {
            e.stopPropagation();
            addToCart(Number(el.dataset.addCart));
        });
    });
}

function bookCardHTML(book) {
    const c = coverColor(book.id);
    return `
    <div class="bg-white rounded-3xl p-4 shadow-sm border border-gray-100 hover:shadow-md transition-shadow group cursor-pointer"
         data-book-id="${book.id}">
        <div style="aspect-ratio:3/4;margin-bottom:1rem;border-radius:0.75rem;overflow:hidden;
                    background:${c.bg};display:flex;flex-direction:column;align-items:center;
                    justify-content:center;padding:1.5rem;text-align:center;position:relative;">
            <div style="font-size:13px;font-weight:700;color:${c.text};line-height:1.4;margin-bottom:8px;
                        display:-webkit-box;-webkit-line-clamp:4;-webkit-box-orient:vertical;overflow:hidden;">
                ${book.titolo}
            </div>
            <div style="font-size:11px;color:${c.text};opacity:0.75;">${book.autore}</div>
            <div style="position:absolute;bottom:0;left:0;right:0;height:4px;background:rgba(255,255,255,0.2);"></div>
        </div>
        <div>
            <h3 class="text-[14px] font-bold text-lu-blue line-clamp-2 mb-1 group-hover:text-lu-red transition-colors">
                ${book.titolo}
            </h3>
            <p class="text-[12px] text-gray-500 mb-2">${book.autore}</p>
            <div style="display:inline-block;font-size:10px;font-weight:700;padding:2px 10px;
                        border-radius:99px;background:#fef2f2;color:#e30613;margin-bottom:8px;">
                ${book.categoria}
            </div>
            <div class="flex items-center justify-between">
                <span class="text-lu-red font-black italic text-[16px]">
                    € ${book.prezzo.toFixed(2).replace('.', ',')}
                </span>
                <button class="w-8 h-8 rounded-full bg-lu-blue text-white flex items-center justify-center
                               opacity-0 group-hover:opacity-100 transition-opacity"
                        data-add-cart="${book.id}" title="Aggiungi al carrello">
                    <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24"
                         fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                        <circle cx="8" cy="21" r="1"/><circle cx="19" cy="21" r="1"/>
                        <path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12"/>
                    </svg>
                </button>
            </div>
        </div>
    </div>`;
}

// ── MODAL ─────────────────────────────────────────────────────────
function openModal(id) {
    const book = allBooks.find(b => b.id === id);
    if (!book) return;

    const c = coverColor(book.id);

    // breadcrumb
    document.getElementById('modal-breadcrumb').innerHTML =
        `<span>Home</span> <span>/</span> <span>${book.categoria}</span> <span>/</span>
         <span class="text-gray-700 font-medium truncate max-w-[200px]">${book.titolo}</span>`;

    // cover box
    const coverBox = document.getElementById('modal-cover-box');
    coverBox.style.background = c.bg;
    coverBox.style.color = c.text;
    document.getElementById('modal-cover-title').textContent = book.titolo;
    document.getElementById('modal-cover-author').textContent = book.autore;

    // info
    document.getElementById('modal-cat-badge').textContent = book.categoria;
    document.getElementById('modal-title').textContent = book.titolo;
    document.getElementById('modal-author').textContent = book.autore;
    document.getElementById('modal-naz').textContent = book.nazionalita;
    document.getElementById('modal-anno').textContent = book.anno;
    document.getElementById('modal-categoria').textContent = book.categoria;
    document.getElementById('modal-isbn').textContent = book.isbn;
    document.getElementById('modal-prezzo').textContent = `€ ${book.prezzo.toFixed(2).replace('.', ',')}`;

    // add to cart button
    document.getElementById('modal-add-cart').onclick = () => {
        addToCart(id);
        closeModal();
    };

    document.getElementById('book-modal').classList.remove('hidden');
    document.body.style.overflow = 'hidden';
}

function closeModal() {
    document.getElementById('book-modal').classList.add('hidden');
    document.body.style.overflow = '';
}

// ── SEARCH ────────────────────────────────────────────────────────
async function handleSearchInput(e) {
    searchQuery = e.target.value.trim();
    const suggestions = document.getElementById('search-suggestions');

    if (searchQuery.length < 2) {
        suggestions.classList.add('hidden');
        if (searchQuery === '') renderBooks();
        return;
    }

    // Autocomplete locale
    const matches = allBooks
        .filter(b =>
            b.titolo.toLowerCase().includes(searchQuery.toLowerCase()) ||
            b.autore.toLowerCase().includes(searchQuery.toLowerCase()))
        .slice(0, 6);

    if (matches.length > 0) {
        suggestions.classList.remove('hidden');
        suggestions.innerHTML = matches.map(b => {
            const c = coverColor(b.id);
            return `<div class="suggestion-item flex items-center gap-4 px-5 py-3 hover:bg-gray-50 cursor-pointer border-b border-gray-50 last:border-0"
                         data-book-id="${b.id}">
                <div style="width:36px;height:50px;border-radius:4px;background:${c.bg};flex-shrink:0;
                            display:flex;align-items:center;justify-content:center;font-size:8px;
                            color:${c.text};text-align:center;padding:4px;font-weight:600;">
                    ${b.titolo.substring(0, 15)}
                </div>
                <div class="flex-1">
                    <div class="text-[14px] font-bold text-lu-blue line-clamp-1">${b.titolo}</div>
                    <div class="text-[12px] text-gray-500">${b.autore}</div>
                </div>
                <div class="text-lu-red font-bold text-[13px]">€ ${b.prezzo.toFixed(2).replace('.', ',')}</div>
            </div>`;
        }).join('');

        suggestions.querySelectorAll('[data-book-id]').forEach(el => {
            el.addEventListener('click', () => {
                openModal(Number(el.dataset.bookId));
                suggestions.classList.add('hidden');
            });
        });
    } else {
        suggestions.classList.add('hidden');
    }

    renderBooks();
}

async function handleSearch() {
    document.getElementById('search-suggestions').classList.add('hidden');
    if (!searchQuery) { renderBooks(); return; }

    try {
        // Prima prova la ricerca server-side
        const results = await searchLibri(searchQuery);
        const autoriMap = buildAutoriMap();
        const normalized = results.map(b => normalizeBook(b, autoriMap));
        renderBooks(normalized);
    } catch {
        // Fallback: filtro locale
        renderBooks();
    }
}

function buildAutoriMap() {
    const map = {};
    allAutori.forEach(a => { map[a.id] = a; });
    return map;
}

// ── CARRELLO ──────────────────────────────────────────────────────
function addToCart(bookId) {
    const book = allBooks.find(b => b.id === bookId);
    if (!book) return;

    const existing = cart.find(c => c.id === bookId);
    if (existing) {
        existing.qty++;
    } else {
        cart.push({
            id: bookId, titolo: book.titolo, autore: book.autore,
            prezzo: book.prezzo, categoria: book.categoria, qty: 1
        });
    }
    saveCart();
    updateCartUI();
    showToast(`"${book.titolo}" aggiunto al carrello`);
}

function removeFromCart(bookId) {
    cart = cart.filter(c => c.id !== bookId);
    saveCart();
    updateCartUI();
    renderCartDrawer();
}

function saveCart() {
    localStorage.setItem('bibliometa_cart', JSON.stringify(cart));
}

function updateCartUI() {
    const total = cart.reduce((s, c) => s + c.qty, 0);
    const el = document.getElementById('cart-count');
    if (el) el.textContent = total;
}

function renderCartDrawer() {
    const container = document.getElementById('cart-items');
    const totalEl = document.getElementById('cart-total');

    if (cart.length === 0) {
        container.innerHTML = `<div class="text-center py-12 text-gray-400">
            <p class="text-lg font-bold">Carrello vuoto</p>
            <p class="text-sm mt-2">Aggiungi dei libri dal catalogo</p>
        </div>`;
        if (totalEl) totalEl.textContent = '€ 0,00';
        return;
    }

    container.innerHTML = cart.map(item => {
        const c = coverColor(item.id);
        return `<div class="flex gap-4 py-4 border-b border-gray-100">
            <div style="width:48px;height:68px;border-radius:6px;background:${c.bg};flex-shrink:0;
                        display:flex;align-items:center;justify-content:center;font-size:7px;
                        color:${c.text};text-align:center;padding:6px;font-weight:600;">
                ${item.titolo.substring(0, 20)}
            </div>
            <div class="flex-1 min-w-0">
                <div class="text-[13px] font-bold text-lu-blue line-clamp-2">${item.titolo}</div>
                <div class="text-[12px] text-gray-400">${item.autore}</div>
                <div class="flex items-center justify-between mt-2">
                    <span class="text-lu-red font-bold text-[13px]">
                        € ${(item.prezzo * item.qty).toFixed(2).replace('.', ',')}
                        ${item.qty > 1 ? `<span class="text-gray-400 font-normal text-[11px]">× ${item.qty}</span>` : ''}
                    </span>
                    <button class="text-[11px] text-gray-400 hover:text-lu-red underline"
                            data-remove-id="${item.id}">Rimuovi</button>
                </div>
            </div>
        </div>`;
    }).join('');

    container.querySelectorAll('[data-remove-id]').forEach(el => {
        el.addEventListener('click', () => removeFromCart(Number(el.dataset.removeId)));
    });

    const total = cart.reduce((s, c) => s + c.prezzo * c.qty, 0);
    if (totalEl) totalEl.textContent = `€ ${total.toFixed(2).replace('.', ',')}`;
}

// ── TOAST ─────────────────────────────────────────────────────────
function showToast(msg) {
    let toast = document.getElementById('toast-notification');
    if (!toast) {
        toast = document.createElement('div');
        toast.id = 'toast-notification';
        toast.style.cssText = `position:fixed;bottom:24px;right:24px;background:#003366;color:#fff;
            padding:12px 20px;border-radius:8px;font-size:13px;border-left:3px solid #e30613;
            z-index:9999;transition:all 0.3s;transform:translateY(10px);opacity:0;font-family:inherit;`;
        document.body.appendChild(toast);
    }
    toast.textContent = msg;
    toast.style.opacity = '1';
    toast.style.transform = 'translateY(0)';
    clearTimeout(toast._timer);
    toast._timer = setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateY(10px)';
    }, 2500);
}

// ── API STATUS ────────────────────────────────────────────────────
function setApiStatus(ok) {
    const dot = document.getElementById('api-dot');
    const label = document.getElementById('api-status-label');
    if (dot) dot.style.background = ok ? '#22c55e' : '#ef4444';
    if (label) label.textContent = ok ? 'API connessa' : 'API non raggiungibile';
}

// ── STATISTICHE HERO ──────────────────────────────────────────────
function updateStats(books) {
    const statLibri = document.getElementById('stat-libri');
    const statAutori = document.getElementById('stat-autori');
    const statCat = document.getElementById('stat-cat');
    const autoriUniq = new Set(books.map(b => b.autore)).size;
    const catUniq = new Set(books.map(b => b.categoria)).size;
    if (statLibri) statLibri.textContent = books.length;
    if (statAutori) statAutori.textContent = autoriUniq;
    if (statCat) statCat.textContent = catUniq;
}

// ── BOOTSTRAP ────────────────────────────────────────────────────
async function init() {
    initIcons();
    updateCartUI();

    // Nascondi loading box quando i dati arrivano
    const loadingBox = document.getElementById('loading-box');

    try {
        // Carica autori e libri in parallelo
        const [libriRaw, autoriRaw] = await Promise.all([fetchLibri(), fetchAutori()]);
        allAutori = autoriRaw;
        const autoriMap = buildAutoriMap();
        allBooks = libriRaw.map(b => normalizeBook(b, autoriMap));

        setApiStatus(true);
        if (loadingBox) loadingBox.classList.add('hidden');

        const categories = getCategories(allBooks);
        renderNav(categories);
        renderBooks();
        updateStats(allBooks);

    } catch (err) {
        console.error('Errore API:', err);
        setApiStatus(false);
        if (loadingBox) {
            loadingBox.innerHTML = `
                <div style="color:#e30613;font-size:13px;font-weight:700;">⚠ API non raggiungibile</div>
                <p style="font-size:12px;color:#6b7280;margin-top:4px;">
                    Assicurati che Spring Boot sia in esecuzione su<br>
                    <code style="font-size:11px;">http://localhost:8080</code>
                </p>
                <button onclick="init()" style="margin-top:12px;padding:6px 16px;background:#003366;
                    color:#fff;border:none;border-radius:99px;font-size:12px;cursor:pointer;">
                    Riprova
                </button>`;
        }
        document.getElementById('book-grid').innerHTML =
            `<div style="grid-column:1/-1;text-align:center;padding:40px;color:#6b7280;">
                <p style="font-size:15px;font-weight:700;">Impossibile caricare i libri dall'API.</p>
                <p style="font-size:13px;margin-top:8px;">Verifica che Spring Boot sia attivo.</p>
            </div>`;
    }

    // ── Event listeners ───────────────────────────────────────────
    document.getElementById('search-input')
        .addEventListener('input', handleSearchInput);

    document.getElementById('search-input')
        .addEventListener('keydown', e => { if (e.key === 'Enter') handleSearch(); });

    document.getElementById('search-btn')
        .addEventListener('click', handleSearch);

    document.getElementById('close-modal-btn')
        .addEventListener('click', closeModal);

    document.getElementById('modal-overlay')
        .addEventListener('click', closeModal);

    document.addEventListener('click', e => {
        const s = document.getElementById('search-input');
        const sg = document.getElementById('search-suggestions');
        if (!s.contains(e.target) && !sg.contains(e.target)) {
            sg.classList.add('hidden');
        }
    });

    document.getElementById('sort-select')
        ?.addEventListener('change', () => renderBooks());

    // Cart drawer
    document.getElementById('cart-link')
        ?.addEventListener('click', e => {
            e.preventDefault();
            renderCartDrawer();
            document.getElementById('cart-drawer').classList.remove('hidden');
            document.body.style.overflow = 'hidden';
        });

    document.getElementById('close-cart-btn')
        ?.addEventListener('click', () => {
            document.getElementById('cart-drawer').classList.add('hidden');
            document.body.style.overflow = '';
        });

    document.getElementById('cart-overlay')
        ?.addEventListener('click', () => {
            document.getElementById('cart-drawer').classList.add('hidden');
            document.body.style.overflow = '';
        });
}

document.addEventListener('DOMContentLoaded', init);



//login gestire l'errore
document.addEventListener('DOMContentLoaded', function() {
    // Prende i parametri dall'URL (es. ?error o ?logout)
    const urlParams = new URLSearchParams(window.location.search);

    // Se nell'URL c'è "error", mostra il box rosso
    if (urlParams.has('error')) {
        document.getElementById('error-msg').style.display = 'block';
    }

    // Se nell'URL c'è "logout", mostra il box verde
    if (urlParams.has('logout')) {
        document.getElementById('logout-msg').style.display = 'block';
    }
});

//confornta la paswo e user

document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault(); // Evita il ricaricamento della pagina

    const userIn = e.target.username.value;
    const passIn = e.target.password.value;
    const errorMsg = document.getElementById('error-msg');

    try {
        // 1. Chiamata all'API per ottenere la lista utenti
        const response = await fetch('http://localhost:8095/api/utenti');
        const utenti = await response.json();

        // 2. Cerca l'utente che corrisponde a username E password
        const utenteValido = utenti.find(u => u.username === userIn && u.password === passIn);

        if (utenteValido) {
            // Successo! Salva i dati in locale e vai al catalogo
            localStorage.setItem('utenteLoggato', JSON.stringify(utenteValido));
            window.location.href = '/catalogo';
        } else {
            // Errore: mostra il messaggio nel tuo div HTML
            errorMsg.style.display = 'block';
        }
    } catch (error) {
        console.error("Errore di connessione all'API:", error);
        alert("Servizio non disponibile, riprova più tardi.");
    }
});