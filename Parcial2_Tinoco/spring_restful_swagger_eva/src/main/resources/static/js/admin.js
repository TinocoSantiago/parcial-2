// admin.js - lógica cliente para admin.html
const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

function showMessage(text, isError=false) {
    const div = document.getElementById('messages');
    if (!div) return;
    div.innerHTML = `<div class="${isError? 'err':'msg'}">${text}</div>`;
    setTimeout(()=> div.innerHTML = '', 5000);
}

async function fetchUsers() {
    try {
        const res = await fetch('/usuarios', { headers: { 'Accept': 'application/json' } });
        if (!res.ok) throw new Error('Error: ' + res.status);
        const list = await res.json();
        renderTable(list);
        // ocultar 'Mostrar todo' al mostrar la lista completa
        const btnShowAll = document.getElementById('btnShowAll');
        if (btnShowAll) btnShowAll.style.display = 'none';
        // limpiar el campo de búsqueda manual al mostrar la lista completa
        const searchInput = document.getElementById('adminSearchId');
        if (searchInput) searchInput.value = '';
    } catch (e) {
        showMessage(e.message, true);
    }
}

function renderTable(users) {
    const tbody = document.querySelector('#usersTable tbody');
    if (!tbody) return;
    tbody.innerHTML = '';
    users.forEach(u => {
        const roles = u.roles ? u.roles.map(r => r.nombre).join(', ') : '';
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${u.id}</td>
            <td>${u.username}</td>
            <td>${u.email}</td>
            <td>${roles}</td>
            <td>
                <button data-id="${u.id}" class="btn-edit">Editar</button>
                <button data-id="${u.id}" class="btn-delete">Eliminar</button>
            </td>
        `;
        tbody.appendChild(tr);
    });
    attachRowHandlers();
}

function showSingleUser(u) {
    // renderizar la tabla con solo este usuario
    renderTable([u]);
    // mostrar el botón 'Mostrar todo' para que el admin pueda volver
    const btn = document.getElementById('btnShowAll');
    if (btn) btn.style.display = 'inline-block';
    // rellenar el campo de búsqueda con el id actual para mayor claridad
    const searchInput = document.getElementById('adminSearchId');
    if (searchInput) searchInput.value = u.id || '';
}

function attachRowHandlers() {
    document.querySelectorAll('.btn-consult').forEach(btn => {
        btn.addEventListener('click', async (e)=>{
            const id = e.target.dataset.id;
            try {
                const res = await fetch('/usuarios/' + id, { headers: { 'Accept': 'application/json' } });
                if (res.status === 404) { showMessage('Usuario no encontrado', true); return; }
                if (!res.ok) throw new Error('Error: ' + res.status);
                const u = await res.json();
                showSingleUser(u);
            } catch (err) {
                showMessage(err.message, true);
            }
        });
    });

    document.querySelectorAll('.btn-edit').forEach(btn => {
        btn.addEventListener('click', async (e)=>{
            const id = e.target.dataset.id;
            try {
                const res = await fetch('/usuarios/' + id, { headers: { 'Accept': 'application/json' } });
                if (!res.ok) throw new Error('Usuario no encontrado');
                const u = await res.json();
                // rellenar el formulario de creación para edición
                document.querySelector('#createForm [name=username]').value = u.username || '';
                document.querySelector('#createForm [name=email]').value = u.email || '';
                document.querySelector('#createForm [name=password]').value = '';
                document.querySelector('#createForm [name=roles]').value = u.roles ? u.roles.map(r=>r.nombre).join(',') : '';
                // cambiar el formulario a modo actualización (almacenar id)
                document.getElementById('createForm').dataset.editId = id;
            } catch (err) {
                showMessage(err.message, true);
            }
        });
    });

    document.querySelectorAll('.btn-delete').forEach(btn => {
        btn.addEventListener('click', async (e)=>{
            const id = e.target.dataset.id;
            if (!confirm('¿Eliminar usuario ID ' + id + '?')) return;
            try {
                const res = await fetch('/usuarios/' + id, {
                    method: 'DELETE',
                    headers: { [csrfHeader]: csrfToken }
                });
                if (res.status === 204) {
                    showMessage('Usuario eliminado');
                    fetchUsers();
                } else if (res.status === 404) {
                    showMessage('Usuario no encontrado', true);
                } else {
                    throw new Error('Error al eliminar: ' + res.status);
                }
            } catch (err) {
                showMessage(err.message, true);
            }
        });
    });
}

// búsqueda de admin por ID (entrada manual)
document.getElementById('btnAdminSearch')?.addEventListener('click', async ()=>{
    const id = document.getElementById('adminSearchId').value;
    if (!id) { showMessage('Ingrese un ID para buscar', true); return; }
    try {
        const res = await fetch('/usuarios/' + id, { headers: { 'Accept': 'application/json' } });
        if (res.status === 404) { showMessage('Usuario no encontrado', true); return; }
        if (!res.ok) throw new Error('Error: ' + res.status);
        const u = await res.json();
        showSingleUser(u);
    } catch (err) {
        showMessage(err.message, true);
    }
});

// mostrar todo (restaurar la tabla completa)
document.getElementById('btnShowAll')?.addEventListener('click', ()=>{
    // limpiar el campo de búsqueda manual y recargar la lista completa
    const searchInput = document.getElementById('adminSearchId');
    if (searchInput) searchInput.value = '';
    fetchUsers();
});

// permitir pulsar Enter dentro del campo ID para activar la búsqueda
document.getElementById('adminSearchId')?.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') {
        e.preventDefault();
        document.getElementById('btnAdminSearch').click();
    }
});

// controlador de formulario crear / actualizar
document.getElementById('createForm')?.addEventListener('submit', async (e)=>{
    e.preventDefault();
    const form = e.target;
    const data = new FormData(form);
    const payload = {
        username: data.get('username'),
        email: data.get('email'),
        password: data.get('password'),
        roles: data.get('roles') ? data.get('roles').split(',').map(r => ({ nombre: r.trim() })) : []
    };
    const editId = form.dataset.editId;
    try {
        let res;
        if (editId) {
            // actualizar
            res = await fetch('/usuarios/' + editId, {
                method: 'PUT',
                headers: Object.assign({ 'Content-Type': 'application/json' }, { [csrfHeader]: csrfToken }),
                body: JSON.stringify(payload)
            });
            if (!res.ok) throw new Error('Error al actualizar: ' + res.status);
            showMessage('Usuario actualizado');
            delete form.dataset.editId;
        } else {
            res = await fetch('/usuarios', {
                method: 'POST',
                headers: Object.assign({ 'Content-Type': 'application/json' }, { [csrfHeader]: csrfToken }),
                body: JSON.stringify(payload)
            });
            if (!res.ok) {
                const text = await res.text();
                throw new Error('Error al crear: ' + res.status + ' ' + text);
            }
            showMessage('Usuario creado');
        }
        form.reset();
        fetchUsers();
    } catch (err) {
        showMessage(err.message, true);
    }
});

// limpiar formulario
document.getElementById('btnClear')?.addEventListener('click', ()=>{
    const form = document.getElementById('createForm');
    if (!form) return;
    form.reset();
    delete form.dataset.editId;
});

// refrescar
document.getElementById('btnRefresh')?.addEventListener('click', ()=> fetchUsers());

// carga inicial
fetchUsers();