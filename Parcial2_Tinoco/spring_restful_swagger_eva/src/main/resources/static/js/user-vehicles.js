(function(){
    const csrfTokenMeta = document.querySelector('meta[name="_csrf"]');
    const csrfHeaderMeta = document.querySelector('meta[name="_csrf_header"]');
    const csrfToken = csrfTokenMeta ? csrfTokenMeta.getAttribute('content') : null;
    const csrfHeader = csrfHeaderMeta ? csrfHeaderMeta.getAttribute('content') : 'X-CSRF-TOKEN';

    const tableBody = document.querySelector('#userVehiclesTable tbody');
    const btnRefresh = document.getElementById('btnRefreshUserVehicles');

    function headers(contentType='application/json'){
        const h = {'Accept':'application/json'};
        if(contentType) h['Content-Type']=contentType;
        if(csrfToken) h[csrfHeader]=csrfToken;
        return h;
    }

    async function loadVehicles(){
        try{
            const res = await fetch('/api/vehicles', {headers: headers()});
            if(!res.ok){
                console.error('Error cargando vehículos', res.status);
                return;
            }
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
            `;
            tableBody.appendChild(tr);
        });
    }

    if(btnRefresh) btnRefresh.addEventListener('click', loadVehicles);
    // auto load
    loadVehicles();
})();
