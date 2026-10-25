// Sample dataset for standalone/demo mode.
// Deterministic starter records for browser-only demo mode.

export const demoSeed = () => ({
    clients: [
        { id: 1, firstName: 'Jonas', lastName: 'Jonaitis', phone: '+370 600 11111', email: 'jonas.jonaitis@example.lt', address: 'Vilnius, Gedimino pr. 10', active: true },
        { id: 2, firstName: 'Petras', lastName: 'Petraitis', phone: '+370 600 22222', email: 'petras.petraitis@example.lt', address: 'Kaunas, Laisvės al. 25', active: true },
        { id: 3, firstName: 'Ona', lastName: 'Kazlauskienė', phone: '+370 600 33333', email: 'ona.kazlauskiene@example.lt', address: 'Klaipėda, Taikos pr. 5', active: true },
        { id: 4, firstName: 'Tomas', lastName: 'Vaitkus', phone: '+370 600 44444', email: 'tomas.vaitkus@example.lt', address: 'Vilnius, Ukmergės g. 40', active: true },
        { id: 5, firstName: 'Rūta', lastName: 'Stankevičiūtė', phone: '+370 600 55555', email: 'ruta.stankeviciute@example.lt', address: 'Šiauliai, Vilniaus g. 100', active: true },
        { id: 6, firstName: 'Mindaugas', lastName: 'Butkus', phone: '+370 600 66666', email: '', address: 'Panevėžys, Respublikos g. 8', active: true },
        { id: 7, firstName: 'Lina', lastName: 'Grigaitė', phone: '+370 600 77777', email: 'lina.grigaite@example.lt', address: 'Vilnius, Konstitucijos pr. 3', active: true }
    ],
    vehicles: [
        { id: 1, client: { id: 1, firstName: 'Jonas', lastName: 'Jonaitis' }, make: 'Audi', model: 'A4', manufactureYear: 2015, licensePlate: 'ABC123', color: 'Juoda', mileageKm: 186500, active: true },
        { id: 2, client: { id: 1, firstName: 'Jonas', lastName: 'Jonaitis' }, make: 'Volkswagen', model: 'Golf', manufactureYear: 2018, licensePlate: 'HJK456', color: 'Pilka', mileageKm: 98000, active: true },
        { id: 3, client: { id: 2, firstName: 'Petras', lastName: 'Petraitis' }, make: 'BMW', model: '320d', manufactureYear: 2017, licensePlate: 'KLP321', color: 'Juoda', mileageKm: 164200, active: true },
        { id: 4, client: { id: 3, firstName: 'Ona', lastName: 'Kazlauskienė' }, make: 'Toyota', model: 'Corolla', manufactureYear: 2020, licensePlate: 'MNO789', color: 'Balta', mileageKm: 53800, active: true },
        { id: 5, client: { id: 4, firstName: 'Tomas', lastName: 'Vaitkus' }, make: 'Škoda', model: 'Octavia', manufactureYear: 2019, licensePlate: 'PQR123', color: 'Mėlyna', mileageKm: 141800, active: true },
        { id: 6, client: { id: 4, firstName: 'Tomas', lastName: 'Vaitkus' }, make: 'Ford', model: 'Focus', manufactureYear: 2016, licensePlate: 'STU456', color: 'Sidabrinė', mileageKm: 122000, active: true },
        { id: 7, client: { id: 5, firstName: 'Rūta', lastName: 'Stankevičiūtė' }, make: 'Volvo', model: 'XC60', manufactureYear: 2021, licensePlate: 'VWX789', color: 'Pilka', mileageKm: 75900, active: true },
        { id: 8, client: { id: 6, firstName: 'Mindaugas', lastName: 'Butkus' }, make: 'Opel', model: 'Astra', manufactureYear: 2014, licensePlate: 'ZAB234', color: 'Raudona', mileageKm: 247800, active: true },
        { id: 9, client: { id: 2, firstName: 'Petras', lastName: 'Petraitis' }, make: 'Mercedes-Benz', model: 'C klasė', manufactureYear: 2022, licensePlate: 'CDE567', color: 'Juoda', mileageKm: 37500, active: true }
    ],
    employees: [
        { id: 1, firstName: 'Mantas', lastName: 'Jankauskas', position: 'Vyr. mechanikas', phone: '+370 610 10001', email: 'mantas@autodesk.lt', active: true },
        { id: 2, firstName: 'Darius', lastName: 'Petrauskas', position: 'Mechanikas', phone: '+370 610 10002', email: 'darius@autodesk.lt', active: true },
        { id: 3, firstName: 'Lukas', lastName: 'Kazlauskas', position: 'Diagnostikas', phone: '+370 610 10003', email: 'lukas@autodesk.lt', active: true },
        { id: 4, firstName: 'Paulius', lastName: 'Vaitkus', position: 'Padangų specialistas', phone: '+370 610 10004', email: 'paulius@autodesk.lt', active: true },
        { id: 5, firstName: 'Eglė', lastName: 'Šimkutė', position: 'Administratorė', phone: '+370 610 10005', email: 'egle@autodesk.lt', active: true },
        { id: 6, firstName: 'Arnas', lastName: 'Butkus', position: 'Mechanikas', phone: '+370 610 10006', email: 'arnas@autodesk.lt', active: true }
    ],
    parts: [
        { id: 1, sku: 'OIL-5W30-5L', name: 'Variklio alyva 5W-30 (5 l)', manufacturer: 'Castrol', unit: 'vnt', price: 39.90, quantityInStock: 18, minStockLevel: 5, active: true },
        { id: 2, sku: 'FLT-OIL-001', name: 'Tepalo filtras', manufacturer: 'Mann-Filter', unit: 'vnt', price: 8.50, quantityInStock: 22, minStockLevel: 6, active: true },
        { id: 3, sku: 'FLT-AIR-004', name: 'Oro filtras', manufacturer: 'Bosch', unit: 'vnt', price: 12.90, quantityInStock: 2, minStockLevel: 4, active: true },
        { id: 4, sku: 'FLT-CAB-001', name: 'Salono filtras', manufacturer: 'Mahle', unit: 'vnt', price: 14.50, quantityInStock: 9, minStockLevel: 4, active: true },
        { id: 5, sku: 'BRK-PAD-F', name: 'Priekinės stabdžių kaladėlės', manufacturer: 'ATE', unit: 'kompl.', price: 54, quantityInStock: 7, minStockLevel: 3, active: true },
        { id: 6, sku: 'BRK-DISC-01', name: 'Stabdžių diskas', manufacturer: 'Brembo', unit: 'vnt', price: 98, quantityInStock: 2, minStockLevel: 4, active: true },
        { id: 7, sku: 'SPK-NGK-4', name: 'Uždegimo žvakė', manufacturer: 'NGK', unit: 'vnt', price: 7.20, quantityInStock: 16, minStockLevel: 8, active: true },
        { id: 8, sku: 'BAT-AGM-70', name: 'Akumuliatorius AGM 70 Ah', manufacturer: 'Varta', unit: 'vnt', price: 109, quantityInStock: 1, minStockLevel: 2, active: true },
        { id: 9, sku: 'WPR-BLD-001', name: 'Valytuvų šepetėliai (pora)', manufacturer: 'Bosch', unit: 'pora', price: 19.90, quantityInStock: 2, minStockLevel: 5, active: true },
        { id: 10, sku: 'CLN-FLD-5L', name: 'Aušinimo skystis (5 l)', manufacturer: 'Prestone', unit: 'vnt', price: 16.50, quantityInStock: 12, minStockLevel: 4, active: true },
        { id: 11, sku: 'BLT-TIM-KIT', name: 'Paskirstymo diržo komplektas', manufacturer: 'Gates', unit: 'kompl.', price: 139, quantityInStock: 0, minStockLevel: 2, active: true },
        { id: 12, sku: 'BLB-H7', name: 'Lemputė H7', manufacturer: 'Philips', unit: 'vnt', price: 6.80, quantityInStock: 50, minStockLevel: 15, active: true }
    ],
    serviceTypes: [
        { id: 1, name: 'Alyvos ir tepalo filtro keitimas', description: 'Variklio alyvos ir tepalo filtro pakeitimas', basePrice: 35, estimatedDurationMinutes: 45, active: true },
        { id: 2, name: 'Stabdžių kaladėlių keitimas', description: 'Vienos ašies stabdžių kaladėlių keitimas', basePrice: 60, estimatedDurationMinutes: 90, active: true },
        { id: 3, name: 'Stabdžių diskų keitimas', description: 'Vienos ašies stabdžių diskų keitimas', basePrice: 80, estimatedDurationMinutes: 120, active: true },
        { id: 4, name: 'Kompiuterinė diagnostika', description: 'Klaidų kodų nuskaitymas ir analizė', basePrice: 30, estimatedDurationMinutes: 40, active: true },
        { id: 5, name: 'Padangų montavimas ir balansavimas', description: 'Keturių ratų montavimas ir balansavimas', basePrice: 40, estimatedDurationMinutes: 60, active: true },
        { id: 6, name: 'Akumuliatoriaus keitimas', description: 'Akumuliatoriaus pakeitimas ir įkrovimo patikra', basePrice: 15, estimatedDurationMinutes: 20, active: true },
        { id: 7, name: 'Paskirstymo diržo keitimas', description: 'Paskirstymo diržo komplekto keitimas', basePrice: 220, estimatedDurationMinutes: 240, active: true },
        { id: 8, name: 'Pasiruošimas techninei apžiūrai', description: 'Visų sistemų patikra prieš techninę apžiūrą', basePrice: 45, estimatedDurationMinutes: 60, active: true },
        { id: 9, name: 'Oro kondicionieriaus pildymas', description: 'Kondicionieriaus sistemos patikra ir užpildymas', basePrice: 55, estimatedDurationMinutes: 60, active: true },
        { id: 10, name: 'Ratų geometrijos reguliavimas', description: 'Ratų suvedimo kampų patikra ir reguliavimas', basePrice: 50, estimatedDurationMinutes: 60, active: true }
    ],
    orders: [], appointments: [], invoices: []
});
