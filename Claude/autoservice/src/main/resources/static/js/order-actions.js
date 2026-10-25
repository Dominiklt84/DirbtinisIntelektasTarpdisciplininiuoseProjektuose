import { $, state, getById, field, form, options, carName, plate, fullName, request, esc, statusPill, money, svg, goPage } from './core.js';
import { openModal, closeModal, toast, refreshData } from './ui.js';
import { renderPage } from './views.js';

// Repair-order creation, status changes, parts, services and assignment.
export function openOrderModal() { if (!state.vehicles.length) {
    toast('Pirmiausia užregistruokite automobilį.', true);
    return;
} openModal('Naujas remonto užsakymas', 'Pradėkite remonto darbą parinkdami automobilį ir atsakingą mechaniką.', form(field('Automobilis', 'vehicleId', 'select', '', options(state.vehicles, v => `${carName(v)} · ${plate(v)} · ${fullName(v.client)}`), true, true) + field('Atsakingas mechanikas', 'employeeId', 'select', '', options(state.employees.filter(e => e.active !== false), fullName, x => x.id, 'Nepriskirtas'), false) + field('Rida remonto metu, km', 'mileageAtService', 'number', '', null, false) + field('Problemos / darbų aprašymas', 'description', 'textarea', '', null, true, true), 'Sukurti užsakymą'), async (d) => { const vehicle = getById(state.vehicles, Number(d.vehicleId)); const payload = { vehicleId: Number(d.vehicleId), employeeId: d.employeeId ? Number(d.employeeId) : null, mileageAtService: d.mileageAtService ? Number(d.mileageAtService) : Number(vehicle?.mileageKm || 0), description: d.description.trim() }; await request('/orders', { method: 'POST', body: payload }); toast('Naujas remonto užsakymas sukurtas.'); goPage('orders'); }); }

export async function changeOrderStatus(id, status) { if (!status)
    return; try {
    const changedBy = state.employees[0]?.id;
    await request(`/orders/${id}/status?status=${encodeURIComponent(status)}${changedBy ? '&changedBy=' + changedBy : ''}`, { method: 'PATCH' });
    toast('Užsakymo būsena atnaujinta.');
    await refreshData();
}
catch (e) {
    toast(e.message, true);
    renderPage();
} }

export function openOrderActions(id) {
    const o = getById(state.orders, id);
    if (!o)
        return;
    const parts = state.parts.filter(p => p.active !== false && Number(p.quantityInStock) > 0);
    const services = state.serviceTypes.filter(s => s.active !== false);
    const employ = state.employees.filter(e => e.active !== false);
    const editable = !['COMPLETED', 'CANCELLED'].includes(o.status);
    let html = `<div style="display:grid;gap:16px"><div style="display:flex;align-items:flex-start;justify-content:space-between;gap:12px"><div><span class="order-id">#OS-${String(o.id).padStart(4, '0')}</span><h3 style="margin:7px 0 4px;font-size:15px">${esc(carName(o.vehicle))}</h3><div style="color:var(--muted);font-size:11px">${esc(plate(o.vehicle))} · ${esc(fullName(o.vehicle?.client))}</div></div>${statusPill(o.status)}</div><div class="panel" style="box-shadow:none"><div style="padding:14px 15px"><div style="font-size:11px;color:var(--muted);margin-bottom:6px">Darbų aprašymas</div><div style="font-size:12px;font-weight:650">${esc(o.description || '—')}</div><div style="display:flex;gap:10px;flex-wrap:wrap;margin-top:14px"><div><div style="font-size:10px;color:var(--muted)">Dalys</div><strong>${money(o.subtotalParts)}</strong></div><div><div style="font-size:10px;color:var(--muted)">Paslaugos</div><strong>${money(o.subtotalServices)}</strong></div><div><div style="font-size:10px;color:var(--muted)">Nuolaida</div><strong>${money(o.discountAmount)}</strong></div><div><div style="font-size:10px;color:var(--muted)">PVM</div><strong>${money(o.taxAmount)}</strong></div><div><div style="font-size:10px;color:var(--muted)">Iš viso</div><strong style="color:var(--site-primary);font-size:16px">${money(o.totalPrice)}</strong></div></div></div></div>`;
    if (editable) {
        html += `<div class="field"><label for="assignEmployee">Atsakingas mechanikas</label><div style="display:flex;gap:8px"><select id="assignEmployee" style="flex:1;border:1px solid var(--line);border-radius:8px;background:transparent;color:inherit;padding:10px">${employ.map(e => `<option value="${e.id}" ${o.employee?.id === e.id ? 'selected' : ''}>${esc(fullName(e))}</option>`).join('')}</select><button class="btn btn-secondary" onclick="assignOrderEmployee(${id})">Priskirti</button></div></div>`;
        html += `<form id="orderPartForm"><div class="form-grid">${field('Pridėti detalę', 'partId', 'select', '', options(parts, p => `${p.name} · likutis ${p.quantityInStock} · ${money(p.price)}`), true) + field('Kiekis', 'quantity', 'number', '1', null, true, false, 'min="1"')}</div><div class="modal-footer" style="margin-top:10px"><button class="btn btn-secondary" type="submit">+ Pridėti detalę</button></div></form>`;
        html += `<form id="orderServiceForm"><div class="form-grid">${field('Pridėti paslaugą', 'serviceTypeId', 'select', '', options(services, s => `${s.name} · ${money(s.basePrice)}`), true) + field('Kaina (€)', 'price', 'number', '', null, false, false, 'step="0.01" min="0"')}</div><div class="modal-footer" style="margin-top:10px"><button class="btn btn-secondary" type="submit">+ Pridėti paslaugą</button></div></form>`;
        html += `<form id="discountForm"><div class="form-grid">${field('Nuolaida (€)', 'amount', 'number', Number(o.discountAmount || 0), null, true, false, `min="0" max="${Number(o.subtotalParts || 0) + Number(o.subtotalServices || 0)}" step="0.01"`)}</div><div class="modal-footer" style="margin-top:10px"><button class="btn btn-secondary" type="submit">Pritaikyti nuolaidą</button></div></form>`;
        if (o.status === 'COMPLETED') { }
        else {
            html += `<button class="btn btn-primary" style="width:100%" onclick="changeOrderStatusFromModal(${id},'COMPLETED')">${svg.check} Užbaigti užsakymą</button>`;
        }
    }
    if ((o.orderParts || []).length || (o.orderServices || []).length)
        html += `<div><strong style="font-size:12px">Darbų eilutės</strong><div style="margin-top:8px;display:grid;gap:6px">${(o.orderParts || []).map(x => `<div style="display:flex;justify-content:space-between;font-size:11px;color:var(--muted-strong)"><span>${esc(x.part?.name || 'Detalė')} × ${x.quantity}</span><span>${money(x.unitPrice * x.quantity)}</span></div>`).join('')}${(o.orderServices || []).map(x => `<div style="display:flex;justify-content:space-between;font-size:11px;color:var(--muted-strong)"><span>${esc(x.serviceType?.name || 'Paslauga')}</span><span>${money(x.price)}</span></div>`).join('')}</div></div>`;
    html += `<div class="modal-footer"><button class="btn btn-secondary" onclick="closeModal()">Uždaryti</button>${o.status === 'COMPLETED' && !state.invoices.some(i => i.orderId === o.id) ? `<button class="btn btn-primary" onclick="createInvoice(${o.id})">Sukurti sąskaitą</button>` : ''}</div></div>`;
    openModal('Užsakymo valdymas', 'Keiskite atsakingą darbuotoją ir darbų eilutes.', html, null);
    const pf = $('#orderPartForm');
    if (pf)
        pf.addEventListener('submit', async (e) => { e.preventDefault(); const d = Object.fromEntries(new FormData(pf)); try {
            await request(`/orders/${id}/parts?partId=${Number(d.partId)}&quantity=${Number(d.quantity)}`, { method: 'POST' });
            toast('Detalė pridėta, sandėlio likutis atnaujintas.');
            closeModal();
            await refreshData();
            openOrderActions(id);
        }
        catch (err) {
            toast(err.message, true);
        } });
    const sf = $('#orderServiceForm');
    if (sf)
        sf.addEventListener('submit', async (e) => { e.preventDefault(); const d = Object.fromEntries(new FormData(sf)); try {
            await request(`/orders/${id}/services?serviceTypeId=${Number(d.serviceTypeId)}${d.price ? ('&price=' + Number(d.price)) : ''}`, { method: 'POST' });
            toast('Paslauga pridėta prie užsakymo.');
            closeModal();
            await refreshData();
            openOrderActions(id);
        }
        catch (err) {
            toast(err.message, true);
        } });
    const df = $('#discountForm');
    if (df)
        df.addEventListener('submit', async (e) => { e.preventDefault(); const d = Object.fromEntries(new FormData(df)); try {
            await request(`/orders/${id}/discount?amount=${Number(d.amount)}`, { method: 'PATCH' });
            toast('Nuolaida pritaikyta.');
            closeModal();
            await refreshData();
            openOrderActions(id);
        }
        catch (err) {
            toast(err.message, true);
        } });
}

export async function assignOrderEmployee(id) { const employeeId = $('#assignEmployee')?.value; if (!employeeId) {
    toast('Pasirinkite mechaniką.', true);
    return;
} try {
    await request(`/orders/${id}/employee?employeeId=${Number(employeeId)}`, { method: 'PATCH' });
    toast('Mechanikas priskirtas.');
    closeModal();
    await refreshData();
    openOrderActions(id);
}
catch (e) {
    toast(e.message, true);
} }

export async function changeOrderStatusFromModal(id, status) { await changeOrderStatus(id, status); closeModal(); if (status === 'COMPLETED')
    openModal('Užsakymas užbaigtas', 'Užbaigto užsakymo informaciją rasite sąraše.', '<div class="modal-footer"><button class="btn btn-secondary" onclick="closeModal()">Gerai</button></div>', null); }
