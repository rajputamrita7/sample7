const API = '/api/v1/products';
let modal;
const DEFAULT_CATEGORIES = ['Electronics', 'Stationery', 'Furniture', 'Clothing', 'Books', 'Groceries', 'Toys', 'Sports'];

document.addEventListener('DOMContentLoaded', () => {
    modal = new bootstrap.Modal(document.getElementById('productModal'));
    document.getElementById('productForm').addEventListener('submit', saveProduct);
    loadCategories();
    loadProducts();
});

// ---------- helpers ----------
function esc(s) {
    return String(s).replace(/[&<>"']/g, c => ({'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[c]));
}

function showAlert(msg, type = 'danger') {
    document.getElementById('alertBox').innerHTML =
        `<div class="alert alert-${type} alert-dismissible fade show">${esc(msg)}
         <button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>`;
}

async function request(url, options) {
    const res = await fetch(url, options);
    if (!res.ok) {
        let msg = 'Request failed (' + res.status + ')';
        try {
            const err = await res.json();
            msg = err.message || msg;
            if (err.details) msg += ': ' + Object.values(err.details).join(', ');
        } catch (e) { /* ignore */ }
        throw new Error(msg);
    }
    return res.status === 204 ? null : res.json();
}

// ---------- category dropdowns ----------
async function loadCategories(extra) {
    let existing = [];
    try { existing = (await request(API)).map(p => p.category); } catch (e) { /* ignore */ }
    const seen = new Map();
    [...DEFAULT_CATEGORIES, ...existing, ...(extra ? [extra] : [])].forEach(c => {
        if (c && !seen.has(c.toLowerCase())) seen.set(c.toLowerCase(), c);
    });
    const cats = [...seen.values()].sort((a, b) => a.localeCompare(b));
    ['categoryFilter', 'category'].forEach(id => {
        const sel = document.getElementById(id);
        const prev = sel.value;
        sel.innerHTML = '<option value="">Select category</option>' +
            cats.map(c => `<option value="${esc(c)}">${esc(c)}</option>`).join('');
        sel.value = [...sel.options].some(o => o.value === prev) ? prev : '';
    });
}

// ---------- rendering ----------
function render(products, title) {
    document.getElementById('tableTitle').textContent = title;
    const body = document.getElementById('productTable');
    if (!products.length) {
        body.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-3">No products found</td></tr>';
        return;
    }
    body.innerHTML = products.map(p => `
        <tr>
            <td class="id-text">${p.productId}</td>
            <td>${esc(p.productName)}</td>
            <td><span class="badge badge-cat">${esc(p.category)}</span></td>
            <td class="price-text">${Number(p.price).toFixed(2)}</td>
            <td class="qty-text">${p.quantity}</td>
            <td>${p.lowStock
                ? '<span class="badge bg-danger">Low Stock</span>'
                : '<span class="badge bg-success">In Stock</span>'}</td>
            <td>
                <button class="btn btn-sm btn-outline-primary" onclick="openEditModal(${p.productId})">Edit</button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteProduct(${p.productId})">Delete</button>
            </td>
        </tr>`).join('');
}

// ---------- loading / reports ----------
async function loadProducts() {
    try {
        const sort = document.getElementById('sortSelect').value;
        const data = await request(API + (sort ? '?sort=' + sort : ''));
        render(data, 'All Products');
    } catch (e) { showAlert(e.message); }
}

async function reportPrice() {
    const v = document.getElementById('minPrice').value;
    if (v === '') return showAlert('Enter a minimum price', 'warning');
    try {
        render(await request(`${API}/reports/price?minPrice=${encodeURIComponent(v)}`), 'Products with price ≥ ' + v);
    } catch (e) { showAlert(e.message); }
}

async function reportCategory() {
    const v = document.getElementById('categoryFilter').value.trim();
    if (!v) return showAlert('Select a category', 'warning');
    try {
        render(await request(`${API}/reports/category?category=${encodeURIComponent(v)}`), 'Category: ' + v);
    } catch (e) { showAlert(e.message); }
}

async function reportTopStock() {
    const v = document.getElementById('limit').value;
    if (!v || Number(v) < 1) return showAlert('Limit must be at least 1', 'warning');
    try {
        render(await request(`${API}/reports/top-stock?limit=${encodeURIComponent(v)}`), 'Top ' + v + ' by stock');
    } catch (e) { showAlert(e.message); }
}

// ---------- add / edit / delete ----------
function openAddModal() {
    document.getElementById('modalTitle').textContent = 'Add Product';
    document.getElementById('productForm').reset();
    document.getElementById('productId').value = '';
    document.getElementById('productIdGroup').classList.add('d-none');
    document.getElementById('formError').textContent = '';
    modal.show();
}

async function openEditModal(id) {
    try {
        const p = await request(`${API}/${id}`);
        document.getElementById('modalTitle').textContent = 'Edit Product';
        document.getElementById('productId').value = p.productId;
        document.getElementById('productIdGroup').classList.remove('d-none');
        document.getElementById('productName').value = p.productName;
        await loadCategories(p.category);
        document.getElementById('category').value = p.category;
        document.getElementById('price').value = p.price;
        document.getElementById('quantity').value = p.quantity;
        document.getElementById('formError').textContent = '';
        modal.show();
    } catch (e) { showAlert(e.message); }
}

async function saveProduct(ev) {
    ev.preventDefault();
    const err = document.getElementById('formError');
    err.textContent = '';

    const id = document.getElementById('productId').value;
    const payload = {
        productName: document.getElementById('productName').value.trim(),
        category: document.getElementById('category').value.trim(),
        price: parseFloat(document.getElementById('price').value),
        quantity: parseInt(document.getElementById('quantity').value, 10)
    };

    // client-side validation (server validates again)
    if (!payload.productName || !payload.category) { err.textContent = 'Name and category are required'; return; }
    if (isNaN(payload.price) || payload.price <= 0) { err.textContent = 'Price must be greater than 0.00'; return; }
    if (isNaN(payload.quantity) || payload.quantity < 0) { err.textContent = 'Quantity must be 0 or more'; return; }

    try {
        await request(id ? `${API}/${id}` : API, {
            method: id ? 'PUT' : 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(payload)
        });
        modal.hide();
        showAlert(id ? 'Product updated' : 'Product added', 'success');
        loadCategories();
        loadProducts();
    } catch (e) { err.textContent = e.message; }
}

async function deleteProduct(id) {
    if (!confirm('Delete product #' + id + '?')) return;
    try {
        await request(`${API}/${id}`, {method: 'DELETE'});
        showAlert('Product deleted', 'success');
        loadProducts();
    } catch (e) { showAlert(e.message); }
}
