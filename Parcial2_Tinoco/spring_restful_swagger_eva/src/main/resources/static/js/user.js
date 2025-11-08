// user.js - lógica cliente para user.html
const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

const showMessage = (text, error=false) => {
    const div = document.getElementById('messages');
    if (!div) return;
    div.innerHTML = `<div class="${error? 'err':'msg'}">${text}</div>`;
    setTimeout(()=> div.innerHTML = '', 5000);
}

async function fetchUsers() {
    try {
        const res = await fetch('/usuarios', { headers: { 'Accept': 'application/json' } });
        if (!res.ok) throw new Error('Error al obtener usuarios: ' + res.status);
        const list = await res.json();
        renderTable(list);
    } catch (e) {
        showMessage(e.message, true);
    }
}

function renderTable(users) {
    const tbody = document.querySelector('#usersTable tbody');
    if (!tbody) return;
    tbody.innerHTML = '';
    users.forEach(u => {
        const roles = u.roles ? u.roles.map(r=>r.nombre).join(', ') : '';
        const tr = document.createElement('tr');
        tr.innerHTML = `<td>${u.id}</td><td>${u.username}</td><td>${u.email}</td><td>${roles}</td>`;
        tbody.appendChild(tr);
    });
}

document.getElementById('btnRefresh')?.addEventListener('click', ()=> fetchUsers());

document.getElementById('btnSearch')?.addEventListener('click', async ()=>{
    const id = document.getElementById('searchId').value;
    if (!id) { showMessage('Ingrese un ID para buscar', true); return; }
    try {
        const res = await fetch('/usuarios/' + id, { headers: { 'Accept': 'application/json' } });
        if (res.status === 404) { showMessage('Usuario no encontrado', true); return; }
        if (!res.ok) throw new Error('Error: ' + res.status);
        const u = await res.json();
        renderTable([u]);
    } catch (e) {
        showMessage(e.message, true);
    }
});

// Carga inicial
fetchUsers();