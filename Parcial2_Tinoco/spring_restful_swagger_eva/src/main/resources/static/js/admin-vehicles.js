(function(){
    const csrfTokenMeta = document.querySelector('meta[name="_csrf"]');
    const csrfHeaderMeta = document.querySelector('meta[name="_csrf_header"]');
    const csrfToken = csrfTokenMeta ? csrfTokenMeta.getAttribute('content') : null;
    const csrfHeader = csrfHeaderMeta ? csrfHeaderMeta.getAttribute('content') : 'X-CSRF-TOKEN';

    const vehicleForm = document.getElementById('vehicleForm');
    const vehiclesTableBody = document.querySelector('#vehiclesTable tbody');
    const typesSelect = document.querySelector('select[name="tipoId"]');

    function headers(contentType='application/json'){
        const h = {'Accept':'application/json'};
        if(contentType) h['Content-Type']=contentType;
        if(csrfToken) h[csrfHeader]=csrfToken;
        return h;
    }

    async function loadTypes(){
        try{
            const res = await fetch('/api/vehicle-types', {headers: headers()});
            const types = await res.json();
            typesSelect.innerHTML = '';
            types.forEach(t => {
                const opt = document.createElement('option');
                opt.value = t.id;
                opt.textContent = t.nombre;
                typesSelect.appendChild(opt);
            });
        }catch(e){ console.error(e); }
    }

    async function loadVehicles(){
        try{
            const res = await fetch('/api/vehicles', {headers: headers()});
            const list = await res.json();
            renderVehicles(list);
        }catch(e){ console.error(e); }
    }

    function renderVehicles(list){
        vehiclesTableBody.innerHTML = '';
        list.forEach(v => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${v.id ?? ''}</td>
                <td>${v.placa ?? ''}</td>
                <td>${v.horaEntrada ?? ''}</td>
                <td>${v.horaSalida ?? ''}</td>
                <td>${v.ubicacion ?? ''}</td>
                <td>${v.tipo ? v.tipo.nombre : ''}</td>
                <td>
                    <button data-action="edit" data-id="${v.id}">Editar</button>
                    <button data-action="delete" data-id="${v.id}">Eliminar</button>
                </td>
            `;
            vehiclesTableBody.appendChild(tr);
        });
    }

    function clearForm(){
        vehicleForm.reset();
        vehicleForm.id = '';
    }

    function fillForm(v){
        vehicleForm.elements['id'].value = v.id || '';
        vehicleForm.elements['placa'].value = v.placa || '';
        vehicleForm.elements['horaEntrada'].value = v.horaEntrada || '';
        vehicleForm.elements['horaSalida'].value = v.horaSalida || '';
        vehicleForm.elements['ubicacion'].value = v.ubicacion || '';
        if(v.tipo && v.tipo.id){
            vehicleForm.elements['tipoId'].value = v.tipo.id;
        }
    }

    async function saveVehicle(e){
        e.preventDefault();
        const id = vehicleForm.elements['id'].value;
        const payload = {
            placa: vehicleForm.elements['placa'].value,
            horaEntrada: parseInt(vehicleForm.elements['horaEntrada'].value || '0'),
            horaSalida: vehicleForm.elements['horaSalida'].value ? parseInt(vehicleForm.elements['horaSalida'].value) : null,
            ubicacion: vehicleForm.elements['ubicacion'].value || null,
            tipo: { id: vehicleForm.elements['tipoId'].value ? parseInt(vehicleForm.elements['tipoId'].value) : null }
        };

        try{
            let res;
            if(id){
                res = await fetch('/api/vehicles/' + id, {method:'PUT', headers: headers(), body: JSON.stringify(payload)});
            } else {
                res = await fetch('/api/vehicles', {method:'POST', headers: headers(), body: JSON.stringify(payload)});
            }
            if(res.ok){
                await loadVehicles();
                clearForm();
                alert('Guardado correctamente');
            } else {
                const txt = await res.text();
                alert('Error al guardar: ' + res.status + ' - ' + txt);
            }
        }catch(err){ console.error(err); alert('Error de red'); }
    }

    async function deleteVehicle(id){
        if(!confirm('Confirmar eliminación del vehículo id=' + id)) return;
        try{
            const res = await fetch('/api/vehicles/' + id, {method:'DELETE', headers: headers()});
            if(res.status === 204){
                await loadVehicles();
                alert('Eliminado');
            } else {
                alert('Error al eliminar: ' + res.status);
            }
        }catch(e){ console.error(e); }
    }

    document.addEventListener('click', function(ev){
        const btn = ev.target.closest('button[data-action]');
        if(!btn) return;
        const action = btn.getAttribute('data-action');
        const id = btn.getAttribute('data-id');
        if(action === 'edit') {
            fetch('/api/vehicles/' + id, {headers: headers()}).then(r => r.json()).then(v => fillForm(v));
        } else if(action === 'delete') {
            deleteVehicle(id);
        }
    });

    document.getElementById('btnClearVehicle').addEventListener('click', clearForm);
    document.getElementById('btnRefreshVehicles').addEventListener('click', loadVehicles);
    vehicleForm.addEventListener('submit', saveVehicle);

    // Inicializar
    loadTypes();
    loadVehicles();
})();
