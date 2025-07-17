package com.firmar.online.psc.example;

import com.firmar.online.psc.java.PscClientJava;
import com.firmar.online.psc.model.*;
import com.firmar.online.psc.util.FileUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * Ejemplo de uso del SDK PSC desde Java
 */
public class PscSdkJavaExample {

    public static void main(String[] args) {
        try {
            // Crear cliente usando el adaptador Java
            PscClientJava client = PscClientJava.production("7715b86c-14ac-4118-a91a-58b13f422e39");
            
            System.out.println("🚀 Iniciando ejemplo de SDK PSC desde Java");
            
            // Crear un sobre simple
            String documentSetId = createSimpleDocumentSet(client);
            
            if (documentSetId != null) {
                // Obtener información del sobre
                getDocumentSetInfo(client, documentSetId);
            }
            
            // Cerrar cliente
            client.close();
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Crear un sobre simple
     */
    private static String createSimpleDocumentSet(PscClientJava client) throws ExecutionException, InterruptedException {
        try {
            // Generar nombre con timestamp
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String documentSetName = "Mi Primer Sobre Java - " + timestamp;
            
            System.out.println("📄 Creando sobre: " + documentSetName);
            
            // Crear documento
            DocumentContent document = new DocumentContent(
                "Contrato.pdf",
                createSamplePdfBase64()
            );
            
            // Crear widget de firma
            Widget widget = new Widget(
                null,                      // b64Image
                null,                      // customText
                null,                      // rotation
                200,                       // width
                50,                        // height
                1,                         // page
                100,                       // x
                200                        // y
            );
            
            // Crear destinatario
            SingleDocumentRecipient recipient = new SingleDocumentRecipient(
                "Santiago Castaño",        // name
                "santiago.castano@edatalia.com", // email
                null,                      // cardId
                null,                      // phoneNumber
                null,                      // deviceId
                null,                      // accessCode
                null,                      // attachments
                RecipientAuthenticationType.BASIC, // authType
                RecipientActionType.BIO_SIGNATURE, // actionType
                widget                     // widget
            );
            
            // Crear sobre
            SimpleDocumentSet documentSet = new SimpleDocumentSet(
                documentSetName,           // documentSetName
                "Ejemplo de sobre creado desde Java el " + timestamp, // description
                null,                      // reference
                null,                      // teamId
                "Mi Empresa Java",         // senderName
                "empresa@example.com",     // senderMail
                30,                        // expirationDaysTimeout
                false,                     // ltv
                null,                      // corporateSignature
                document,                  // document
                recipient                  // recipient
            );
            
            // Enviar a la API y esperar resultado
            CompletableFuture<String> future = client.getDocumentSets().createSimpleDocumentSet(documentSet);
            String documentSetId = future.get(); // Esperar resultado
            
            System.out.println("✅ Sobre creado con ID: " + documentSetId);
            return documentSetId;
            
        } catch (Exception e) {
            System.err.println("Error al crear sobre: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Obtener información de un sobre
     */
    private static void getDocumentSetInfo(PscClientJava client, String documentSetId) throws ExecutionException, InterruptedException {
        try {
            // Obtener información del sobre
            DocumentSetInfo info = client.getDocumentSets().getDocumentSet(documentSetId).get();
            
            System.out.println("📋 Información del sobre:");
            System.out.println("  - ID: " + info.getDocumentSetId());
            System.out.println("  - Nombre: " + info.getDocumentSetName());
            System.out.println("  - Estado: " + info.getStatus() + " (" + info.getStatusCode() + ")");
            System.out.println("  - Fecha creación: " + info.getCreationDate());
            System.out.println("  - Fecha expiración: " + info.getExpirationDate());
            System.out.println("  - Remitente: " + info.getSenderName() + " (" + info.getSenderMail() + ")");
            
            if (info.getRecipients() != null) {
                System.out.println("👥 Destinatarios:");
                for (RecipientInfo recipient : info.getRecipients()) {
                    System.out.println("    - " + recipient.getName() + " (" + recipient.getEmail() + ")");
                    
                    if (recipient.getRecipientActions() != null) {
                        for (RecipientActionInfo action : recipient.getRecipientActions()) {
                            System.out.println("      └─ Acción: " + action.getActionType() + " - Estado: " + action.getActionStatus());
                        }
                    }
                }
            }
            
            if (info.getDocuments() != null) {
                System.out.println("📄 Documentos:");
                for (DocumentInfo document : info.getDocuments()) {
                    System.out.println("    - " + document.getName() + " (" + document.getPages() + " páginas)");
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error al obtener información del sobre: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Crear un PDF de ejemplo en base64
     */
    private static String createSamplePdfBase64() {
        // PDF válido proporcionado
        return "JVBERi0xLjMNCiXi48/TDQoNCjEgMCBvYmoNCjw8DQovVHlwZSAvQ2F0YWxvZw0KL091dGxpbmVzIDIgMCBSDQovUGFnZXMgMyAwIFINCj4+DQplbmRvYmoNCg0KMiAwIG9iag0KPDwNCi9UeXBlIC9PdXRsaW5lcw0KL0NvdW50IDANCj4+DQplbmRvYmoNCg0KMyAwIG9iag0KPDwNCi9UeXBlIC9QYWdlcw0KL0NvdW50IDINCi9LaWRzIFsgNCAwIFIgNiAwIFIgXSANCj4+DQplbmRvYmoNCg0KNCAwIG9iag0KPDwNCi9UeXBlIC9QYWdlDQovUGFyZW50IDMgMCBSDQovUmVzb3VyY2VzIDw8DQovRm9udCA8PA0KL0YxIDkgMCBSIA0KPj4NCi9Qcm9jU2V0IDggMCBSDQo+Pg0KL01lZGlhQm94IFswIDAgNjEyLjAwMDAgNzkyLjAwMDBdDQovQ29udGVudHMgNSAwIFINCj4+DQplbmRvYmoNCg0KNSAwIG9iag0KPDwgL0xlbmd0aCAxMDc0ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBBIFNpbXBsZSBQREYgRmlsZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIFRoaXMgaXMgYSBzbWFsbCBkZW1vbnN0cmF0aW9uIC5wZGYgZmlsZSAtICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjY0LjcwNDAgVGQNCigganVzdCBmb3IgdXNlIGluIHRoZSBWaXJ0dWFsIE1lY2hhbmljcyB0dXRvcmlhbHMuIE1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NTIuNzUyMCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDYyOC44NDgwIFRkDQooIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjE2Ljg5NjAgVGQNCiggdGV4dC4gQW5kIG1vcmUgdGV4dC4gQm9yaW5nLCB6enp6ei4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjA0Ljk0NDAgVGQNCiggbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDU5Mi45OTIwIFRkDQooIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNTY5LjA4ODAgVGQNCiggQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA1NTcuMTM2MCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBFdmVuIG1vcmUuIENvbnRpbnVlZCBvbiBwYWdlIDIgLi4uKSBUag0KRVQNCmVuZHN0cmVhbQ0KZW5kb2JqDQoNCjYgMCBvYmoNCjw8DQovVHlwZSAvUGFnZQ0KL1BhcmVudCAzIDAgUg0KL1Jlc291cmNlcyA8PA0KL0ZvbnQgPDwNCi9GMSA5IDAgUiANCj4+DQovUHJvY1NldCA4IDAgUg0KPj4NCi9NZWRpYUJveCBbMCAwIDYxMi4wMDAwIDc5Mi4wMDAwXQ0KL0NvbnRlbnRzIDcgMCBSDQo+Pg0KZW5kb2JqDQoNCjcgMCBvYmoNCjw8IC9MZW5ndGggNjc2ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBTaW1wbGUgUERGIEZpbGUgMiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIC4uLmNvbnRpbnVlZCBmcm9tIHBhZ2UgMS4gWWV0IG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NzYuNjU2MCBUZA0KKCBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY2NC43MDQwIFRkDQooIHRleHQuIE9oLCBob3cgYm9yaW5nIHR5cGluZyB0aGlzIHN0dWZmLiBCdXQgbm90IGFzIGJvcmluZyBhcyB3YXRjaGluZyApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY1Mi43NTIwIFRkDQooIHBhaW50IGRyeS4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NDAuODAwMCBUZA0KKCBCb3JpbmcuICBNb3JlLCBhIGxpdHRsZSBtb3JlIHRleHQuIFRoZSBlbmQsIGFuZCBqdXN0IGFzIHdlbGwuICkgVGoNCkVUDQplbmRzdHJlYW0NCmVuZG9iag0KDQo4IDAgb2JqDQpbL1BERiAvVGV4dF0NCmVuZG9iag0KDQo5IDAgb2JqDQo8PA0KL1R5cGUgL0ZvbnQNCi9TdWJ0eXBlIC9UeXBlMQ0KL05hbWUgL0YxDQovQmFzZUZvbnQgL0hlbHZldGljYQ0KL0VuY29kaW5nIC9XaW5BbnNpRW5jb2RpbmcNCj4+DQplbmRvYmoNCg0KMTAgMCBvYmoNCjw8DQovQ3JlYXRvciAoUmF2ZSBcKGh0dHA6Ly93d3cubmV2cm9uYS5jb20vcmF2ZVwpKQ0KL1Byb2R1Y2VyIChOZXZyb25hIERlc2lnbnMpDQovQ3JlYXRpb25EYXRlIChEOjIwMDYwMzAxMDcyODI2KQ0KPj4NCmVuZG9iag0KDQp4cmVmDQowIDExDQowMDAwMDAwMDAwIDY1NTM1IGYNCjAwMDAwMDAwMTkgMDAwMDAgbg0KMDAwMDAwMDA5MyAwMDAwMCBuDQowMDAwMDAwMTQ3IDAwMDAwIG4NCjAwMDAwMDAyMjIgMDAwMDAgbg0KMDAwMDAwMDM5MCAwMDAwMCBuDQowMDAwMDAxNTIyIDAwMDAwIG4NCjAwMDAwMDE2OTAgMDAwMDAgbg0KMDAwMDAwMjQyMyAwMDAwMCBuDQowMDAwMDAyNDU2IDAwMDAwIG4NCjAwMDAwMDI1NzQgMDAwMDAgbg0KDQp0cmFpbGVyDQo8PA0KL1NpemUgMTENCi9Sb290IDEgMCBSDQovSW5mbyAxMCAwIFINCj4+DQoNCnN0YXJ0eHJlZg0KMjcxNA0KJSVFT0YNCg==";
    }
}