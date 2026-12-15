let adminSubView = 'categories';

const renderAdminLogin = () => {
    const currentUser = getAuthUser();
    if (getAuthToken() && currentUser && currentUser.rol === 'ADMIN') {
        currentView = 'admin-dashboard';
        renderApp();
        return;
    }

    appContainer.innerHTML = `
        <div class="container" style="max-width: 400px; margin: 5rem auto; background: white; padding: 2.5rem; border-radius: 10px; box-shadow: 0 4px 15px rgba(0,0,0,0.1);">
            <h2 style="margin-bottom: 1.5rem; text-align: center;">Acceso Administrador</h2>
            <form id="login-form" style="display:flex; flex-direction:column; gap:1rem;">
                <input type="email" id="login-email" placeholder="admin@mail.com" required style="padding: 0.8rem; border: 1px solid #ccc; border-radius:5px;">
                <input type="password" id="login-pass" placeholder="••••••" required style="padding: 0.8rem; border: 1px solid #ccc; border-radius:5px;">
                <button type="submit" class="btn">Ingresar</button>
            </form>
        </div>
    `;

    document.getElementById('login-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const email = document.getElementById('login-email').value.trim();
        const pass = document.getElementById('login-pass').value;

        try {
            const authData = await apiRequest('/api/auth/login', {
                method: 'POST',
                body: { email, password: pass },
                auth: false
            });

            if (!authData || !authData.usuario || authData.usuario.rol !== 'ADMIN') {
                clearAuthSession();
                alert('Acceso denegado. Se requiere una cuenta con rol ADMIN.');
                return;
            }

            setAuthSession(authData);
            alert('¡Bienvenido Administrador!');
            currentView = 'admin-dashboard';
            renderApp();
        } catch (error) {
            alert(error.message || 'Credenciales incorrectas. Intente de nuevo.');
        }
    });
};

const renderAdminDashboard = async () => {
    const currentUser = getAuthUser();
    if (!getAuthToken() || !currentUser || currentUser.rol !== 'ADMIN') {
        currentView = 'admin-login';
        renderAdminLogin();
        return;
    }

    appContainer.innerHTML = `
        <div class="container">
            <h2>Dashboard de Control</h2>
            <div class="admin-layout">
                <div class="admin-menu">
                    <button class="btn ${adminSubView==='categories'?'':'btn-secondary'}" id="sub-cat">Categorías</button>
                    <button class="btn ${adminSubView==='events'?'':'btn-secondary'}" id="sub-ev">Eventos</button>
                    <button class="btn ${adminSubView==='sales'?'':'btn-secondary'}" id="sub-sales">Ventas</button>
                </div>
                <div class="admin-content" id="admin-sub-content"></div>
            </div>
        </div>
    `;

    document.getElementById('sub-cat').addEventListener('click', () => { adminSubView = 'categories'; renderAdminDashboard(); });
    document.getElementById('sub-ev').addEventListener('click', () => { adminSubView = 'events'; renderAdminDashboard(); });
    document.getElementById('sub-sales').addEventListener('click', () => { adminSubView = 'sales'; renderAdminDashboard(); });

    const subContent = document.getElementById('admin-sub-content');

    if (adminSubView === 'categories') {
        const categories = getStorageData('categories');
        subContent.innerHTML = `
            <h3>Módulo de Categorías</h3>
            <button class="btn" id="btn-add-cat" style="margin: 1rem 0;">+ Agregar Categoría</button>
            <table>
                <thead><tr><th>Nombre</th><th>Descripción</th><th>Acciones</th></tr></thead>
                <tbody>
                    ${categories.map(c => `<tr><td>${c.name}</td><td>${c.description}</td><td><button class="btn btn-danger btn-del-cat" data-id="${c.id}">Eliminar</button></td></tr>`).join('')}
                </tbody>
            </table>
        `;
        document.querySelectorAll('.btn-del-cat').forEach(b => b.addEventListener('click', (e) => {
            let catList = categories.filter(c => c.id !== e.target.dataset.id);
            setStorageData('categories', catList);
            renderAdminDashboard();
        }));
        document.getElementById('btn-add-cat').addEventListener('click', () => {
            const name = prompt('Nombre de la categoría:');
            const description = prompt('Descripción:');
            if (name && description) {
                categories.push({ id: Date.now().toString(), name, description });
                setStorageData('categories', categories);
                renderAdminDashboard();
            }
        });
    }
    else if (adminSubView === 'events') {
        try {
            const events = await apiRequest('/api/eventos');
            subContent.innerHTML = `
                <h3>Módulo de Eventos</h3>
                <button class="btn" id="btn-create-ev" style="margin:1rem 0;">+ Crear Evento</button>
                <div style="overflow-x: auto;">
                    <table>
                        <thead><tr><th>Código</th><th>Nombre</th><th>Ciudad</th><th>Precio</th><th>Acciones</th></tr></thead>
                        <tbody>
                            ${events.map(ev => {
                                const precios = Array.isArray(ev.localidades) ? ev.localidades.map(l => Number(l.precio)) : [];
                                const minPrice = precios.length > 0 ? `$${Math.min(...precios).toLocaleString()}` : 'Sin localidad';
                                return `<tr><td>${ev.idEvento}</td><td>${ev.titulo}</td><td>${ev.recinto ? ev.recinto.ciudad : 'N/A'}</td><td>${minPrice}</td><td><button class="btn btn-danger btn-del-ev" data-id="${ev.idEvento}">Eliminar</button></td></tr>`;
                            }).join('')}
                        </tbody>
                    </table>
                </div>
            `;

            document.querySelectorAll('.btn-del-ev').forEach(b => b.addEventListener('click', async (e) => {
                try {
                    await apiRequest(`/api/eventos/${encodeURIComponent(e.currentTarget.dataset.id)}`, { method: 'DELETE' });
                    renderAdminDashboard();
                } catch (err) {
                    alert(`No se pudo eliminar el evento: ${err.message}`);
                }
            }));

            document.getElementById('btn-create-ev').addEventListener('click', async () => {
                try {
                    let recintos = await apiRequest('/api/recintos');
                    let idRecinto = null;

                    if (!Array.isArray(recintos) || recintos.length === 0) {
                        const crearRecinto = confirm('No hay recintos registrados. ¿Deseas crear uno primero?');
                        if (!crearRecinto) return;
                        const nombreRecinto = prompt('Nombre del recinto:');
                        const ciudad = prompt('Ciudad:');
                        const departamento = prompt('Departamento:');
                        const direccion = prompt('Dirección:');
                        const capRecinto = parseInt(prompt('Capacidad total del recinto:'), 10);
                        if (!nombreRecinto || !ciudad || !departamento || !direccion || Number.isNaN(capRecinto)) return;
                        const nuevoRecinto = await apiRequest('/api/recintos', {
                            method: 'POST',
                            body: {
                                nombre: nombreRecinto,
                                ciudad,
                                departamento,
                                direccion,
                                capacidadTotal: capRecinto
                            }
                        });
                        idRecinto = nuevoRecinto.idRecinto;
                    } else {
                        const opciones = recintos.map(r => `${r.idRecinto}: ${r.nombre} (${r.ciudad})`).join('\n');
                        idRecinto = parseInt(prompt(`ID del recinto:\n${opciones}`, String(recintos[0].idRecinto)), 10);
                    }

                    if (!idRecinto || Number.isNaN(idRecinto)) return;

                    const titulo = prompt('Nombre / Título del evento:');
                    const fechaInicio = prompt('Fecha y hora de inicio (AAAA-MM-DDTHH:MM:SS):', '2026-10-15T20:00:00');
                    const descripcion = prompt('Breve descripción:');
                    const estado = prompt('Estado (PROGRAMADO, EN_VENTA):', 'EN_VENTA') || 'EN_VENTA';

                    if (!titulo || !fechaInicio) return;

                    const nuevoEvento = await apiRequest('/api/eventos', {
                        method: 'POST',
                        body: {
                            idRecinto,
                            titulo,
                            descripcion,
                            fechaInicio,
                            esDestacado: false,
                            estado
                        }
                    });

                    const nombreLocalidad = prompt('Nombre de la localidad inicial (opcional, ej: General):', 'General');
                    const precioLocalidad = parseFloat(prompt('Precio de la localidad inicial:', '100000'));
                    const capLocalidad = parseInt(prompt('Capacidad de la localidad:', '100'), 10);

                    if (nombreLocalidad && !Number.isNaN(precioLocalidad) && !Number.isNaN(capLocalidad) && capLocalidad > 0) {
                        await apiRequest('/api/localidades', {
                            method: 'POST',
                            body: {
                                idEvento: nuevoEvento.idEvento,
                                nombre: nombreLocalidad,
                                precio: precioLocalidad,
                                capacidadTotal: capLocalidad,
                                entradasDisponibles: capLocalidad
                            }
                        });
                    }

                    renderAdminDashboard();
                } catch (err) {
                    alert(`No se pudo crear el evento: ${err.message}`);
                }
            });
        } catch (err) {
            if (err.status === 401 || err.status === 403) {
                clearAuthSession();
                currentView = 'admin-login';
                renderAdminLogin();
                return;
            }
            subContent.innerHTML = `<p>Error al cargar eventos: ${err.message}</p>`;
        }
    }
    else if (adminSubView === 'sales') {
        try {
            const sales = await apiRequest('/api/ordenes');
            subContent.innerHTML = `
                <h3>Módulo de Ventas</h3>
                <table>
                    <thead><tr><th>Fecha</th><th>Cliente</th><th>Orden / Estado</th><th>Total</th><th>Detalles</th></tr></thead>
                    <tbody>
                        ${sales.map((s, index) => `
                            <tr>
                                <td>${new Date(s.fechaOrden).toLocaleString()}</td>
                                <td>${s.nombreUsuario}</td>
                                <td>${s.codigoOrden} (${s.estado})</td>
                                <td>$${Number(s.total).toLocaleString()}</td>
                                <td><button class="btn btn-secondary btn-view-sale" data-index="${index}">Ver Todo</button></td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            `;
            document.querySelectorAll('.btn-view-sale').forEach(b => b.addEventListener('click', (e) => {
                const sale = sales[e.currentTarget.dataset.index];
                const itemsText = Array.isArray(sale.detalles)
                    ? sale.detalles.map(d => `- ${d.localidad} x${d.cantidad} ($${Number(d.subtotalLinea).toLocaleString()})`).join('\n')
                    : '';
                alert(`Detalle del Pedido:\nCódigo: ${sale.codigoOrden}\nEstado: ${sale.estado}\nCliente: ${sale.nombreUsuario}\nIdentificación: ${sale.documentoUsuario}\nSubtotal: $${Number(sale.subtotal).toLocaleString()}\nImpuestos: $${Number(sale.impuestos).toLocaleString()}\nTotal: $${Number(sale.total).toLocaleString()}\n\nItems:\n${itemsText}`);
            }));
        } catch (err) {
            if (err.status === 401 || err.status === 403) {
                clearAuthSession();
                currentView = 'admin-login';
                renderAdminLogin();
                return;
            }
            subContent.innerHTML = `<p>Error al cargar órdenes: ${err.message}</p>`;
        }
    }
};

document.addEventListener('DOMContentLoaded', () => {
    const tablaBody = document.querySelector('#tablaSugerencias tbody');
    if (!tablaBody) return;

    const escapeHtml = (str) => String(str).replace(/[&<>'"]/g,
        (tag) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', "'": '&#39;', '"': '&quot;' }[tag] || tag)
    );

    const solicitarLoginAdmin = async () => {
        const email = prompt('Correo de administrador:');
        if (!email) return;
        const password = prompt('Contraseña:');
        if (!password) return;

        try {
            const authData = await apiRequest('/api/auth/login', {
                method: 'POST',
                body: { email: email.trim(), password },
                auth: false
            });
            if (!authData || !authData.usuario || authData.usuario.rol !== 'ADMIN') {
                clearAuthSession();
                alert('Acceso denegado. Se requiere rol ADMIN.');
                return;
            }
            setAuthSession(authData);
            await cargarSugerenciasAdmin();
        } catch (error) {
            alert(`Error de autenticación: ${error.message}`);
        }
    };

    const cargarSugerenciasAdmin = async () => {
        const user = getAuthUser();
        if (!getAuthToken() || !user || user.rol !== 'ADMIN') {
            tablaBody.innerHTML = `
                <tr>
                    <td colspan="5" style="text-align: center; color: #9ca3af;">
                        Inicia sesión como administrador para ver el buzón de sugerencias.
                        <button class="btn" id="btn-admin-sug-login" style="margin-left: 10px;">Iniciar sesión</button>
                    </td>
                </tr>
            `;
            const btnLogin = document.getElementById('btn-admin-sug-login');
            if (btnLogin) {
                btnLogin.addEventListener('click', solicitarLoginAdmin);
            }
            return;
        }

        try {
            const sugerencias = await apiRequest('/api/sugerencias');
            tablaBody.innerHTML = '';

            if (!Array.isArray(sugerencias) || sugerencias.length === 0) {
                tablaBody.innerHTML = `
                    <tr>
                        <td colspan="5" style="text-align: center; color: #9ca3af;">No se han recibido sugerencias en el buzón.</td>
                    </tr>
                `;
                return;
            }

            sugerencias.forEach((sug) => {
                const fila = document.createElement('tr');
                const fechaFormateada = new Date(sug.fechaCreacion).toLocaleString('es-ES', {
                    year: 'numeric',
                    month: 'short',
                    day: 'numeric',
                    hour: '2-digit',
                    minute: '2-digit'
                });

                fila.innerHTML = `
                    <td><strong>${escapeHtml(sug.idSugerencia)}</strong></td>
                    <td>${escapeHtml(sug.nombre)}</td>
                    <td><a href="mailto:${escapeHtml(sug.email)}">${escapeHtml(sug.email)}</a></td>
                    <td>${escapeHtml(sug.mensaje)}</td>
                    <td>${fechaFormateada}</td>
                `;
                tablaBody.appendChild(fila);
            });
        } catch (error) {
            if (error.status === 401 || error.status === 403) {
                clearAuthSession();
                await cargarSugerenciasAdmin();
                return;
            }
            tablaBody.innerHTML = `
                <tr>
                    <td colspan="5" style="text-align: center; color: #ef4444;">Error al cargar sugerencias: ${escapeHtml(error.message)}</td>
                </tr>
            `;
        }
    };

    cargarSugerenciasAdmin();
});
