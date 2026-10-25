import { state, getById, today, field, form, request } from './core.js';
import { openModal, toast, refreshData } from './ui.js';

// Inventory, service catalog and employee workflows.
export function openPartModal() { openModal('Nauja sandėlio detalė', 'Užregistruokite naują atsargų poziciją.', form(field('Pavadinimas', 'name', 'text', '', null, true, true) + field('SKU / kodas', 'sku', 'text', '', null, false) + field('Gamintojas', 'manufacturer', 'text', '', null, false) + field('Matavimo vienetas', 'unit', 'text', 'vnt', null, true) + field('Vieneto kaina (€)', 'price', 'number', '0', null, true, false, 'min="0" step="0.01"') + field('Pradinis likutis', 'quantityInStock', 'number', '0', null, true, false, 'min="0"') + field('Minimalus likutis', 'minStockLevel', 'number', '0', null, true, false, 'min="0"'), 'Pridėti detalę'), async (d) => { await request('/parts', { method: 'POST', body: { name: d.name.trim(), sku: d.sku.trim() || null, manufacturer: d.manufacturer.trim() || null, unit: d.unit.trim(), price: Number(d.price), quantityInStock: Number(d.quantityInStock), minStockLevel: Number(d.minStockLevel) } }); toast('Detalė pridėta į sandėlį.'); }); }

export function restockPart(id) { const p = getById(state.parts, id); openModal('Papildyti sandėlį', `${p.name} · dabartinis likutis ${p.quantityInStock} ${p.unit || 'vnt'}.`, form(field('Papildomas kiekis', 'quantity', 'number', '1', null, true, false, 'min="1" step="1"'), 'Papildyti likutį'), async (d) => { await request(`/parts/${id}/stock?quantity=${Number(d.quantity)}`, { method: 'PATCH' }); toast('Sandėlio likutis papildytas.'); }); }

export function openServiceModal(service = null) { const s = service || {}; openModal(service ? 'Redaguoti paslaugą' : 'Nauja paslauga', 'Paslaugų katalogo įrašas.', form(field('Pavadinimas', 'name', 'text', s.name || '', null, true, true) + field('Bazinė kaina (€)', 'basePrice', 'number', s.basePrice || 0, null, true, false, 'min="0" step="0.01"') + field('Trukmė (min.)', 'estimatedDurationMinutes', 'number', s.estimatedDurationMinutes || 60, null, true, false, 'min="1"') + field('Aprašymas', 'description', 'textarea', s.description || '', null, false, true), service ? 'Išsaugoti pakeitimus' : 'Pridėti paslaugą'), async (d) => { const payload = { name: d.name.trim(), description: d.description.trim() || null, basePrice: Number(d.basePrice), estimatedDurationMinutes: Number(d.estimatedDurationMinutes) }; await request(service ? `/service-types/${service.id}` : '/service-types', { method: service ? 'PUT' : 'POST', body: payload }); toast(service ? 'Paslauga atnaujinta.' : 'Paslauga pridėta.'); }); }

export function editService(id) { openServiceModal(getById(state.serviceTypes, id)); }

export function openEmployeeModal() { openModal('Naujas darbuotojas', 'Užregistruokite komandos narį.', form(field('Vardas', 'firstName', 'text', '', null, true) + field('Pavardė', 'lastName', 'text', '', null, true) + field('Pareigos', 'position', 'text', '', null, true) + field('Telefonas', 'phone', 'tel', '', null, false) + field('El. paštas', 'email', 'email', '', null, false) + field('Įdarbinimo data', 'hiredDate', 'date', today(), null, false, true), 'Pridėti darbuotoją'), async (d) => { await request('/employees', { method: 'POST', body: { firstName: d.firstName.trim(), lastName: d.lastName.trim(), position: d.position.trim(), phone: d.phone.trim() || null, email: d.email.trim() || null, hiredDate: d.hiredDate || today() } }); toast('Darbuotojas pridėtas.'); }); }

export async function deactivate(resource, id) { const names = { 'clients': 'klientas', 'employees': 'darbuotojas', 'parts': 'detalė', 'service-types': 'paslauga', 'vehicles': 'automobilis' }; if (!confirm(`Ar tikrai norite deaktyvuoti įrašą (${names[resource] || resource})? Istoriniai duomenys bus išsaugoti.`))
    return; try {
    await request(`/${resource}/${id}/deactivate`, { method: 'PATCH' });
    toast('Įrašas deaktyvuotas.');
    await refreshData();
}
catch (e) {
    toast(e.message, true);
} }
