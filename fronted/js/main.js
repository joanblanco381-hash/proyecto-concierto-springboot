let cart = [];
let currentView = 'client-events';
let loadedEvents = [];

const appContainer = document.getElementById('app-container');
const cartModal = document.getElementById('cart-modal');
const btnOpenCart = document.getElementById('btn-open-cart');
const btnCloseCart = document.getElementById('close-cart');
const cartItemsContainer = document.getElementById('cart-items');
const cartTotalVal = document.getElementById('cart-total-val');
const checkoutForm = document.getElementById('checkout-form');
const btnGoToCheckout = document.getElementById('btn-go-to-checkout');

const hashEventKey = (text) => {
    const str = String(text || '');
    let hash = 0;
    for (let i = 0; i < str.length; i += 1) {
        hash = ((hash * 31) + str.charCodeAt(i)) >>> 0;
    }
    return hash;
};

const escapeXml = (str) => String(str || '').replace(/[&<>'"]/g,
    (tag) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', "'": '&#39;', '"': '&quot;' }[tag] || tag)
);

const buildEventPosterDataUri = (titulo, ciudad, seedIndex) => {
    const palettes = [
        ['#0f172a', '#c5a059'],
        ['#1e1b4b', '#818cf8'],
        ['#3b0764', '#f472b6'],
        ['#064e3b', '#34d399'],
        ['#450a0a', '#fb7185'],
        ['#172554', '#38bdf8']
    ];
    const palette = palettes[Math.abs(Number(seedIndex) || 0) % palettes.length];
    const safeTitle = escapeXml((titulo || 'Concierto en Vivo').slice(0, 28));
    const safeCity = escapeXml((ciudad || 'Colombia').slice(0, 22));
    const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 600 360"><defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="${palette[0]}"/><stop offset="100%" stop-color="#090d16"/></linearGradient></defs><rect width="600" height="360" fill="url(#g)"/><circle cx="480" cy="80" r="110" fill="${palette[1]}" fill-opacity="0.22"/><circle cx="120" cy="300" r="130" fill="${palette[1]}" fill-opacity="0.14"/><text x="40" y="135" fill="${palette[1]}" font-family="Segoe UI, sans-serif" font-size="18" font-weight="700" letter-spacing="3">${safeCity.toUpperCase()}</text><text x="40" y="190" fill="#ffffff" font-family="Segoe UI, sans-serif" font-size="30" font-weight="700">${safeTitle}</text><text x="40" y="235" fill="#cbd5e1" font-family="Segoe UI, sans-serif" font-size="16">Conciertos Conectados</text></svg>`;
    return `data:image/svg+xml;charset=UTF-8,${encodeURIComponent(svg)}`;
};

const normalizeEventText = (str) => String(str || '')
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .trim();

const EVENT_IMAGE_CATALOG = [
    {
        keywords: ['super concierto feria de cucuta', 'grupo firme'],
        img: 'https://www.tuboleta.com/sites/default/files/2026-05/WhatsApp%20Image%202026-05-25%20at%2011.14.35%20AM.jpeg'
    },
    {
        keywords: ['morat en vivo', 'morat'],
        img: 'https://images.unsplash.com/photo-1546708770-589dab7b22c7?auto=format&fit=crop&q=80&w=1600'
    },
    {
        keywords: ['festival urbano medellin', 'festival urbano'],
        img: 'https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&w=1600&q=80'
    },
    {
        keywords: ['noche de salsa y pop cali', 'salsa'],
        img: 'https://upload.wikimedia.org/wikipedia/commons/8/87/Troupe_salsa.jpg'
    },
    {
        keywords: ['carnaval concierto barranquilla', 'carnaval'],
        img: 'https://images.unsplash.com/photo-1492684223066-81342ee5ff30?auto=format&fit=crop&w=1600&q=80'
    },
    {
        keywords: ['gran noche de conciertos bucaramanga', 'gran noche de conciertos'],
        img: 'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?auto=format&fit=crop&w=800&q=80'
    }
];

const EXTRA_CONCERT_IMAGES = [
    'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=1600&q=80',
    'https://images.unsplash.com/photo-1507765463518-9194ab13fe64?auto=format&fit=crop&w=1600&q=80',
    'https://images.unsplash.com/photo-1442975433132-cb9580b88538?auto=format&fit=crop&q=80&w=1600',
    'https://images.unsplash.com/photo-1661160055089-4df7425cde27?auto=format&fit=crop&q=80&w=1600'
];

const resolveEventImage = (ev, category) => {
    const titulo = (ev && ev.titulo ? ev.titulo : '').trim();
    const ciudad = (ev && ev.recinto && ev.recinto.ciudad ? ev.recinto.ciudad : '').trim();
    const idNum = Number(ev && ev.idEvento);
    const seed = !Number.isNaN(idNum) && idNum > 0
        ? idNum - 1
        : hashEventKey(`${titulo}-${ciudad}`);
    const fallbackImg = buildEventPosterDataUri(titulo, ciudad, seed);
    const tituloNorm = normalizeEventText(titulo);

    const curated = EVENT_IMAGE_CATALOG.find(entry =>
        entry.keywords.some(kw => tituloNorm.includes(kw))
    );
    if (curated) {
        return { img: curated.img, fallbackImg };
    }

    if (typeof defaultEvents !== 'undefined' && Array.isArray(defaultEvents) && defaultEvents.length > 0) {
        const exact = defaultEvents.find(d => normalizeEventText(d.name) === tituloNorm);
        if (exact) {
            return { img: exact.img, fallbackImg };
        }

        const generoNorm = normalizeEventText(category);
        const genreMatches = defaultEvents.filter(d => normalizeEventText(d.category) === generoNorm);
        if (genreMatches.length > 0) {
            return { img: genreMatches[seed % genreMatches.length].img, fallbackImg };
        }
    }

    return {
        img: EXTRA_CONCERT_IMAGES[seed % EXTRA_CONCERT_IMAGES.length],
        fallbackImg
    };
};

const mapEventoFromApi = (ev) => {
    const artistas = Array.isArray(ev.artistas) ? ev.artistas : [];
    const localidades = Array.isArray(ev.localidades) ? ev.localidades : [];
    const principal = artistas.find(a => a.esPrincipal) || artistas[0];
    const category = principal && principal.genero ? principal.genero : 'Concierto';
    const generos = artistas.map(a => a.genero).filter(Boolean);
    const precios = localidades.map(l => Number(l.precio)).filter(p => !Number.isNaN(p));
    const minPrice = precios.length > 0 ? Math.min(...precios) : 0;
    const fechaStr = ev.fechaInicio ? String(ev.fechaInicio) : '';
    const partesFecha = fechaStr.split('T');
    const datePart = partesFecha[0] || '';
    const hourPart = partesFecha[1] ? partesFecha[1].slice(0, 5) : '';
    const resolvedImages = resolveEventImage(ev, category);

    return {
        id: String(ev.idEvento),
        idEvento: ev.idEvento,
        name: ev.titulo,
        desc: ev.descripcion || '',
        city: ev.recinto ? ev.recinto.ciudad : '',
        recintoNombre: ev.recinto ? ev.recinto.nombre : '',
        date: datePart,
        hour: hourPart,
        category,
        generos,
        estado: ev.estado,
        esDestacado: Boolean(ev.esDestacado),
        price: minPrice,
        localidades,
        artistas,
        img: resolvedImages.img,
        fallbackImg: resolvedImages.fallbackImg
    };
};

const fetchEventsFromApi = async () => {
    const data = await apiRequest('/api/eventos', { auth: false });
    loadedEvents = Array.isArray(data) ? data.map(mapEventoFromApi) : [];
    return loadedEvents;
};

const renderApp = () => {
    appContainer.innerHTML = '';
    if (currentView === 'client-events') {
        renderClientEvents();
    } else if (currentView === 'event-detail') {
        renderEventDetail(window.selectedEventId);
    } else if (currentView === 'admin-login') {
        renderAdminLogin();
    } else if (currentView === 'admin-dashboard') {
        renderAdminDashboard();
    }
    updateCartCount();
};

const renderClientEvents = async () => {
    const fallbackCategories = getStorageData('categories');

    appContainer.innerHTML = `
        <div class="container">
            <div class="filters-section">
                <input type="text" id="search-input" placeholder="Buscar por nombre en tiempo real...">
                <select id="filter-city">
                    <option value="">Todas las ciudades</option>
                    <option value="Barranquilla">Barranquilla</option>
                    <option value="Bogotá">Bogotá</option>
                    <option value="Bucaramanga">Bucaramanga</option>
                    <option value="Medellín">Medellín</option>
                    <option value="Cucuta">Cucuta</option>
                </select>
                <select id="filter-category">
                    <option value="">Todas las categorías</option>
                    ${fallbackCategories.map(c => `<option value="${c.name}">${c.name}</option>`).join('')}
                </select>
            </div>
            <div class="grid-events" id="events-display"></div>
        </div>
    `;

    const displayEvents = () => {
        const searchInput = document.getElementById('search-input');
        const citySelect = document.getElementById('filter-city');
        const catSelect = document.getElementById('filter-category');
        const display = document.getElementById('events-display');
        if (!searchInput || !citySelect || !catSelect || !display) return;

        const search = searchInput.value.toLowerCase();
        const city = citySelect.value;
        const cat = catSelect.value;

        const filtered = loadedEvents.filter(e => {
            const matchSearch = e.name.toLowerCase().includes(search);
            const matchCity = city === '' || e.city.toLowerCase() === city.toLowerCase();
            const matchCat = cat === '' || e.category.toLowerCase() === cat.toLowerCase() || e.generos.some(g => g.toLowerCase() === cat.toLowerCase());
            return matchSearch && matchCity && matchCat;
        });

        if (filtered.length === 0) {
            display.innerHTML = '<p>No hay eventos disponibles para mostrar.</p>';
            return;
        }

        display.innerHTML = filtered.map(e => `
            <div class="event-card">
                <img src="${e.img}" data-fallback="${e.fallbackImg}" onerror="this.onerror=null;this.src=this.dataset.fallback;" alt="${escapeXml(e.name)}">
                <div class="event-card-body">
                    <h3>${e.name}</h3>
                    <p>📍 ${e.city} | 📅 ${e.date} | ⏰ ${e.hour}</p>
                    <div class="price">$${e.price.toLocaleString()}</div>
                    <div style="display:flex; gap:0.5rem; margin-top:1rem;">
                        <button class="btn btn-view-detail" data-id="${e.id}" style="flex:1;">Ver Detalle</button>
                        <button class="btn btn-add-cart" data-id="${e.id}">🛒</button>
                    </div>
                </div>
            </div>
        `).join('');

        document.querySelectorAll('.btn-view-detail').forEach(b => b.addEventListener('click', (e) => {
            window.selectedEventId = e.currentTarget.dataset.id;
            currentView = 'event-detail';
            renderApp();
        }));
        document.querySelectorAll('.btn-add-cart').forEach(b => b.addEventListener('click', (e) => addToCart(e.currentTarget.dataset.id)));
    };

    document.getElementById('search-input').addEventListener('input', displayEvents);
    document.getElementById('filter-city').addEventListener('change', displayEvents);
    document.getElementById('filter-category').addEventListener('change', displayEvents);

    try {
        await fetchEventsFromApi();

        const citySelect = document.getElementById('filter-city');
        if (citySelect) {
            const existingCities = Array.from(citySelect.options).map(o => o.value.toLowerCase());
            loadedEvents.forEach(ev => {
                if (ev.city && !existingCities.includes(ev.city.toLowerCase())) {
                    const opt = document.createElement('option');
                    opt.value = ev.city;
                    opt.textContent = ev.city;
                    citySelect.appendChild(opt);
                    existingCities.push(ev.city.toLowerCase());
                }
            });
        }

        const catSelect = document.getElementById('filter-category');
        if (catSelect) {
            const existingCats = Array.from(catSelect.options).map(o => o.value.toLowerCase());
            loadedEvents.forEach(ev => {
                ev.generos.forEach(g => {
                    if (g && !existingCats.includes(g.toLowerCase())) {
                        const opt = document.createElement('option');
                        opt.value = g;
                        opt.textContent = g;
                        catSelect.appendChild(opt);
                        existingCats.push(g.toLowerCase());
                    }
                });
            });
        }

        displayEvents();
    } catch (error) {
        const display = document.getElementById('events-display');
        if (display) {
            display.innerHTML = `<p>No se pudieron cargar los eventos desde el servidor (${error.message}).</p>`;
        }
    }
};

const renderEventDetail = async (id) => {
    let ev = loadedEvents.find(e => e.id === String(id));
    try {
        const apiEv = await apiRequest(`/api/eventos/${encodeURIComponent(id)}`, { auth: false });
        ev = mapEventoFromApi(apiEv);
        const idx = loadedEvents.findIndex(e => e.id === ev.id);
        if (idx >= 0) {
            loadedEvents[idx] = ev;
        } else {
            loadedEvents.push(ev);
        }
    } catch {
    }

    if (!ev) {
        appContainer.innerHTML = `<div class="container"><p>Evento no encontrado</p></div>`;
        return;
    }

    const localidadesHtml = ev.localidades.length > 0
        ? `
            <div class="form-group" style="margin: 1rem 0;">
                <label for="select-localidad"><strong>Localidad:</strong></label>
                <select id="select-localidad" style="width:100%; margin-top:0.5rem;">
                    ${ev.localidades.map(l => `<option value="${l.idLocalidad}" data-precio="${l.precio}">${l.nombre} - $${Number(l.precio).toLocaleString()} (${l.entradasDisponibles} disponibles)</option>`).join('')}
                </select>
            </div>
        `
        : '<p style="color:#666; margin: 1rem 0;">Sin localidades configuradas.</p>';

    const initialPrice = ev.localidades.length > 0 ? Number(ev.localidades[0].precio) : ev.price;

    appContainer.innerHTML = `
        <div class="container" style="max-width: 800px; margin: 0 auto; background: white; padding: 2rem; border-radius: 10px; margin-top: 2rem;">
            <button class="btn btn-secondary" id="btn-back-home" style="margin-bottom: 1rem;">⬅ Volver</button>
            <img src="${ev.img}" data-fallback="${ev.fallbackImg}" onerror="this.onerror=null;this.src=this.dataset.fallback;" style="width:100%; max-height:400px; object-fit:cover; border-radius:10px;" alt="${escapeXml(ev.name)}">
            <h1 style="margin: 1rem 0;">${ev.name}</h1>
            <p style="font-size: 1.1rem; color: #555;">${ev.desc}</p>
            <hr style="margin: 1rem 0; border: 0; border-top: 1px solid #eee;">
            <p><strong>Ciudad:</strong> ${ev.city}${ev.recintoNombre ? ` (${ev.recintoNombre})` : ''}</p>
            <p><strong>Fecha:</strong> ${ev.date} | <strong>Hora:</strong> ${ev.hour} | <strong>Estado:</strong> ${ev.estado || 'N/A'}</p>
            ${localidadesHtml}
            <div class="price" id="detail-price" style="font-size: 1.8rem; margin: 1rem 0;">$${initialPrice.toLocaleString()}</div>
            <button class="btn" id="btn-add-cart-detail" style="width: 100%; padding: 1rem; font-size: 1.2rem;">Agregar al Carrito</button>
        </div>
    `;

    const selectLocalidad = document.getElementById('select-localidad');
    const detailPrice = document.getElementById('detail-price');
    if (selectLocalidad && detailPrice) {
        selectLocalidad.addEventListener('change', () => {
            const selectedOption = selectLocalidad.options[selectLocalidad.selectedIndex];
            const precio = Number(selectedOption.dataset.precio || 0);
            detailPrice.textContent = `$${precio.toLocaleString()}`;
        });
    }

    document.getElementById('btn-back-home').addEventListener('click', () => { currentView = 'client-events'; renderApp(); });
    document.getElementById('btn-add-cart-detail').addEventListener('click', () => {
        const idLoc = selectLocalidad ? Number(selectLocalidad.value) : null;
        addToCart(ev.id, idLoc);
    });
};

const addToCart = (id, idLocalidad = null) => {
    const ev = loadedEvents.find(e => e.id === String(id));
    if (!ev) return;

    if (ev.estado && ev.estado !== 'EN_VENTA') {
        alert(`El evento "${ev.name}" no está disponible para la venta (estado: ${ev.estado}).`);
        return;
    }

    const localidades = Array.isArray(ev.localidades) ? ev.localidades : [];
    const localidad = idLocalidad !== null
        ? localidades.find(l => Number(l.idLocalidad) === Number(idLocalidad))
        : (localidades.find(l => l.entradasDisponibles > 0) || localidades[0]);

    if (!localidad) {
        alert(`El evento "${ev.name}" no tiene localidades configuradas.`);
        return;
    }

    const yaEnCarrito = cart.filter(item => Number(item.idLocalidad) === Number(localidad.idLocalidad)).length;
    if (localidad.entradasDisponibles <= 0 || yaEnCarrito >= localidad.entradasDisponibles) {
        alert(`No hay suficientes cupos disponibles en la localidad "${localidad.nombre}".`);
        return;
    }

    cart.push({
        id: ev.id,
        idEvento: ev.idEvento,
        idLocalidad: localidad.idLocalidad,
        localidadNombre: localidad.nombre,
        name: ev.name,
        city: ev.city,
        price: Number(localidad.precio),
        img: ev.img,
        fallbackImg: ev.fallbackImg
    });
    updateCartCount();
    alert(`¡Entrada (${localidad.nombre}) para "${ev.name}" añadida al carrito!`);
};

const updateCartCount = () => {
    document.getElementById('cart-count').innerText = cart.length;
};

const openCartModal = () => {
    cartModal.style.display = 'flex';
    cartItemsContainer.innerHTML = cart.map(item => `
        <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:1rem; border-bottom:1px solid #eee; padding-bottom:0.5rem;">
            <div style="display:flex; align-items:center; gap:1rem;">
                <img src="${item.img}" data-fallback="${item.fallbackImg || ''}" onerror="if(this.dataset.fallback){this.onerror=null;this.src=this.dataset.fallback;}" style="width:50px; height:50px; object-fit:cover; border-radius:5px;">
                <div>
                    <h4>${item.name}</h4>
                    <p style="font-size:0.85rem; color:#666;">${item.city}${item.localidadNombre ? ` - ${item.localidadNombre}` : ''}</p>
                </div>
            </div>
            <strong>$${item.price.toLocaleString()}</strong>
        </div>
    `).join('');

    const total = cart.reduce((acc, item) => acc + item.price, 0);
    cartTotalVal.innerText = total.toLocaleString();

    if (cart.length === 0) {
        cartItemsContainer.innerHTML = `<p>El carrito está vacío.</p>`;
        btnGoToCheckout.classList.add('hidden');
    } else {
        btnGoToCheckout.classList.remove('hidden');
    }
};

const ensureClienteSession = async ({ documento, nombreCompleto, email, telefono, direccion }) => {
    const existingToken = getAuthToken();
    const existingUser = getAuthUser();
    if (existingToken && existingUser) {
        const isSameEmail = existingUser.email && existingUser.email.toLowerCase() === email.toLowerCase();
        if (existingUser.rol === 'ADMIN' || isSameEmail) {
            return existingUser;
        }
    }

    const password = prompt('Ingresa tu contraseña (mínimo 6 caracteres) para iniciar sesión o registrar tu cuenta:');
    if (!password) {
        throw new Error('Debes ingresar una contraseña para confirmar tu compra.');
    }

    try {
        const authLogin = await apiRequest('/api/auth/login', {
            method: 'POST',
            body: { email, password },
            auth: false
        });
        setAuthSession(authLogin);
        return authLogin.usuario;
    } catch (loginError) {
        if (loginError.status !== 401) {
            throw loginError;
        }
        const authRegistro = await apiRequest('/api/auth/registro', {
            method: 'POST',
            body: { documento, nombreCompleto, email, telefono, direccion, password },
            auth: false
        });
        setAuthSession(authRegistro);
        return authRegistro.usuario;
    }
};

document.getElementById('btn-nav-client').addEventListener('click', () => {
    currentView = 'client-events';
    document.getElementById('btn-nav-client').classList.add('active');
    document.getElementById('btn-nav-admin').classList.remove('active');
    renderApp();
});

document.getElementById('btn-nav-admin').addEventListener('click', () => {
    currentView = 'admin-login';
    document.getElementById('btn-nav-admin').classList.add('active');
    document.getElementById('btn-nav-client').classList.remove('active');
    renderApp();
});

document.getElementById('nav-logo').addEventListener('click', () => {
    currentView = 'client-events';
    renderApp();
});

btnOpenCart.addEventListener('click', openCartModal);
btnCloseCart.addEventListener('click', () => {
    cartModal.style.display = 'none';
    checkoutForm.classList.add('hidden');
});

btnGoToCheckout.addEventListener('click', () => {
    const user = getAuthUser();
    if (user) {
        const docInput = document.getElementById('cust-doc');
        const nameInput = document.getElementById('cust-name');
        const dirInput = document.getElementById('cust-dir');
        const telInput = document.getElementById('cust-tel');
        const emailInput = document.getElementById('cust-email');
        if (docInput && !docInput.value && user.documento) docInput.value = user.documento;
        if (nameInput && !nameInput.value && user.nombreCompleto) nameInput.value = user.nombreCompleto;
        if (dirInput && !dirInput.value && user.direccion) dirInput.value = user.direccion;
        if (telInput && !telInput.value && user.telefono) telInput.value = user.telefono;
        if (emailInput && !emailInput.value && user.email) emailInput.value = user.email;
    }
    checkoutForm.classList.remove('hidden');
    btnGoToCheckout.classList.add('hidden');
});

checkoutForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    if (cart.length === 0) return;

    const documento = document.getElementById('cust-doc').value.trim();
    const nombreCompleto = document.getElementById('cust-name').value.trim();
    const direccion = document.getElementById('cust-dir').value.trim();
    const telefono = document.getElementById('cust-tel').value.trim();
    const email = document.getElementById('cust-email').value.trim().toLowerCase();

    try {
        await ensureClienteSession({ documento, nombreCompleto, email, telefono, direccion });

        const agrupado = {};
        cart.forEach(item => {
            agrupado[item.idLocalidad] = (agrupado[item.idLocalidad] || 0) + 1;
        });
        const items = Object.entries(agrupado).map(([idLocalidad, cantidad]) => ({
            idLocalidad: Number(idLocalidad),
            cantidad
        }));

        const orden = await apiRequest('/api/ordenes', {
            method: 'POST',
            body: { documento, nombreCompleto, email, telefono, direccion, items }
        });

        const metodosValidos = ['TARJETA', 'PSE', 'NEQUI', 'EFECTIVO', 'TRANSFERENCIA'];
        const metodoIngresado = prompt(
            `Orden ${orden.codigoOrden} creada.\nTotal (con impuestos): $${Number(orden.total).toLocaleString()}\nIngresa método de pago (TARJETA, PSE, NEQUI, EFECTIVO, TRANSFERENCIA):`,
            'TARJETA'
        );

        if (!metodoIngresado) {
            alert(`La orden ${orden.codigoOrden} quedó en estado PENDIENTE.`);
            cart = [];
            checkoutForm.reset();
            checkoutForm.classList.add('hidden');
            cartModal.style.display = 'none';
            renderApp();
            return;
        }

        const metodoPago = metodoIngresado.trim().toUpperCase();
        if (!metodosValidos.includes(metodoPago)) {
            alert(`Método de pago no válido. La orden ${orden.codigoOrden} quedó en estado PENDIENTE.`);
            return;
        }

        await apiRequest('/api/pagos', {
            method: 'POST',
            body: {
                codigoOrden: orden.codigoOrden,
                metodoPago,
                monto: orden.total
            }
        });

        let detalleEntradas = '';
        try {
            const entradas = await apiRequest(`/api/entradas/orden/${encodeURIComponent(orden.codigoOrden)}`);
            if (Array.isArray(entradas) && entradas.length > 0) {
                detalleEntradas = `\nEntradas generadas:\n${entradas.map(en => `- ${en.nombreLocalidad}: ${en.codigoQr}`).join('\n')}`;
            }
        } catch {
        }

        alert(`¡Compra realizada con éxito! Orden: ${orden.codigoOrden}. Su boleta digital ha sido asignada.${detalleEntradas}`);

        cart = [];
        checkoutForm.reset();
        checkoutForm.classList.add('hidden');
        cartModal.style.display = 'none';
        renderApp();
    } catch (error) {
        alert(`No se pudo completar la compra: ${error.message}`);
    }
});

renderApp();
document.addEventListener('DOMContentLoaded', () => {
    const modal = document.getElementById('modalSugerencia');
    const btnSugerencia = document.getElementById('btnSugerencia');
    const closeBtn = document.querySelector('.modal-sugerencia-close');
    const formSugerencia = document.getElementById('formSugerencia');
    const tablaBody = document.querySelector('#tablaSugerencias tbody');

    if (btnSugerencia && modal && closeBtn) {
        btnSugerencia.addEventListener('click', () => {
            modal.style.display = 'block';
        });

        closeBtn.addEventListener('click', () => {
            modal.style.display = 'none';
        });

        window.addEventListener('click', (event) => {
            if (event.target === modal) {
                modal.style.display = 'none';
            }
        });
    }

    if (formSugerencia) {
        formSugerencia.addEventListener('submit', async (e) => {
            e.preventDefault();

            const sugerencia = {
                nombre: document.getElementById('nombre').value.trim(),
                email: document.getElementById('email').value.trim(),
                mensaje: document.getElementById('mensaje').value.trim()
            };

            try {
                await apiRequest('/api/sugerencias', {
                    method: 'POST',
                    body: sugerencia,
                    auth: Boolean(getAuthToken())
                });
                alert('¡Muchas gracias! Tu sugerencia ha sido enviada con éxito.');
                formSugerencia.reset();
                if (modal) modal.style.display = 'none';
                if (tablaBody) cargarSugerenciasEnTabla();
            } catch (error) {
                alert(`Error al enviar sugerencia: ${error.message}`);
            }
        });
    }

    async function cargarSugerenciasEnTabla() {
        if (!tablaBody) return;

        const user = getAuthUser();
        if (!getAuthToken() || !user || user.rol !== 'ADMIN') {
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

            sugerencias.forEach(sug => {
                const fila = document.createElement('tr');
                const fechaFormateada = new Date(sug.fechaCreacion).toLocaleString('es-ES', {
                    year: 'numeric', month: 'short', day: 'numeric',
                    hour: '2-digit', minute: '2-digit'
                });

                fila.innerHTML = `
                    <td><strong>${escapeHTML(String(sug.idSugerencia))}</strong></td>
                    <td>${escapeHTML(sug.nombre)}</td>
                    <td><a href="mailto:${escapeHTML(sug.email)}">${escapeHTML(sug.email)}</a></td>
                    <td>${escapeHTML(sug.mensaje)}</td>
                    <td>${fechaFormateada}</td>
                `;
                tablaBody.appendChild(fila);
            });
        } catch {
        }
    }

    function escapeHTML(str) {
        return String(str).replace(/[&<>'"]/g,
            tag => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', "'": '&#39;', '"': '&quot;' }[tag] || tag)
        );
    }

    cargarSugerenciasEnTabla();
});
