import { 
    PscClient, 
    RecipientActionType, 
    RecipientAuthenticationType,
    PscApiException,
    PscNetworkException
} from '../dist/index.js';

/**
 * Ejemplo avanzado de uso del SDK PSC desde JavaScript con ES Modules
 * 
 * Este ejemplo muestra características avanzadas:
 * 1. Procesamiento por lotes de documentos
 * 2. Manejo avanzado de errores
 * 3. Configuración personalizada del cliente
 * 4. Consulta de dispositivos de firma
 */
async function advancedExample() {
    console.log('🚀 PSC SDK JavaScript - Ejemplo Avanzado (ES Modules)');
    console.log('===================================================');

    // Crear cliente con configuración personalizada
    const client = createCustomClient();
    
    try {
        // Ejemplo 1: Crear múltiples sobres en lote
        await batchDocumentCreation(client);
        
        // Ejemplo 2: Listar y gestionar sobres existentes
        await manageExistingDocumentSets(client);
        
        // Ejemplo 3: Consultar dispositivos de firma
        await listSigningDevices(client);
        
    } catch (error) {
        handleError(error);
    }
}

/**
 * Crea un cliente PSC con configuración personalizada
 * @returns {PscClient} Cliente PSC configurado
 */
function createCustomClient() {
    console.log('🔧 Creando cliente con configuración personalizada...');
    
    // Usar sandbox para pruebas (reemplazar con tu API key real)
    const client = PscClient.production('[INSERTE-SU-API-KEY]');
    
    // Obtener y mostrar la configuración actual
    const config = client.getConfig();
    console.log('✅ Cliente creado con la siguiente configuración:');
    console.log('  - URL Base:', config.baseUrl);
    console.log('  - Timeout de conexión:', config.connectTimeoutMs, 'ms');
    console.log('  - Timeout de solicitud:', config.requestTimeoutMs, 'ms');
    console.log('  - Logging habilitado:', config.enableLogging ? 'Sí' : 'No');
    
    return client;
}

/**
 * Crea múltiples sobres en lote
 * @param {PscClient} client - Cliente PSC
 */
async function batchDocumentCreation(client) {
    console.log('\n📦 Procesamiento por lotes de documentos');
    console.log('-----------------------------------');
    
    // Crear varios sobres con diferentes configuraciones
    const documentSets = [
        createSampleDocumentSet('Contrato de Servicios', 'contrato.pdf', {
            name: 'Cliente 1',
            email: 'cliente1@example.com',
            authType: RecipientAuthenticationType.BASIC,
            actionType: RecipientActionType.BIO_SIGNATURE
        }),
        createSampleDocumentSet('Acuerdo de Confidencialidad', 'nda.pdf', {
            name: 'Cliente 2',
            email: 'cliente2@example.com',
            authType: RecipientAuthenticationType.OTP_SMS,
            actionType: RecipientActionType.BIO_OTP_SIGNATURE,
            phoneNumber: '+34600000000'
        }),
        createSampleDocumentSet('Formulario de Consentimiento', 'consentimiento.pdf', {
            name: 'Cliente 3',
            email: 'cliente3@example.com',
            authType: RecipientAuthenticationType.BASIC,
            actionType: RecipientActionType.NOTIFICATION
        })
    ];
    
    // Procesar cada sobre y capturar resultados
    const results = [];
    
    for (let i = 0; i < documentSets.length; i++) {
        const documentSet = documentSets[i];
        console.log(`\n📄 Creando sobre ${i+1}/${documentSets.length}: ${documentSet.documentSetName}`);
        
        try {
            const documentSetId = await client.documentSets.createSimpleDocumentSet(documentSet);
            console.log('✅ Sobre creado con ID:', documentSetId);
            results.push({ success: true, id: documentSetId, name: documentSet.documentSetName });
        } catch (error) {
            console.error('❌ Error al crear sobre:', error.message);
            results.push({ success: false, name: documentSet.documentSetName, error: error.message });
        }
    }
    
    // Mostrar resumen de resultados
    console.log('\n📊 Resumen de creación de sobres:');
    results.forEach((result, index) => {
        if (result.success) {
            console.log(`  ✅ ${index+1}. ${result.name} - ID: ${result.id}`);
        } else {
            console.log(`  ❌ ${index+1}. ${result.name} - Error: ${result.error}`);
        }
    });
    
    // Devolver los IDs de los sobres creados correctamente
    return results.filter(r => r.success).map(r => r.id);
}

/**
 * Gestiona sobres existentes (listar, filtrar, etc.)
 * @param {PscClient} client - Cliente PSC
 */
async function manageExistingDocumentSets(client) {
    console.log('\n📋 Gestión de sobres existentes');
    console.log('----------------------------');
    
    try {
        // Listar todos los sobres
        console.log('📋 Obteniendo lista de sobres...');
        const documentSets = await client.documentSets.listDocumentSets();
        console.log(`✅ Se encontraron ${documentSets.length} sobres`);
        
        if (documentSets.length === 0) {
            console.log('ℹ️ No hay sobres disponibles para mostrar');
            return;
        }
        
        // Mostrar los 5 sobres más recientes
        const recentSets = documentSets.slice(0, 5);
        console.log('\n📋 Sobres más recientes:');
        recentSets.forEach((set, index) => {
            console.log(`  ${index + 1}. ${set.documentSetName} (${set.statusCode}) - Creado: ${set.creationDate}`);
        });
        
        // Filtrar sobres por estado (ejemplo: completados)
        const completedSets = documentSets.filter(set => set.statusCode === '3');
        console.log(`\n✅ Sobres completados: ${completedSets.length}`);
        
        // Filtrar sobres pendientes
        const pendingSets = documentSets.filter(set => set.statusCode === '1');
        console.log(`\n⏳ Sobres pendientes: ${pendingSets.length}`);
        
        // Si hay sobres pendientes, mostrar detalles del primero
        if (pendingSets.length > 0) {
            const pendingSetId = pendingSets[0].documentSetId;
            console.log(`\n📋 Obteniendo detalles del sobre pendiente: ${pendingSetId}`);
            
            const details = await client.documentSets.getDocumentSet(pendingSetId);
            console.log('✅ Detalles del sobre:');
            console.log('  - Nombre:', details.documentSetName);
            console.log('  - Estado:', details.statusCode);
            console.log('  - URL:', await client.documentSets.getDocumentSetUrl(pendingSetId));
        }
        
    } catch (error) {
        console.error('❌ Error al gestionar sobres:', error.message);
        throw error; // Propagar el error para manejo centralizado
    }
}

/**
 * Lista los dispositivos de firma disponibles
 * @param {PscClient} client - Cliente PSC
 */
async function listSigningDevices(client) {
    console.log('\n🔐 Dispositivos de firma');
    console.log('---------------------');
    
    try {
        console.log('🔍 Consultando dispositivos de firma disponibles...');
        const devices = await client.devices.listUserDevices();
        
        console.log(`✅ Se encontraron ${devices.length} dispositivos`);
        
        if (devices.length > 0) {
            console.log('\n📱 Lista de dispositivos:');
            devices.forEach((device, index) => {
                console.log(`  ${index + 1}. ${device.alias} - ${device.isActive ? '✅ Activo' : '❌ Inactivo'}`);
                if (device.lastUsed) {
                    console.log(`     Último uso: ${device.lastUsed}`);
                }
            });
        } else {
            console.log('ℹ️ No hay dispositivos registrados');
        }
        
    } catch (error) {
        console.error('❌ Error al listar dispositivos:', error.message);
        // No propagamos este error para que el ejemplo pueda continuar
        console.log('ℹ️ Esta funcionalidad puede requerir permisos adicionales');
    }
}

/**
 * Crea un sobre de ejemplo con los datos proporcionados
 * @param {string} name - Nombre del sobre
 * @param {string} documentName - Nombre del documento
 * @param {Object} recipient - Datos del destinatario
 * @returns {Object} Sobre configurado
 */
function createSampleDocumentSet(name, documentName, recipient) {
    return {
        documentSetName: `${name} - ${new Date().toISOString()}`,
        description: `Ejemplo de ${name} creado con el SDK JavaScript`,
        senderName: 'Mi Empresa JS',
        senderMail: 'empresa@example.com',
        expirationDaysTimeout: 30,
        ltv: false,
        document: {
            name: documentName,
            // PDF de ejemplo en Base64 (documento simple)
            b64PDFContent: 'JVBERi0xLjMNCiXi48/TDQoNCjEgMCBvYmoNCjw8DQovVHlwZSAvQ2F0YWxvZw0KL091dGxpbmVzIDIgMCBSDQovUGFnZXMgMyAwIFINCj4+DQplbmRvYmoNCg0KMiAwIG9iag0KPDwNCi9UeXBlIC9PdXRsaW5lcw0KL0NvdW50IDANCj4+DQplbmRvYmoNCg0KMyAwIG9iag0KPDwNCi9UeXBlIC9QYWdlcw0KL0NvdW50IDINCi9LaWRzIFsgNCAwIFIgNiAwIFIgXSANCj4+DQplbmRvYmoNCg0KNCAwIG9iag0KPDwNCi9UeXBlIC9QYWdlDQovUGFyZW50IDMgMCBSDQovUmVzb3VyY2VzIDw8DQovRm9udCA8PA0KL0YxIDkgMCBSIA0KPj4NCi9Qcm9jU2V0IDggMCBSDQo+Pg0KL01lZGlhQm94IFswIDAgNjEyLjAwMDAgNzkyLjAwMDBdDQovQ29udGVudHMgNSAwIFINCj4+DQplbmRvYmoNCg0KNSAwIG9iag0KPDwgL0xlbmd0aCAxMDc0ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBBIFNpbXBsZSBQREYgRmlsZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIFRoaXMgaXMgYSBzbWFsbCBkZW1vbnN0cmF0aW9uIC5wZGYgZmlsZSAtICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjY0LjcwNDAgVGQNCigganVzdCBmb3IgdXNlIGluIHRoZSBWaXJ0dWFsIE1lY2hhbmljcyB0dXRvcmlhbHMuIE1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NTIuNzUyMCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDYyOC44NDgwIFRkDQooIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlICkgVGoNCkVUDQplbmRzdHJlYW0NCmVuZG9iag0KDQo4IDAgb2JqDQpbL1BERiAvVGV4dF0NCmVuZG9iag0KDQo5IDAgb2JqDQo8PA0KL1R5cGUgL0ZvbnQNCi9TdWJ0eXBlIC9UeXBlMQ0KL05hbWUgL0YxDQovQmFzZUZvbnQgL0hlbHZldGljYQ0KL0VuY29kaW5nIC9XaW5BbnNpRW5jb2RpbmcNCj4+DQplbmRvYmoNCg0KeHJlZg0KMCAxMA0KMDAwMDAwMDAwMCA2NTUzNSBmDQowMDAwMDAwMDE5IDAwMDAwIG4NCjAwMDAwMDAwOTMgMDAwMDAgbg0KMDAwMDAwMDE0NyAwMDAwMCBuDQowMDAwMDAwMjIyIDAwMDAwIG4NCjAwMDAwMDAzOTAgMDAwMDAgbg0KMDAwMDAwMTUyMiAwMDAwMCBuDQowMDAwMDAxNjkwIDAwMDAwIG4NCjAwMDAwMDI0MjMgMDAwMDAgbg0KMDAwMDAwMjQ1NiAwMDAwMCBuDQoNCnRyYWlsZXINCjw8DQovU2l6ZSAxMA0KL1Jvb3QgMSAwIFINCj4+DQoNCnN0YXJ0eHJlZg0KMjU3NA0KJSVFT0YNCg=='
        },
        recipient: {
            ...recipient,
            widget: {
                page: 1,
                x: 100,
                y: 200,
                width: 200,
                height: 50,
                customText: `Firmado: ${recipient.name}`
            }
        }
    };
}

/**
 * Maneja errores de forma estructurada con tipado específico
 * @param {Error} error - Error capturado
 */
function handleError(error) {
    if (error instanceof PscApiException) {
        console.error('❌ Error de API:', error.message);
        console.error('   Código HTTP:', error.statusCode);
        if (error.errorBody) {
            console.error('   Detalles:', error.errorBody);
        }
    } else if (error instanceof PscNetworkException) {
        console.error('❌ Error de red:', error.message);
        if (error.cause) {
            console.error('   Causa:', error.cause.message);
        }
    } else if (error instanceof Error) {
        console.error('❌ Error:', error.message);
        if (process.env.NODE_ENV === 'development') {
            console.error('   Stack:', error.stack);
        }
    } else {
        console.error('❌ Error desconocido:', error);
    }
}

// Prueba de consola inicial
console.log('Iniciando ejemplo avanzado...');

// Ejecutar el ejemplo directamente
console.log('Antes de llamar a advancedExample');
advancedExample()
    .then(() => console.log('Ejemplo avanzado completado'))
    .catch(error => console.error('Error en el ejemplo avanzado:', error));
console.log('Después de llamar a advancedExample');

// Exportar la función para uso en otros módulos
export { advancedExample };