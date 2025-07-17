package com.firmar.online.psc.example;

import com.firmar.online.psc.java.PscClientJava;
import com.firmar.online.psc.model.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Ejemplo de firma en lote desde Java.
 * 
 * Este ejemplo muestra cómo implementar un proceso de firma en lote
 * para múltiples documentos y destinatarios.
 */
public class JavaBatchSigningExample {

    private static final String API_KEY = "7715b86c-14ac-4118-a91a-58b13f422e39";
    
    public static void main(String[] args) {
        System.out.println("🚀 PSC SDK Java - Ejemplo de Firma en Lote");
        System.out.println("=========================================");
        
        // Crear cliente usando try-with-resources para cierre automático
        try (PscClientJava client = PscClientJava.production(API_KEY)) {
            
            // Ejecutar ejemplo de firma en lote
            runBatchSigningExample(client);
            
        } catch (Exception e) {
            System.err.println("❌ Error general: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void runBatchSigningExample(PscClientJava client) {
        try {
            // 1. Preparar datos para el lote
            BatchSigningData batchData = prepareBatchData();
            
            // 2. Procesar el lote
            processBatch(client, batchData);
            
        } catch (Exception e) {
            System.err.println("❌ Error en el proceso de firma en lote: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Prepara los datos para el proceso de firma en lote.
     * En un caso real, estos datos podrían venir de una base de datos,
     * un archivo CSV, una API externa, etc.
     */
    private static BatchSigningData prepareBatchData() {
        System.out.println("\n📋 Preparando datos para firma en lote...");
        
        BatchSigningData data = new BatchSigningData();
        
        // Añadir documentos (en un caso real, estos serían archivos reales)
        data.addDocument("contrato.pdf", "JVBERi0xLjMNCiXi48/TDQoNCjEgMCBvYmoNCjw8DQovVHlwZSAvQ2F0YWxvZw0KL091dGxpbmVzIDIgMCBSDQovUGFnZXMgMyAwIFINCj4+DQplbmRvYmoNCg0KMiAwIG9iag0KPDwNCi9UeXBlIC9PdXRsaW5lcw0KL0NvdW50IDANCj4+DQplbmRvYmoNCg0KMyAwIG9iag0KPDwNCi9UeXBlIC9QYWdlcw0KL0NvdW50IDINCi9LaWRzIFsgNCAwIFIgNiAwIFIgXSANCj4+DQplbmRvYmoNCg0KNCAwIG9iag0KPDwNCi9UeXBlIC9QYWdlDQovUGFyZW50IDMgMCBSDQovUmVzb3VyY2VzIDw8DQovRm9udCA8PA0KL0YxIDkgMCBSIA0KPj4NCi9Qcm9jU2V0IDggMCBSDQo+Pg0KL01lZGlhQm94IFswIDAgNjEyLjAwMDAgNzkyLjAwMDBdDQovQ29udGVudHMgNSAwIFINCj4+DQplbmRvYmoNCg0KNSAwIG9iag0KPDwgL0xlbmd0aCAxMDc0ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBBIFNpbXBsZSBQREYgRmlsZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIFRoaXMgaXMgYSBzbWFsbCBkZW1vbnN0cmF0aW9uIC5wZGYgZmlsZSAtICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjY0LjcwNDAgVGQNCigganVzdCBmb3IgdXNlIGluIHRoZSBWaXJ0dWFsIE1lY2hhbmljcyB0dXRvcmlhbHMuIE1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NTIuNzUyMCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0K");
        data.addDocument("anexo.pdf", "JVBERi0xLjMNCiXi48/TDQoNCjEgMCBvYmoNCjw8DQovVHlwZSAvQ2F0YWxvZw0KL091dGxpbmVzIDIgMCBSDQovUGFnZXMgMyAwIFINCj4+DQplbmRvYmoNCg0KMiAwIG9iag0KPDwNCi9UeXBlIC9PdXRsaW5lcw0KL0NvdW50IDANCj4+DQplbmRvYmoNCg0KMyAwIG9iag0KPDwNCi9UeXBlIC9QYWdlcw0KL0NvdW50IDINCi9LaWRzIFsgNCAwIFIgNiAwIFIgXSANCj4+DQplbmRvYmoNCg0KNCAwIG9iag0KPDwNCi9UeXBlIC9QYWdlDQovUGFyZW50IDMgMCBSDQovUmVzb3VyY2VzIDw8DQovRm9udCA8PA0KL0YxIDkgMCBSIA0KPj4NCi9Qcm9jU2V0IDggMCBSDQo+Pg0KL01lZGlhQm94IFswIDAgNjEyLjAwMDAgNzkyLjAwMDBdDQovQ29udGVudHMgNSAwIFINCj4+DQplbmRvYmoNCg0KNSAwIG9iag0KPDwgL0xlbmd0aCAxMDc0ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBBIFNpbXBsZSBQREYgRmlsZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIFRoaXMgaXMgYSBzbWFsbCBkZW1vbnN0cmF0aW9uIC5wZGYgZmlsZSAtICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjY0LjcwNDAgVGQNCigganVzdCBmb3IgdXNlIGluIHRoZSBWaXJ0dWFsIE1lY2hhbmljcyB0dXRvcmlhbHMuIE1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NTIuNzUyMCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0K");
        data.addDocument("terminos.pdf", "JVBERi0xLjMNCiXi48/TDQoNCjEgMCBvYmoNCjw8DQovVHlwZSAvQ2F0YWxvZw0KL091dGxpbmVzIDIgMCBSDQovUGFnZXMgMyAwIFINCj4+DQplbmRvYmoNCg0KMiAwIG9iag0KPDwNCi9UeXBlIC9PdXRsaW5lcw0KL0NvdW50IDANCj4+DQplbmRvYmoNCg0KMyAwIG9iag0KPDwNCi9UeXBlIC9QYWdlcw0KL0NvdW50IDINCi9LaWRzIFsgNCAwIFIgNiAwIFIgXSANCj4+DQplbmRvYmoNCg0KNCAwIG9iag0KPDwNCi9UeXBlIC9QYWdlDQovUGFyZW50IDMgMCBSDQovUmVzb3VyY2VzIDw8DQovRm9udCA8PA0KL0YxIDkgMCBSIA0KPj4NCi9Qcm9jU2V0IDggMCBSDQo+Pg0KL01lZGlhQm94IFswIDAgNjEyLjAwMDAgNzkyLjAwMDBdDQovQ29udGVudHMgNSAwIFINCj4+DQplbmRvYmoNCg0KNSAwIG9iag0KPDwgL0xlbmd0aCAxMDc0ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBBIFNpbXBsZSBQREYgRmlsZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFGYNCjY5LjI1MDAgNjg4LjYwODAgVGQNCigganVzdCBmb3IgdXNlIGluIHRoZSBWaXJ0dWFsIE1lY2hhbmljcyB0dXRvcmlhbHMuIE1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NTIuNzUyMCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0K");
        
        // Añadir destinatarios
        data.addRecipient("Juan Pérez", "juan.perez@example.com", "+34600000001");
        data.addRecipient("María García", "maria.garcia@example.com", "+34600000002");
        data.addRecipient("Carlos López", "carlos.lopez@example.com", "+34600000003");
        data.addRecipient("Ana Martínez", "ana.martinez@example.com", "+34600000004");
        data.addRecipient("Pedro Sánchez", "pedro.sanchez@example.com", "+34600000005");
        
        System.out.println("✅ Datos preparados:");
        System.out.println("   - Documentos: " + data.getDocuments().size());
        System.out.println("   - Destinatarios: " + data.getRecipients().size());
        
        return data;
    }
    
    /**
     * Procesa el lote de firmas.
     * Para cada destinatario, crea un sobre con todos los documentos.
     */
    private static void processBatch(PscClientJava client, BatchSigningData data) throws Exception {
        System.out.println("\n🔄 Procesando lote de firmas...");
        
        // Timestamp para identificar el lote
        String batchTimestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String batchReference = "BATCH-" + batchTimestamp;
        
        // Lista para almacenar los futuros de cada operación
        List<CompletableFuture<String>> futures = new ArrayList<>();
        List<String> recipientNames = new ArrayList<>();
        
        // Para cada destinatario, crear un sobre con todos los documentos
        for (RecipientData recipient : data.getRecipients()) {
            // Crear sobre para este destinatario
            SimpleDocumentSet documentSet = createDocumentSetForRecipient(
                data, recipient, batchReference, batchTimestamp);
            
            // Iniciar la creación del sobre (asíncrono)
            CompletableFuture<String> future = client.getDocumentSets().createSimpleDocumentSet(documentSet);
            futures.add(future);
            recipientNames.add(recipient.getName());
            
            System.out.println("   📤 Enviando sobre a " + recipient.getName() + "...");
        }
        
        // Esperar a que todos los sobres se creen (con timeout)
        System.out.println("\n⏱️ Esperando resultados...");
        
        try {
            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0]));
            
            // Esperar con timeout
            allFutures.get(120, TimeUnit.SECONDS);
            
            // Mostrar resultados
            System.out.println("\n✅ Resultados del lote:");
            
            for (int i = 0; i < futures.size(); i++) {
                CompletableFuture<String> future = futures.get(i);
                String recipientName = recipientNames.get(i);
                
                try {
                    String documentSetId = future.get();
                    System.out.println("   - " + recipientName + ": ✅ ID = " + documentSetId);
                } catch (Exception e) {
                    System.out.println("   - " + recipientName + ": ❌ Error = " + e.getMessage());
                }
            }
            
            // Estadísticas
            long successCount = futures.stream()
                .filter(f -> !f.isCompletedExceptionally())
                .count();
            
            System.out.println("\n📊 Estadísticas:");
            System.out.println("   - Total: " + futures.size());
            System.out.println("   - Exitosos: " + successCount);
            System.out.println("   - Fallidos: " + (futures.size() - successCount));
            System.out.println("   - Tasa de éxito: " + (successCount * 100 / futures.size()) + "%");
            
        } catch (Exception e) {
            System.err.println("❌ Error esperando resultados: " + e.getMessage());
            
            // Verificar estado individual
            for (int i = 0; i < futures.size(); i++) {
                CompletableFuture<String> future = futures.get(i);
                String recipientName = recipientNames.get(i);
                
                if (future.isDone()) {
                    if (future.isCompletedExceptionally()) {
                        System.out.println("   - " + recipientName + ": ❌ Error");
                    } else {
                        try {
                            System.out.println("   - " + recipientName + ": ✅ ID = " + future.get());
                        } catch (Exception ex) {
                            System.out.println("   - " + recipientName + ": ❓ Estado desconocido");
                        }
                    }
                } else {
                    System.out.println("   - " + recipientName + ": ⏳ Pendiente");
                }
            }
        }
    }
    
    /**
     * Crea un sobre para un destinatario específico con todos los documentos del lote.
     */
    private static SimpleDocumentSet createDocumentSetForRecipient(
            BatchSigningData data, RecipientData recipient, 
            String batchReference, String timestamp) {
        
        // Seleccionar el primer documento como principal
        DocumentData mainDocument = data.getDocuments().get(0);
        
        // Crear documento principal
        DocumentContent document = new DocumentContent(
            mainDocument.getName(),
            mainDocument.getBase64Content()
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
        SingleDocumentRecipient singleRecipient = new SingleDocumentRecipient(
            recipient.getName(),       // name
            recipient.getEmail(),      // email
            null,                      // cardId
            recipient.getPhone(),      // phoneNumber
            null,                      // deviceId
            null,                      // accessCode
            null,                      // attachments
            RecipientAuthenticationType.BASIC, // authType
            RecipientActionType.BIO_SIGNATURE, // actionType
            widget                     // widget
        );
        
        // Crear sobre
        return new SimpleDocumentSet(
            "Documentos para " + recipient.getName() + " - " + timestamp, // documentSetName
            "Lote de documentos para firma", // description
            batchReference,            // reference
            null,                      // teamId
            "Sistema de Firma en Lote", // senderName
            "batch-system@example.com", // senderMail
            30,                        // expirationDaysTimeout
            false,                     // ltv
            null,                      // corporateSignature
            document,                  // document
            singleRecipient            // recipient
        );
    }
    
    /**
     * Clase para almacenar los datos del lote de firmas.
     */
    private static class BatchSigningData {
        private final List<DocumentData> documents = new ArrayList<>();
        private final List<RecipientData> recipients = new ArrayList<>();
        
        public void addDocument(String name, String base64Content) {
            documents.add(new DocumentData(name, base64Content));
        }
        
        public void addRecipient(String name, String email, String phone) {
            recipients.add(new RecipientData(name, email, phone));
        }
        
        public List<DocumentData> getDocuments() {
            return documents;
        }
        
        public List<RecipientData> getRecipients() {
            return recipients;
        }
    }
    
    /**
     * Clase para almacenar los datos de un documento.
     */
    private static class DocumentData {
        private final String name;
        private final String base64Content;
        
        public DocumentData(String name, String base64Content) {
            this.name = name;
            this.base64Content = base64Content;
        }
        
        public String getName() {
            return name;
        }
        
        public String getBase64Content() {
            return base64Content;
        }
    }
    
    /**
     * Clase para almacenar los datos de un destinatario.
     */
    private static class RecipientData {
        private final String name;
        private final String email;
        private final String phone;
        
        public RecipientData(String name, String email, String phone) {
            this.name = name;
            this.email = email;
            this.phone = phone;
        }
        
        public String getName() {
            return name;
        }
        
        public String getEmail() {
            return email;
        }
        
        public String getPhone() {
            return phone;
        }
    }
}