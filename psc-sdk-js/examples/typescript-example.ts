import {
    PscClient,
    SimpleDocumentSet,
    RecipientActionType,
    RecipientAuthenticationType,
    DocumentSetInfo,
    PscApiException,
    PscNetworkException
} from '../dist/index.js';

/**
 * Ejemplo completo de uso del SDK PSC desde TypeScript con ES Modules
 */
async function typescriptExample(): Promise<void> {
    console.log('🚀 PSC SDK TypeScript - Ejemplo Completo');
    console.log('========================================');

    try {
        // Crear cliente con tipado completo
        const client: PscClient = PscClient.production('[INSERTE-SU-API-KEY]');

        console.log('✅ Cliente creado correctamente');

        // Crear sobre con tipado completo
        const documentSet: SimpleDocumentSet = {
            documentSetName: `Mi Primer Sobre TypeScript - ${new Date().toISOString()}`,
            description: 'Ejemplo de sobre creado con el SDK TypeScript',
            senderName: 'Mi Empresa TS',
            senderMail: 'empresa@example.com',
            expirationDaysTimeout: 30,
            ltv: false,
            document: {
                name: 'contrato.pdf',
                b64PDFContent: 'JVBERi0xLjMNCiXi48/TDQoNCjEgMCBvYmoNCjw8DQovVHlwZSAvQ2F0YWxvZw0KL091dGxpbmVzIDIgMCBSDQovUGFnZXMgMyAwIFINCj4+DQplbmRvYmoNCg0KMiAwIG9iag0KPDwNCi9UeXBlIC9PdXRsaW5lcw0KL0NvdW50IDANCj4+DQplbmRvYmoNCg0KMyAwIG9iag0KPDwNCi9UeXBlIC9QYWdlcw0KL0NvdW50IDINCi9LaWRzIFsgNCAwIFIgNiAwIFIgXSANCj4+DQplbmRvYmoNCg0KNCAwIG9iag0KPDwNCi9UeXBlIC9QYWdlDQovUGFyZW50IDMgMCBSDQovUmVzb3VyY2VzIDw8DQovRm9udCA8PA0KL0YxIDkgMCBSIA0KPj4NCi9Qcm9jU2V0IDggMCBSDQo+Pg0KL01lZGlhQm94IFswIDAgNjEyLjAwMDAgNzkyLjAwMDBdDQovQ29udGVudHMgNSAwIFINCj4+DQplbmRvYmoNCg0KNSAwIG9iag0KPDwgL0xlbmd0aCAxMDc0ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBBIFNpbXBsZSBQREYgRmlsZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIFRoaXMgaXMgYSBzbWFsbCBkZW1vbnN0cmF0aW9uIC5wZGYgZmlsZSAtICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjY0LjcwNDAgVGQNCigganVzdCBmb3IgdXNlIGluIHRoZSBWaXJ0dWFsIE1lY2hhbmljcyB0dXRvcmlhbHMuIE1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NTIuNzUyMCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDYyOC44NDgwIFRkDQooIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjE2Ljg5NjAgVGQNCiggdGV4dC4gQW5kIG1vcmUgdGV4dC4gQm9yaW5nLCB6enp6ei4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjA0Ljk0NDAgVGQNCiggbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDU5Mi45OTIwIFRkDQooIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNTY5LjA4ODAgVGQNCiggQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA1NTcuMTM2MCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBFdmVuIG1vcmUuIENvbnRpbnVlZCBvbiBwYWdlIDIgLi4uKSBUag0KRVQNCmVuZHN0cmVhbQ0KZW5kb2JqDQoNCjYgMCBvYmoNCjw8DQovVHlwZSAvUGFnZQ0KL1BhcmVudCAzIDAgUg0KL1Jlc291cmNlcyA8PA0KL0ZvbnQgPDwNCi9GMSA5IDAgUiANCj4+DQovUHJvY1NldCA4IDAgUg0KPj4NCi9NZWRpYUJveCBbMCAwIDYxMi4wMDAwIDc5Mi4wMDAwXQ0KL0NvbnRlbnRzIDcgMCBSDQo+Pg0KZW5kb2JqDQoNCjcgMCBvYmoNCjw8IC9MZW5ndGggNjc2ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBTaW1wbGUgUERGIEZpbGUgMiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIC4uLmNvbnRpbnVlZCBmcm9tIHBhZ2UgMS4gWWV0IG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NzYuNjU2MCBUZA0KKCBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY2NC43MDQwIFRkDQooIHRleHQuIE9oLCBob3cgYm9yaW5nIHR5cGluZyB0aGlzIHN0dWZmLiBCdXQgbm90IGFzIGJvcmluZyBhcyB3YXRjaGluZyApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY1Mi43NTIwIFRkDQooIHBhaW50IGRyeS4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NDAuODAwMCBUZA0KKCBCb3JpbmcuICBNb3JlLCBhIGxpdHRsZSBtb3JlIHRleHQuIFRoZSBlbmQsIGFuZCBqdXN0IGFzIHdlbGwuICkgVGoNCkVUDQplbmRzdHJlYW0NCmVuZG9iag0KDQo4IDAgb2JqDQpbL1BERiAvVGV4dF0NCmVuZG9iag0KDQo5IDAgb2JqDQo8PA0KL1R5cGUgL0ZvbnQNCi9TdWJ0eXBlIC9UeXBlMQ0KL05hbWUgL0YxDQovQmFzZUZvbnQgL0hlbHZldGljYQ0KL0VuY29kaW5nIC9XaW5BbnNpRW5jb2RpbmcNCj4+DQplbmRvYmoNCg0KMTAgMCBvYmoNCjw8DQovQ3JlYXRvciAoUmF2ZSBcKGh0dHA6Ly93d3cubmV2cm9uYS5jb20vcmF2ZVwpKQ0KL1Byb2R1Y2VyIChOZXZyb25hIERlc2lnbnMpDQovQ3JlYXRpb25EYXRlIChEOjIwMDYwMzAxMDcyODI2KQ0KPj4NCmVuZG9iag0KDQp4cmVmDQowIDExDQowMDAwMDAwMDAwIDY1NTM1IGYNCjAwMDAwMDAwMTkgMDAwMDAgbg0KMDAwMDAwMDA5MyAwMDAwMCBuDQowMDAwMDAwMTQ3IDAwMDAwIG4NCjAwMDAwMDAyMjIgMDAwMDAgbg0KMDAwMDAwMDM5MCAwMDAwMCBuDQowMDAwMDAxNTIyIDAwMDAwIG4NCjAwMDAwMDE2OTAgMDAwMDAgbg0KMDAwMDAwMjQyMyAwMDAwMCBuDQowMDAwMDAyNDU2IDAwMDAwIG4NCjAwMDAwMDI1NzQgMDAwMDAgbg0KDQp0cmFpbGVyDQo8PA0KL1NpemUgMTENCi9Sb290IDEgMCBSDQovSW5mbyAxMCAwIFINCj4+DQoNCnN0YXJ0eHJlZg0KMjcxNA0KJSVFT0YNCg=='
            },
            recipient: {
                name: 'Recipiente Empresa',
                email: 'recipiente@example.com',
                authType: RecipientAuthenticationType.BASIC,
                actionType: RecipientActionType.BIO_SIGNATURE,
                widget: {
                    page: 1,
                    x: 100,
                    y: 200,
                    width: 200,
                    height: 50,
                    customText: [
                        {
                            fontSize: 10,
                            text: 'Firmado digitalmente'
                        },
                        {
                            fontSize: 8,
                            text: 'SDK TypeScript'
                        }
                    ]
                }
            }
        };

        // Ejemplo de operaciones con manejo de errores tipado
        await performDocumentSetOperations(client, documentSet);

        // Ejemplo de operaciones avanzadas
        await performAdvancedOperations(client);

    } catch (error) {
        handleError(error);
    }
}

/**
 * Realiza operaciones básicas con el sobre de documentos
 */
async function performDocumentSetOperations(
    client: PscClient,
    documentSet: SimpleDocumentSet
): Promise<void> {
    console.log('📄 Creando sobre...');

    // Crear sobre con tipado de retorno
    const documentSetId: string = await client.documentSets.createSimpleDocumentSet(documentSet);
    console.log('✅ Sobre creado con ID:', documentSetId);

    // Obtener información del sobre con tipado completo
    console.log('📋 Obteniendo información del sobre...');
    const info: DocumentSetInfo = await client.documentSets.getDocumentSet(documentSetId);

    displayDocumentSetInfo(info);

    // Obtener estado del sobre
    const status: number = await client.documentSets.getDocumentSetStatus(documentSetId);
    console.log('📊 Estado numérico del sobre:', status);

    // Obtener URL del sobre
    const url: string = await client.documentSets.getDocumentSetUrl(documentSetId);
    console.log('🔗 URL del sobre:', url);
}

/**
 * Muestra la información del sobre de forma estructurada
 */
function displayDocumentSetInfo(info: DocumentSetInfo): void {
    console.log('✅ Información del sobre:');
    console.log('  - ID:', info.documentSetId);
    console.log('  - Nombre:', info.documentSetName);
    console.log('  - Estado:', info.statusCode);
    console.log('  - Fecha creación:', info.creationDate);
    console.log('  - Remitente:', info.senderName, '(' + info.senderMail + ')');

    if (info.recipients && info.recipients.length > 0) {
        console.log('👥 Destinatarios:');
        info.recipients.forEach(recipient => {
            console.log('  -', recipient.name, '(' + recipient.email + ')');
            if (recipient.recipientActions) {
                recipient.recipientActions.forEach(action => {
                    console.log('    └─ Acción:', RecipientActionType[action.actionType],
                        '- Estado:', action.actionStatus);
                });
            }
        });
    }

    if (info.documents && info.documents.length > 0) {
        console.log('📄 Documentos:');
        info.documents.forEach(document => {
            console.log('  -', document.name, '(' + (document.pages || 'N/A') + ' páginas)');
        });
    }
}

/**
 * Realiza operaciones avanzadas con el cliente
 */
async function performAdvancedOperations(client: PscClient): Promise<void> {
    console.log('\n🚀 Operaciones avanzadas...');

    try {
        // Listar todos los sobres con tipado
        const documentSets: DocumentSetInfo[] = await client.documentSets.listDocumentSets();
        console.log('📋 Total de sobres:', documentSets.length);

        // Mostrar los 3 más recientes
        const recentSets = documentSets.slice(0, 3);
        console.log('📋 Sobres más recientes:');
        recentSets.forEach((set, index) => {
            console.log(`  ${index + 1}. ${set.documentSetName} (${set.statusCode})`);
        });

        // Listar dispositivos con tipado
        const devices = await client.devices.listUserDevices();
        console.log('🔐 Dispositivos disponibles:', devices.length);

        devices.forEach(device => {
            console.log(`  - ${device.alias} (${device.isActive ? 'Activo' : 'Inactivo'})`);
        });

    } catch (error) {
        console.log('⚠️ Algunas operaciones avanzadas fallaron:', (error as Error).message);
    }
}

/**
 * Maneja errores con tipado específico
 */
function handleError(error: unknown): void {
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
    } else {
        console.error('❌ Error desconocido:', error);
    }
}

// Prueba de consola inicial
console.log('Iniciando ejemplo TypeScript...');

// Ejecutar el ejemplo directamente
console.log('Antes de llamar a typescriptExample');
typescriptExample()
    .then(() => console.log('Ejemplo TypeScript completado'))
    .catch(error => console.error('Error en el ejemplo TypeScript:', error));
console.log('Después de llamar a typescriptExample');

export { typescriptExample };