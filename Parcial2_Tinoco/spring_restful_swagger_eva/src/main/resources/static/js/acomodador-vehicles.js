(function(){
    const csrfTokenMeta = document.querySelector('meta[name="_csrf"]');
    const csrfHeaderMeta = document.querySelector('meta[name="_csrf_header"]');
    const csrfToken = csrfTokenMeta ? csrfTokenMeta.getAttribute('content') : null;
    const csrfHeader = csrfHeaderMeta ? csrfHeaderMeta.getAttribute('content') : 'X-CSRF-TOKEN';

    const tableBody = document.querySelector('#acomodadorVehiclesTable tbody');
    const btnRefresh = document.getElementById('btnRefreshA');

    function headers(contentType='application/json'){
        const h = {'Accept':'application/json'};
        if(contentType) h['Content-Type']=contentType;
        if(csrfToken) h[csrfHeader]=csrfToken;
        return h;
    }

    async function loadVehicles(){
        try{
            const res = await fetch('/api/vehicles', {headers: headers()});
            const list = await res.json();
            render(list);
        }catch(e){ console.error(e); }
    }

    function render(list){
        tableBody.innerHTML = '';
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
                    <button data-id="${v.id}" class="btn-ubic">Actualizar ubicación</button>
                </td>
            `;
            tableBody.appendChild(tr);
        });
    }

    async function updateUbicacion(id, ubic){
        try{
            const res = await fetch(`/api/vehicles/${id}/ubicacion`, {
                method: 'PATCH',
                headers: headers('text/plain'),
                body: ubic
            });
            if(res.ok){
                await loadVehicles();
                alert('Ubicación actualizada');
            } else {
                const txt = await res.text();
                alert('Error al actualizar: ' + res.status + ' - ' + txt);
            }
        }catch(e){ console.error(e); alert('Error de red'); }
    }

    document.addEventListener('click', function(ev){
        const btn = ev.target.closest('button.btn-ubic');
        if(!btn) return;
        const id = btn.getAttribute('data-id');
        const current = btn.closest('tr').querySelectorAll('td')[4].textContent || '';
        const nuevo = prompt('Nueva ubicación para el vehículo id=' + id, current);
        if(nuevo !== null){
            updateUbicacion(id, nuevo);
        }
    });

    btnRefresh.addEventListener('click', loadVehicles);

    // init
    loadVehicles();
})();
