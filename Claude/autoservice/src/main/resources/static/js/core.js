import { demoSeed } from './demo-data.js';

// Shared application state, formatting helpers, API access and demo-mode data handling.

export const $ = (selector, root = document) => root.querySelector(selector);

export const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];

export const today = () => new Date().toISOString().slice(0, 10);

export const dateOffset = (days) => { const d = new Date(); d.setDate(d.getDate() + days); return d.toISOString().slice(0, 10); };

export const state = { clients: [], vehicles: [], employees: [], parts: [], serviceTypes: [], orders: [], appointments: [], invoices: [] };

export const uiState = { demoMode: false, currentPage: 'dashboard', orderFilter: 'ALL', tableSearch: '' };

let renderPageCallback = () => {};

export function registerPageRenderer(callback) {
    renderPageCallback = callback;
}

let sequence = 100;

const STORAGE_KEY = 'autodesk-demo-db-v1';

export const svg = {
    plus: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 5v14M5 12h14"/></svg>',
    calendar: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M16 3v4M8 3v4M3 10h18"/></svg>',
    arrow: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M5 12h14M13 6l6 6-6 6"/></svg>',
    more: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="5" cy="12" r="1"/><circle cx="12" cy="12" r="1"/><circle cx="19" cy="12" r="1"/></svg>',
    check: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="m5 12 4 4L19 6"/></svg>',
    box: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="m12 3 9 5-9 5-9-5 9-5Z"/><path d="m3 12 9 5 9-5M3 16l9 5 9-5"/></svg>'
};

export const labels = {
    NEW: 'Naujas', IN_PROGRESS: 'Vykdomas', COMPLETED: 'Užbaigtas', CANCELLED: 'Atšauktas',
    SCHEDULED: 'Suplanuotas', CONFIRMED: 'Patvirtintas', UNPAID: 'Neapmokėta', PARTIALLY_PAID: 'Dalinai apmokėta', PAID: 'Apmokėta', CASH: 'Grynaisiais', CARD: 'Kortele', TRANSFER: 'Pavedimu', OTHER: 'Kita'
};

export const statusClass = (status) => ({ NEW: 'status-new', IN_PROGRESS: 'status-progress', COMPLETED: 'status-completed', CANCELLED: 'status-cancelled', SCHEDULED: 'status-scheduled', CONFIRMED: 'status-confirmed', UNPAID: 'status-unpaid', PARTIALLY_PAID: 'status-partial', PAID: 'status-paid' }[status] || 'status-new');

export const statusPill = (status) => `<span class="status ${statusClass(status)}">${esc(labels[status] || status || '—')}</span>`;

export const esc = (value) => String(value ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

export const money = (value) => new Intl.NumberFormat('lt-LT', { style: 'currency', currency: 'EUR' }).format(Number(value || 0));

export const fmtDate = (value) => { if (!value)
    return '—'; const d = new Date(String(value).slice(0, 10) + 'T12:00:00'); return Number.isNaN(+d) ? esc(value) : d.toLocaleDateString('lt-LT', { year: 'numeric', month: 'short', day: 'numeric' }); };

export const fmtTime = (value) => String(value || '').slice(0, 5) || '—';

export const fullName = (person) => person ? `${person.firstName || ''} ${person.lastName || ''}`.trim() || '—' : '—';

export const carName = (vehicle) => vehicle ? `${vehicle.make || ''} ${vehicle.model || ''}`.trim() : 'Nepriskirtas automobilis';

export const plate = (vehicle) => vehicle && vehicle.licensePlate ? vehicle.licensePlate : '—';

export const getById = (collection, id) => collection.find(item => Number(item.id) === Number(id));

export const withId = (collection, id) => getById(collection, id) || null;

export const field = (label, name, type = 'text', value = '', options = null, required = false, full = false, extra = '') => {
    const id = `f_${name}`;
    let control = '';
    if (type === 'select') {
        control = `<select id="${id}" name="${name}" ${required ? 'required' : ''} ${extra}>${options.map(o => `<option value="${esc(o.value)}" ${String(value) === String(o.value) ? 'selected' : ''}>${esc(o.label)}</option>`).join('')}</select>`;
    }
    else if (type === 'textarea') {
        control = `<textarea id="${id}" name="${name}" ${required ? 'required' : ''} ${extra}>${esc(value)}</textarea>`;
    }
    else {
        control = `<input id="${id}" name="${name}" type="${type}" value="${esc(value)}" ${required ? 'required' : ''} ${extra}>`;
    }
    return `<div class="field ${full ? 'full' : ''}"><label for="${id}">${esc(label)}${required ? ' *' : ''}</label>${control}</div>`;
};

export const form = (contents, submitLabel = 'Išsaugoti') => `<form id="editorForm"><div class="form-grid">${contents}</div><div class="modal-footer"><button class="btn btn-secondary" type="button" onclick="closeModal()">Atšaukti</button><button class="btn btn-primary" type="submit">${esc(submitLabel)}</button></div></form>`;

export const options = (items, labelFn, idFn = (x) => x.id, initial = '') => [{ value: '', label: initial || 'Pasirinkite…' }, ...items.map(x => ({ value: idFn(x), label: labelFn(x) }))];

function seedRelatedData(data) {
    const findCar = id => data.vehicles.find(v => v.id === id);
    const findEmployee = id => data.employees.find(e => e.id === id);
    const findClient = id => data.clients.find(c => c.id === id);
    data.orders = [
        { id: 1, vehicle: findCar(1), employee: findEmployee(1), status: 'COMPLETED', description: 'Planinis techninis aptarnavimas', mileageAtService: 186500, subtotalParts: 75.8, subtotalServices: 65, discountAmount: 0, taxAmount: 29.57, totalPrice: 170.37, createdAt: new Date(Date.now() - 20 * 864e5).toISOString(), orderParts: [], orderServices: [] },
        { id: 2, vehicle: findCar(3), employee: findEmployee(2), status: 'COMPLETED', description: 'Priekinių stabdžių kaladėlių ir diskų keitimas', mileageAtService: 164200, subtotalParts: 152, subtotalServices: 140, discountAmount: 20, taxAmount: 57.12, totalPrice: 329.12, createdAt: new Date(Date.now() - 14 * 864e5).toISOString(), orderParts: [], orderServices: [] },
        { id: 3, vehicle: findCar(4), employee: findEmployee(4), status: 'COMPLETED', description: 'Padangų keitimas į žiemines, ratų geometrija', mileageAtService: 53800, subtotalParts: 0, subtotalServices: 90, discountAmount: 0, taxAmount: 18.9, totalPrice: 108.9, createdAt: new Date(Date.now() - 11 * 864e5).toISOString(), orderParts: [], orderServices: [] },
        { id: 4, vehicle: findCar(5), employee: findEmployee(2), status: 'IN_PROGRESS', description: 'Paskirstymo diržo keitimas', mileageAtService: 141800, subtotalParts: 155.5, subtotalServices: 220, discountAmount: 0, taxAmount: 78.86, totalPrice: 454.36, createdAt: new Date(Date.now() - 2 * 864e5).toISOString(), orderParts: [], orderServices: [] },
        { id: 5, vehicle: findCar(7), employee: findEmployee(3), status: 'IN_PROGRESS', description: 'Akumuliatoriaus keitimas ir diagnostika', mileageAtService: 75900, subtotalParts: 109, subtotalServices: 45, discountAmount: 0, taxAmount: 32.34, totalPrice: 186.34, createdAt: new Date(Date.now() - 864e5).toISOString(), orderParts: [], orderServices: [] },
        { id: 6, vehicle: findCar(2), employee: findEmployee(1), status: 'NEW', description: 'Pasiruošimas techninei apžiūrai', mileageAtService: 98000, subtotalParts: 0, subtotalServices: 0, discountAmount: 0, taxAmount: 0, totalPrice: 0, createdAt: new Date(Date.now() - 7200000).toISOString(), orderParts: [], orderServices: [] },
        { id: 7, vehicle: findCar(8), employee: findEmployee(2), status: 'CANCELLED', description: 'Oro kondicionieriaus pildymas (klientas atsisakė)', mileageAtService: 247800, subtotalParts: 0, subtotalServices: 0, discountAmount: 0, taxAmount: 0, totalPrice: 0, createdAt: new Date(Date.now() - 7 * 864e5).toISOString(), orderParts: [], orderServices: [] },
        { id: 8, vehicle: findCar(9), employee: findEmployee(1), status: 'COMPLETED', description: 'Alyvos keitimas ir kondicionieriaus pildymas', mileageAtService: 37500, subtotalParts: 48.4, subtotalServices: 90, discountAmount: 10, taxAmount: 26.96, totalPrice: 155.36, createdAt: new Date(Date.now() - 6 * 864e5).toISOString(), orderParts: [], orderServices: [] },
        { id: 9, vehicle: findCar(1), employee: findEmployee(2), status: 'COMPLETED', description: 'Uždegimo žvakių keitimas', mileageAtService: 172000, subtotalParts: 28.8, subtotalServices: 30, discountAmount: 0, taxAmount: 12.35, totalPrice: 71.15, createdAt: new Date(Date.now() - 121 * 864e5).toISOString(), orderParts: [], orderServices: [] }
    ];
    data.appointments = [
        { id: 1, client: findClient(1), vehicle: findCar(2), appointmentDate: dateOffset(1), appointmentTime: '09:00', status: 'CONFIRMED', notes: 'Pasiruošimas techninei apžiūrai' },
        { id: 2, client: findClient(2), vehicle: findCar(9), appointmentDate: dateOffset(2), appointmentTime: '11:30', status: 'SCHEDULED', notes: 'Planinis aptarnavimas' },
        { id: 3, client: findClient(3), vehicle: findCar(4), appointmentDate: dateOffset(3), appointmentTime: '14:00', status: 'SCHEDULED', notes: 'Ratų geometrijos patikra' },
        { id: 4, client: findClient(7), vehicle: null, appointmentDate: dateOffset(4), appointmentTime: '16:00', status: 'SCHEDULED', notes: 'Konsultacija, automobilis dar neįregistruotas' },
        { id: 5, client: findClient(5), vehicle: findCar(7), appointmentDate: dateOffset(5), appointmentTime: '10:15', status: 'CONFIRMED', notes: 'Stabdžių patikra' },
        { id: 6, client: findClient(4), vehicle: findCar(6), appointmentDate: dateOffset(7), appointmentTime: '08:30', status: 'SCHEDULED', notes: 'Variklio diagnostika' },
        { id: 7, client: findClient(6), vehicle: findCar(8), appointmentDate: dateOffset(-3), appointmentTime: '13:00', status: 'CANCELLED', notes: 'Klientas atšaukė vizitą' }
    ];
    data.invoices = [
        { id: 1, orderId: 1, amount: 170.37, paidAmount: 170.37, remainingAmount: 0, paymentStatus: 'PAID', issuedDate: dateOffset(-19), payments: [] },
        { id: 2, orderId: 2, amount: 329.12, paidAmount: 200, remainingAmount: 129.12, paymentStatus: 'PARTIALLY_PAID', issuedDate: dateOffset(-13), payments: [] },
        { id: 3, orderId: 3, amount: 108.90, paidAmount: 108.90, remainingAmount: 0, paymentStatus: 'PAID', issuedDate: dateOffset(-10), payments: [] },
        { id: 4, orderId: 8, amount: 155.36, paidAmount: 0, remainingAmount: 155.36, paymentStatus: 'UNPAID', issuedDate: dateOffset(-5), payments: [] },
        { id: 5, orderId: 9, amount: 71.15, paidAmount: 71.15, remainingAmount: 0, paymentStatus: 'PAID', issuedDate: dateOffset(-120), payments: [] }
    ];
    return data;
}

function readDemo() {
    try {
        const saved = localStorage.getItem(STORAGE_KEY);
        if (saved)
            return JSON.parse(saved);
    }
    catch (error) {
        console.warn('Demo storage read failed', error);
    }
    return seedRelatedData(demoSeed());
}

function saveDemo() {
    try {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    }
    catch (error) {
        console.warn('Demo storage save failed', error);
    }
}

function setState(source) { Object.keys(state).forEach(key => { state[key] = Array.isArray(source[key]) ? source[key] : []; }); const ids = Object.values(state).flat().map(item => Number(item.id) || 0); sequence = Math.max(sequence, ...ids); }

export async function request(path, options = {}) {
    const method = (options.method || 'GET').toUpperCase();
    if (uiState.demoMode)
        return mockRequest(path, method, options.body);
    const response = await fetch(path.startsWith('/api/') ? path : '/api' + path, {
        method,
        headers: options.body ? { 'Content-Type': 'application/json', ...(options.headers || {}) } : (options.headers || {}),
        body: options.body ? JSON.stringify(options.body) : undefined
    });
    const content = await response.text();
    let data = null;
    try {
        data = content ? JSON.parse(content) : null;
    }
    catch {
        data = content;
    }
    if (!response.ok) {
        const message = data && typeof data === 'object' ? (data.message || data.error || data.detail) : data;
        throw new Error(message || `Serverio klaida (${response.status})`);
    }
    return data;
}

function syncDemoRelations() {
    state.vehicles.forEach(v => { if (v.client && typeof v.client === 'number')
        v.client = withId(state.clients, v.client); });
    state.orders.forEach(o => { if (typeof o.vehicle === 'number')
        o.vehicle = withId(state.vehicles, o.vehicle); if (typeof o.employee === 'number')
        o.employee = withId(state.employees, o.employee); });
}

function recalcOrder(order) {
    const subtotalParts = Number(order.subtotalParts || 0), subtotalServices = Number(order.subtotalServices || 0), discount = Number(order.discountAmount || 0);
    const taxable = Math.max(0, subtotalParts + subtotalServices - discount);
    order.taxAmount = Math.round(taxable * .21 * 100) / 100;
    order.totalPrice = Math.round((taxable + order.taxAmount) * 100) / 100;
}

async function mockRequest(path, method, body) {
    const url = new URL(path, window.location.origin);
    const p = url.pathname.replace(/^\/api/, '');
    const q = url.searchParams;
    const parts = p.split('/').filter(Boolean);
    const id = Number(parts[1]);
    const clone = x => x == null ? x : JSON.parse(JSON.stringify(x));
    const collectionFor = root => ({ clients: 'clients', vehicles: 'vehicles', employees: 'employees', parts: 'parts', 'service-types': 'serviceTypes', orders: 'orders', appointments: 'appointments', invoices: 'invoices' }[root]);
    const rootKey = collectionFor(parts[0]);
    if (method === 'GET') {
        if (p === '/parts/low-stock')
            return clone(state.parts.filter(x => x.active !== false && Number(x.quantityInStock) <= Number(x.minStockLevel)));
        if (rootKey && parts.length === 1) {
            let values = state[rootKey];
            if (['clients', 'vehicles', 'employees', 'parts', 'serviceTypes'].includes(rootKey) && q.get('onlyActive') !== 'false')
                values = values.filter(x => x.active !== false);
            if (parts[0] === 'orders' && q.get('status'))
                values = values.filter(x => x.status === q.get('status'));
            if (parts[0] === 'appointments' && q.get('date'))
                values = values.filter(x => x.appointmentDate === q.get('date'));
            if (parts[0] === 'appointments' && q.get('from'))
                values = values.filter(x => x.appointmentDate >= q.get('from') && x.appointmentDate <= q.get('to'));
            if (parts[0] === 'appointments' && q.get('clientId'))
                values = values.filter(x => x.client && x.client.id === Number(q.get('clientId')));
            return clone(values);
        }
        if (parts[0] === 'vehicles' && parts[1] === 'by-client')
            return clone(state.vehicles.filter(v => v.client && v.client.id === Number(parts[2])));
        if (parts[0] === 'orders' && parts[2] === 'history')
            return [];
        if (parts[0] === 'invoices' && parts[1] === 'by-order')
            return clone(state.invoices.find(x => x.orderId === Number(parts[2])) || null);
        if (rootKey && parts.length === 2)
            return clone(getById(state[rootKey], id));
        if (parts[0] === 'invoices' && parts[2] === 'payments')
            return clone(getById(state.invoices, id)?.payments || []);
        return [];
    }
    if (method === 'POST' && p === '/clients') {
        const record = { ...body, id: ++sequence, active: true };
        state.clients.push(record);
        saveDemo();
        return clone(record);
    }
    if (method === 'PUT' && parts[0] === 'clients') {
        const rec = getById(state.clients, id);
        Object.assign(rec, body);
        saveDemo();
        return clone(rec);
    }
    if (method === 'PATCH' && parts[0] === 'clients' && parts[2] === 'deactivate') {
        const rec = getById(state.clients, id);
        rec.active = false;
        saveDemo();
        return clone(rec);
    }
    if (method === 'POST' && parts[0] === 'vehicles' && parts[1] === 'client') {
        const client = getById(state.clients, Number(parts[2]));
        const rec = { ...body, id: ++sequence, client, active: true };
        state.vehicles.push(rec);
        saveDemo();
        return clone(rec);
    }
    if (method === 'PUT' && parts[0] === 'vehicles') {
        const rec = getById(state.vehicles, id);
        Object.assign(rec, body);
        saveDemo();
        return clone(rec);
    }
    if (method === 'PATCH' && parts[0] === 'vehicles' && parts[2] === 'mileage') {
        const rec = getById(state.vehicles, id);
        rec.mileageKm = Number(q.get('mileageKm'));
        saveDemo();
        return clone(rec);
    }
    if (method === 'PATCH' && parts[0] === 'vehicles' && parts[2] === 'deactivate') {
        const rec = getById(state.vehicles, id);
        rec.active = false;
        saveDemo();
        return clone(rec);
    }
    if (method === 'POST' && parts[0] === 'appointments' && parts[1] === 'client') {
        const client = getById(state.clients, Number(parts[2]));
        const vehicle = q.get('vehicleId') ? getById(state.vehicles, Number(q.get('vehicleId'))) : null;
        const rec = { ...body, id: ++sequence, client, vehicle };
        state.appointments.push(rec);
        saveDemo();
        return clone(rec);
    }
    if (method === 'PUT' && parts[0] === 'appointments') {
        const rec = getById(state.appointments, id);
        Object.assign(rec, body);
        saveDemo();
        return clone(rec);
    }
    if (method === 'PATCH' && parts[0] === 'appointments' && parts[2] === 'status') {
        const rec = getById(state.appointments, id);
        rec.status = q.get('status');
        saveDemo();
        return clone(rec);
    }
    if (method === 'DELETE' && parts[0] === 'appointments') {
        state.appointments = state.appointments.filter(x => x.id !== id);
        saveDemo();
        return null;
    }
    if (method === 'POST' && p === '/orders') {
        const vehicle = getById(state.vehicles, Number(body.vehicleId));
        const employee = body.employeeId ? getById(state.employees, Number(body.employeeId)) : null;
        const rec = { id: ++sequence, vehicle, employee, status: 'NEW', description: body.description, mileageAtService: Number(body.mileageAtService || vehicle?.mileageKm || 0), subtotalParts: 0, subtotalServices: 0, discountAmount: 0, taxAmount: 0, totalPrice: 0, createdAt: new Date().toISOString(), orderParts: [], orderServices: [] };
        state.orders.unshift(rec);
        saveDemo();
        return clone(rec);
    }
    if (method === 'PATCH' && parts[0] === 'orders' && parts[2] === 'status') {
        const rec = getById(state.orders, id);
        rec.status = q.get('status');
        if (rec.status === 'COMPLETED')
            rec.completedAt = new Date().toISOString();
        saveDemo();
        return clone(rec);
    }
    if (method === 'PATCH' && parts[0] === 'orders' && parts[2] === 'employee') {
        const rec = getById(state.orders, id);
        rec.employee = getById(state.employees, Number(q.get('employeeId')));
        saveDemo();
        return clone(rec);
    }
    if (method === 'POST' && parts[0] === 'orders' && parts[2] === 'parts') {
        const order = getById(state.orders, id), part = getById(state.parts, Number(q.get('partId'))), qty = Number(q.get('quantity'));
        if (!part || qty < 1 || part.quantityInStock < qty)
            throw new Error('Nepakanka detalės likučio sandėlyje.');
        part.quantityInStock -= qty;
        order.orderParts = order.orderParts || [];
        order.orderParts.push({ id: ++sequence, part, quantity: qty, unitPrice: Number(part.price) });
        order.subtotalParts = Number(order.subtotalParts || 0) + Number(part.price) * qty;
        recalcOrder(order);
        saveDemo();
        return clone(order);
    }
    if (method === 'POST' && parts[0] === 'orders' && parts[2] === 'services') {
        const order = getById(state.orders, id), service = getById(state.serviceTypes, Number(q.get('serviceTypeId')));
        if (!service)
            throw new Error('Paslauga nerasta.');
        const price = q.get('price') ? Number(q.get('price')) : Number(service.basePrice);
        order.orderServices = order.orderServices || [];
        order.orderServices.push({ id: ++sequence, serviceType: service, price });
        order.subtotalServices = Number(order.subtotalServices || 0) + price;
        recalcOrder(order);
        saveDemo();
        return clone(order);
    }
    if (method === 'PATCH' && parts[0] === 'orders' && parts[2] === 'discount') {
        const rec = getById(state.orders, id);
        rec.discountAmount = Number(q.get('amount'));
        recalcOrder(rec);
        saveDemo();
        return clone(rec);
    }
    if (method === 'POST' && p === '/parts') {
        const rec = { ...body, id: ++sequence, active: true };
        state.parts.push(rec);
        saveDemo();
        return clone(rec);
    }
    if (method === 'PUT' && parts[0] === 'parts') {
        const rec = getById(state.parts, id);
        Object.assign(rec, body);
        saveDemo();
        return clone(rec);
    }
    if (method === 'PATCH' && parts[0] === 'parts' && parts[2] === 'stock') {
        const rec = getById(state.parts, id);
        rec.quantityInStock = Number(rec.quantityInStock) + Number(q.get('quantity'));
        saveDemo();
        return clone(rec);
    }
    if (method === 'PATCH' && parts[0] === 'parts' && parts[2] === 'deactivate') {
        const rec = getById(state.parts, id);
        rec.active = false;
        saveDemo();
        return clone(rec);
    }
    if (method === 'POST' && p === '/employees') {
        const rec = { ...body, id: ++sequence, active: true };
        state.employees.push(rec);
        saveDemo();
        return clone(rec);
    }
    if (method === 'PUT' && parts[0] === 'employees') {
        const rec = getById(state.employees, id);
        Object.assign(rec, body);
        saveDemo();
        return clone(rec);
    }
    if (method === 'PATCH' && parts[0] === 'employees' && parts[2] === 'deactivate') {
        const rec = getById(state.employees, id);
        rec.active = false;
        saveDemo();
        return clone(rec);
    }
    if (method === 'POST' && p === '/service-types') {
        const rec = { ...body, id: ++sequence, active: true };
        state.serviceTypes.push(rec);
        saveDemo();
        return clone(rec);
    }
    if (method === 'PUT' && parts[0] === 'service-types') {
        const rec = getById(state.serviceTypes, id);
        Object.assign(rec, body);
        saveDemo();
        return clone(rec);
    }
    if (method === 'PATCH' && parts[0] === 'service-types' && parts[2] === 'deactivate') {
        const rec = getById(state.serviceTypes, id);
        rec.active = false;
        saveDemo();
        return clone(rec);
    }
    if (method === 'POST' && parts[0] === 'invoices' && parts[1] === 'order') {
        const order = getById(state.orders, Number(parts[2]));
        if (order.status !== 'COMPLETED')
            throw new Error('Sąskaitą galima sukurti tik užbaigtam užsakymui.');
        if (state.invoices.some(i => i.orderId === order.id))
            throw new Error('Šiam užsakymui sąskaita jau sukurta.');
        const rec = { id: ++sequence, orderId: order.id, amount: Number(order.totalPrice), paidAmount: 0, remainingAmount: Number(order.totalPrice), paymentStatus: 'UNPAID', issuedDate: today(), payments: [] };
        state.invoices.push(rec);
        saveDemo();
        return clone(rec);
    }
    if (method === 'POST' && parts[0] === 'invoices' && parts[2] === 'payments') {
        const rec = getById(state.invoices, id);
        const pay = { amount: Number(body.amount), paymentMethod: body.paymentMethod, paidAt: new Date().toISOString() };
        rec.payments = rec.payments || [];
        rec.payments.push(pay);
        rec.paidAmount = Number(rec.paidAmount || 0) + pay.amount;
        rec.remainingAmount = Math.max(0, Number(rec.amount) - rec.paidAmount);
        rec.paymentStatus = rec.remainingAmount === 0 ? 'PAID' : rec.paidAmount > 0 ? 'PARTIALLY_PAID' : 'UNPAID';
        saveDemo();
        return clone(rec);
    }
    if (method === 'POST' && parts[0] === 'invoices' && parts[2] === 'pay-in-full') {
        const rec = getById(state.invoices, id);
        rec.payments = rec.payments || [];
        if (Number(rec.remainingAmount) > 0)
            rec.payments.push({ amount: Number(rec.remainingAmount), paymentMethod: q.get('method'), paidAt: new Date().toISOString() });
        rec.paidAmount = Number(rec.amount);
        rec.remainingAmount = 0;
        rec.paymentStatus = 'PAID';
        saveDemo();
        return clone(rec);
    }
    throw new Error(`Šis veiksmas demonstraciniame režime nepalaikomas: ${method} ${p}`);
}

export async function loadData() {
    try {
        const [clients, vehicles, employees, parts, serviceTypes, orders, appointments, invoices] = await Promise.all([
            request('/clients?onlyActive=true'), request('/vehicles?onlyActive=true'), request('/employees?onlyActive=true'),
            request('/parts?onlyActive=true'), request('/service-types?onlyActive=true'), request('/orders'), request('/appointments'), request('/invoices')
        ]);
        if (![clients, vehicles, employees, parts, serviceTypes, orders, appointments, invoices].every(Array.isArray))
            throw new Error('API grąžino netikėto formato duomenis.');
        setState({ clients, vehicles, employees, parts, serviceTypes, orders, appointments, invoices });
        uiState.demoMode = false;
        updateConnectionNotice();
    }
    catch (error) {
        console.info('API neprieinamas, įjungiamas lokalus demonstracinis režimas:', error.message);
        uiState.demoMode = true;
        setState(readDemo());
        syncDemoRelations();
        updateConnectionNotice();
    }
    updateNavCounts();
    renderPageCallback();
}

export function updateConnectionNotice() {
    const notice = $('#connectionNotice');
    if (uiState.demoMode) {
        notice.className = 'notice demo';
        notice.innerHTML = `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="12" r="9"/><path d="M12 8v4M12 16h.01"/></svg><div><strong>Demonstracinis režimas.</strong> Rodomi pavyzdiniai duomenys, pakeitimai saugomi šioje naršyklėje. Norint dirbti su tikra DB, paleisk „Spring Boot“ projektą ir PostgreSQL.</div>`;
    }
    else {
        notice.className = 'notice live';
        notice.innerHTML = `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="m5 12 4 4L19 6"/></svg><div><strong>Duomenų bazė prijungta.</strong> Svetainė dirba su serverio duomenimis. Visi įrašai saugomi PostgreSQL duomenų bazėje.</div>`;
    }
}

export function updateNavCounts() {
    $('#navOrders').textContent = state.orders.filter(o => !['COMPLETED', 'CANCELLED'].includes(o.status)).length;
    $('#navStock').textContent = state.parts.filter(p => p.active !== false && Number(p.quantityInStock) <= Number(p.minStockLevel)).length;
}

export function toggleSidebar(force) {
    const open = typeof force === 'boolean' ? force : !$('#sidebar').classList.contains('open');
    $('#sidebar').classList.toggle('open', open);
    $('#mobileOverlay').classList.toggle('open', open);
}

export function goPage(page) {
    uiState.currentPage = page;
    uiState.tableSearch = '';
    $$('.nav-item[data-page]').forEach(el => el.classList.toggle('active', el.dataset.page === page));
    $('#globalSearch').value = '';
    const button = $(`.nav-item[data-page="${page}"]`);
    const name = button ? button.textContent.trim().replace(/\d+$/, '').trim() : 'Apžvalga';
    $('#pageHeading').textContent = name;
    $('#breadcrumbs').textContent = `Serviso valdymas / ${name}`;
    toggleSidebar(false);
    renderPageCallback();
    window.scrollTo({ top: 0, behavior: 'smooth' });
}
