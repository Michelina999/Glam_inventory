const API = '/api';
let token = localStorage.getItem('glamToken') || '';

const $ = (id) => document.getElementById(id);

function showApp(loggedIn) {
    $('login-section').classList.toggle('hidden', loggedIn);
    $('register-section').classList.add('hidden');
    $('app-section').classList.toggle('hidden', !loggedIn);
    $('logout-btn').classList.toggle('hidden', !loggedIn);
    if (loggedIn) loadProducts();
}

async function api(path, options = {}) {
    const res = await fetch(API + path, {
        ...options,
        headers: {
            'Content-Type': 'application/json',
            ...(token ? { 'Authorization': 'Bearer ' + token } : {}),
            ...(options.headers || {}),
        },
    });
    if (res.status === 401 || res.status === 403) {
        logout();
        throw new Error('Sesión expirada, vuelve a iniciar sesión.');
    }
    return res;
}

function logout() {
    token = '';
    localStorage.removeItem('glamToken');
    showApp(false);
}

$('logout-btn').addEventListener('click', logout);

$('show-register').addEventListener('click', (e) => {
    e.preventDefault();
    $('login-section').classList.add('hidden');
    $('register-section').classList.remove('hidden');
});
$('show-login').addEventListener('click', (e) => {
    e.preventDefault();
    $('register-section').classList.add('hidden');
    $('login-section').classList.remove('hidden');
});

$('login-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    $('login-error').textContent = '';
    try {
        const res = await api('/auth/login', {
            method: 'POST',
            body: JSON.stringify({ username: $('username').value, password: $('password').value }),
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || 'No se pudo iniciar sesión');
        token = data.token;
        localStorage.setItem('glamToken', token);
        showApp(true);
    } catch (err) {
        $('login-error').textContent = err.message;
    }
});

$('register-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    $('register-error').textContent = '';
    try {
        const res = await api('/auth/register', {
            method: 'POST',
            body: JSON.stringify({
                username: $('reg-username').value,
                email: $('reg-email').value,
                password: $('reg-password').value,
            }),
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || 'No se pudo crear la cuenta');
        token = data.token;
        localStorage.setItem('glamToken', token);
        showApp(true);
    } catch (err) {
        $('register-error').textContent = err.message;
    }
});

async function loadProducts() {
    $('products-error').textContent = '';
    const params = new URLSearchParams();
    if ($('search').value) params.set('search', $('search').value);
    if ($('category-filter').value) params.set('category', $('category-filter').value);
    if ($('low-stock').checked) params.set('lowStock', 'true');
    try {
        const res = await api('/products?' + params.toString());
        const products = await res.json();
        if (!res.ok) throw new Error(products.error || 'No se pudieron cargar los productos');
        const body = $('products-body');
        body.innerHTML = '';
        products.forEach((p) => {
            const tr = document.createElement('tr');
            tr.innerHTML = `<td>${p.name}</td><td>${p.brand}</td><td>${p.category}</td>` +
                `<td>$${Number(p.price).toFixed(2)}</td>` +
                `<td class="${p.stock <= 5 ? 'low-stock' : ''}">${p.stock}</td><td></td>`;
            const edit = document.createElement('button');
            edit.textContent = 'Editar';
            edit.addEventListener('click', () => fillForm(p));
            const del = document.createElement('button');
            del.textContent = 'Eliminar';
            del.className = 'secondary';
            del.addEventListener('click', () => deleteProduct(p.id));
            tr.lastChild.append(edit, del);
            body.appendChild(tr);
        });
    } catch (err) {
        $('products-error').textContent = err.message;
    }
}

function fillForm(p) {
    $('form-title').textContent = 'Editar producto';
    $('product-id').value = p.id;
    $('name').value = p.name;
    $('brand').value = p.brand;
    $('category').value = p.category;
    $('price').value = p.price;
    $('stock').value = p.stock;
    $('description').value = p.description || '';
    $('cancel-edit').classList.remove('hidden');
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function resetForm() {
    $('form-title').textContent = 'Agregar producto';
    $('product-form').reset();
    $('product-id').value = '';
    $('cancel-edit').classList.add('hidden');
}

$('cancel-edit').addEventListener('click', resetForm);
$('search-btn').addEventListener('click', loadProducts);

$('product-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    $('form-error').textContent = '';
    const id = $('product-id').value;
    const payload = {
        name: $('name').value,
        brand: $('brand').value,
        category: $('category').value,
        price: Number($('price').value),
        stock: Number($('stock').value),
        description: $('description').value || null,
    };
    try {
        const res = await api(id ? '/products/' + id : '/products', {
            method: id ? 'PUT' : 'POST',
            body: JSON.stringify(payload),
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || JSON.stringify(data.fields || data));
        resetForm();
        loadProducts();
    } catch (err) {
        $('form-error').textContent = err.message;
    }
});

async function deleteProduct(id) {
    if (!confirm('¿Eliminar este producto?')) return;
    const res = await api('/products/' + id, { method: 'DELETE' });
    if (res.ok || res.status === 204) loadProducts();
}

if (token) showApp(true);
