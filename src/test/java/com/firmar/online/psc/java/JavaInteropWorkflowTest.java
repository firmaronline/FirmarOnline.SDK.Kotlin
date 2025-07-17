package com.firmar.online.psc.java;

import com.firmar.online.psc.model.*;
import org.junit.Test;
import org.junit.Ignore;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * Prueba de integración que simula un flujo de trabajo completo desde Java.
 * 
 * Esta prueba verifica que se puede realizar un flujo de trabajo completo
 * utilizando el SDK desde Java.
 * 
 * Nota: Esta prueba está marcada como @Ignore porque requiere credenciales
 * válidas y conexión a la API real. Para ejecutarla, elimina la anotación
 * @Ignore y proporciona una API key válida.
 */
@Ignore("Requiere credenciales válidas y conexión a la API real")
public class JavaInteropWorkflowTest {

    private static final String API_KEY = "your-api-key-here";
    
    @Test
    public void shouldCompleteFullWorkflow() throws Exception {
        // Crear cliente
        PscClientJava client = PscClientJava.sandbox(API_KEY);
        
        try {
            // 1. Crear sobre
            String documentSetId = createDocumentSet(client);
            assertNotNull("El ID del sobre no debe ser nulo", documentSetId);
            System.out.println("Sobre creado con ID: " + documentSetId);
            
            // 2. Obtener información del sobre
            DocumentSetInfo info = getDocumentSetInfo(client, documentSetId);
            assertEquals("El ID del sobre debe coincidir", documentSetId, info.getDocumentSetId());
            System.out.println("Información del sobre obtenida: " + info.getDocumentSetName());
            
            // 3. Verificar estado del sobre
            int status = getDocumentSetStatus(client, documentSetId);
            assertTrue("El estado debe ser válido", status >= 0);
            System.out.println("Estado del sobre: " + status);
            
            // 4. Obtener URL del sobre
            String url = getDocumentSetUrl(client, documentSetId);
            assertNotNull("La URL del sobre no debe ser nula", url);
            assertTrue("La URL debe contener el ID del sobre", url.contains(documentSetId));
            System.out.println("URL del sobre: " + url);
            
            // 5. Listar sobres
            List<DocumentSetInfo> documentSets = listDocumentSets(client);
            assertNotNull("La lista de sobres no debe ser nula", documentSets);
            assertFalse("La lista de sobres no debe estar vacía", documentSets.isEmpty());
            System.out.println("Número de sobres: " + documentSets.size());
            
            // 6. Enviar recordatorio (si el sobre está pendiente)
            if (status == DocumentSetStatusCode.PENDING.getValue()) {
                sendReminder(client, documentSetId);
                System.out.println("Recordatorio enviado");
            }
            
            // 7. Cancelar sobre (opcional, comentado para no afectar sobres reales)
            // cancelDocumentSet(client, documentSetId);
            // System.out.println("Sobre cancelado");
            
        } finally {
            // Cerrar cliente
            client.close();
        }
    }
    
    private String createDocumentSet(PscClientJava client) throws Exception {
        // Crear documento
        DocumentContent document = new DocumentContent(
            "test-document.pdf",
            "JVBERi0xLjMNCiXi48/TDQoNCjEgMCBvYmoNCjw8DQovVHlwZSAvQ2F0YWxvZw0KL091dGxpbmVzIDIgMCBSDQovUGFnZXMgMyAwIFINCj4+DQplbmRvYmoNCg0KMiAwIG9iag0KPDwNCi9UeXBlIC9PdXRsaW5lcw0KL0NvdW50IDANCj4+DQplbmRvYmoNCg0KMyAwIG9iag0KPDwNCi9UeXBlIC9QYWdlcw0KL0NvdW50IDINCi9LaWRzIFsgNCAwIFIgNiAwIFIgXSANCj4+DQplbmRvYmoNCg0KNCAwIG9iag0KPDwNCi9UeXBlIC9QYWdlDQovUGFyZW50IDMgMCBSDQovUmVzb3VyY2VzIDw8DQovRm9udCA8PA0KL0YxIDkgMCBSIA0KPj4NCi9Qcm9jU2V0IDggMCBSDQo+Pg0KL01lZGlhQm94IFswIDAgNjEyLjAwMDAgNzkyLjAwMDBdDQovQ29udGVudHMgNSAwIFINCj4+DQplbmRvYmoNCg0KNSAwIG9iag0KPDwgL0xlbmd0aCAxMDc0ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBBIFNpbXBsZSBQREYgRmlsZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIFRoaXMgaXMgYSBzbWFsbCBkZW1vbnN0cmF0aW9uIC5wZGYgZmlsZSAtICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjY0LjcwNDAgVGQNCigganVzdCBmb3IgdXNlIGluIHRoZSBWaXJ0dWFsIE1lY2hhbmljcyB0dXRvcmlhbHMuIE1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NTIuNzUyMCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0K"
        );
        
        // Crear widget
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
            "Java Test User",          // name
            "java-test@example.com",   // email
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
            "Java Integration Test",   // documentSetName
            "Created from Java integration test", // description
            "JAVA-TEST-REF",           // reference
            null,                      // teamId
            "Java Test Sender",        // senderName
            "java-sender@example.com", // senderMail
            30,                        // expirationDaysTimeout
            false,                     // ltv
            null,                      // corporateSignature
            document,                  // document
            recipient                  // recipient
        );
        
        // Enviar a la API y esperar resultado
        CompletableFuture<String> future = client.getDocumentSets().createSimpleDocumentSet(documentSet);
        return future.get(30, TimeUnit.SECONDS); // Esperar máximo 30 segundos
    }
    
    private DocumentSetInfo getDocumentSetInfo(PscClientJava client, String documentSetId) throws Exception {
        CompletableFuture<DocumentSetInfo> future = client.getDocumentSets().getDocumentSet(documentSetId);
        return future.get(30, TimeUnit.SECONDS);
    }
    
    private int getDocumentSetStatus(PscClientJava client, String documentSetId) throws Exception {
        CompletableFuture<Integer> future = client.getDocumentSets().getDocumentSetStatus(documentSetId);
        return future.get(30, TimeUnit.SECONDS);
    }
    
    private String getDocumentSetUrl(PscClientJava client, String documentSetId) throws Exception {
        CompletableFuture<String> future = client.getDocumentSets().getDocumentSetUrl(documentSetId);
        return future.get(30, TimeUnit.SECONDS);
    }
    
    private List<DocumentSetInfo> listDocumentSets(PscClientJava client) throws Exception {
        CompletableFuture<List<DocumentSetInfo>> future = client.getDocumentSets().listDocumentSets();
        return future.get(30, TimeUnit.SECONDS);
    }
    
    private void sendReminder(PscClientJava client, String documentSetId) throws Exception {
        CompletableFuture<Unit> future = client.getDocumentSets().sendReminder(documentSetId);
        future.get(30, TimeUnit.SECONDS);
    }
    
    private void cancelDocumentSet(PscClientJava client, String documentSetId) throws Exception {
        CompletableFuture<Unit> future = client.getDocumentSets().cancelDocumentSet(documentSetId);
        future.get(30, TimeUnit.SECONDS);
    }
}