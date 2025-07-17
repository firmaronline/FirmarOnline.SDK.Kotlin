package com.firmar.online.psc.example;

import com.firmar.online.psc.java.PscClientJava;
import com.firmar.online.psc.model.*;
import com.firmar.online.psc.util.FileUtils;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Ejemplos avanzados de uso del SDK PSC desde Java.
 * 
 * Este ejemplo muestra casos de uso más avanzados como:
 * - Operaciones en paralelo
 * - Composición de operaciones
 * - Manejo avanzado de errores
 * - Monitoreo de estado
 * - Descarga de documentos
 */
public class JavaAdvancedExample {

    private static final String API_KEY = "7715b86c-14ac-4118-a91a-58b13f422e39";
    
    public static void main(String[] args) {
        System.out.println("🚀 PSC SDK Java - Ejemplos Avanzados");
        System.out.println("===================================");
        
        // Crear cliente usando try-with-resources para cierre automático
        try (PscClientJava client = PscClientJava.production(API_KEY)) {
            
            // Ejecutar ejemplos
            runAdvancedExamples(client);
            
        } catch (Exception e) {
            System.err.println("❌ Error general: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void runAdvancedExamples(PscClientJava client) {
        try {
            // Ejemplo 1: Crear múltiples sobres en paralelo
            createMultipleDocumentSets(client);
            
            // Ejemplo 2: Buscar y filtrar sobres
            searchAndFilterDocumentSets(client);
            
            // Ejemplo 3: Monitoreo de estado con retry
            monitorDocumentSetWithRetry(client, "document-set-id-here");
            
            // Ejemplo 4: Manejo avanzado de errores
            demonstrateAdvancedErrorHandling(client);
            
            // Ejemplo 5: Descargar y guardar documentos
            downloadAndSaveDocuments(client, "document-set-id-here", "document-id-here");
            
        } catch (Exception e) {
            System.err.println("❌ Error en ejemplos: " + e.getMessage());
        }
    }
    
    /**
     * Ejemplo 1: Crear múltiples sobres en paralelo
     */
    private static void createMultipleDocumentSets(PscClientJava client) throws Exception {
        System.out.println("\n📦 Creando múltiples sobres en paralelo...");
        
        // Crear 3 sobres diferentes
        SimpleDocumentSet documentSet1 = createSampleDocumentSet("Sobre Paralelo 1");
        SimpleDocumentSet documentSet2 = createSampleDocumentSet("Sobre Paralelo 2");
        SimpleDocumentSet documentSet3 = createSampleDocumentSet("Sobre Paralelo 3");
        
        // Iniciar las operaciones en paralelo
        CompletableFuture<String> future1 = client.getDocumentSets().createSimpleDocumentSet(documentSet1);
        CompletableFuture<String> future2 = client.getDocumentSets().createSimpleDocumentSet(documentSet2);
        CompletableFuture<String> future3 = client.getDocumentSets().createSimpleDocumentSet(documentSet3);
        
        // Esperar a que todas las operaciones terminen
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(future1, future2, future3);
        
        try {
            // Esperar con timeout
            allFutures.get(60, TimeUnit.SECONDS);
            
            // Obtener resultados
            String id1 = future1.isCompletedExceptionally() ? "Error" : future1.get();
            String id2 = future2.isCompletedExceptionally() ? "Error" : future2.get();
            String id3 = future3.isCompletedExceptionally() ? "Error" : future3.get();
            
            System.out.println("✅ Sobres creados en paralelo:");
            System.out.println("   - Sobre 1: " + id1);
            System.out.println("   - Sobre 2: " + id2);
            System.out.println("   - Sobre 3: " + id3);
            
        } catch (Exception e) {
            System.err.println("❌ Error creando sobres en paralelo: " + e.getMessage());
            
            // Verificar estado individual de cada operación
            if (future1.isCompletedExceptionally()) {
                System.err.println("   - Sobre 1: Error");
            }
            if (future2.isCompletedExceptionally()) {
                System.err.println("   - Sobre 2: Error");
            }
            if (future3.isCompletedExceptionally()) {
                System.err.println("   - Sobre 3: Error");
            }
        }
    }
    
    /**
     * Ejemplo 2: Buscar y filtrar sobres
     */
    private static void searchAndFilterDocumentSets(PscClientJava client) throws Exception {
        System.out.println("\n🔍 Buscando y filtrando sobres...");
        
        try {
            // Obtener todos los sobres
            List<DocumentSetInfo> allDocumentSets = client.getDocumentSets().listDocumentSets().get();
            
            // Filtrar sobres completados
            List<DocumentSetInfo> completedSets = allDocumentSets.stream()
                .filter(info -> info.getStatusCode() == DocumentSetStatusCode.COMPLETED)
                .collect(Collectors.toList());
            
            // Filtrar sobres pendientes
            List<DocumentSetInfo> pendingSets = allDocumentSets.stream()
                .filter(info -> info.getStatusCode() == DocumentSetStatusCode.PENDING)
                .collect(Collectors.toList());
            
            // Filtrar sobres por nombre
            List<DocumentSetInfo> filteredByName = allDocumentSets.stream()
                .filter(info -> info.getDocumentSetName().contains("Contrato"))
                .collect(Collectors.toList());
            
            // Mostrar resultados
            System.out.println("✅ Resultados de búsqueda:");
            System.out.println("   - Total de sobres: " + allDocumentSets.size());
            System.out.println("   - Sobres completados: " + completedSets.size());
            System.out.println("   - Sobres pendientes: " + pendingSets.size());
            System.out.println("   - Sobres con 'Contrato' en el nombre: " + filteredByName.size());
            
            // Mostrar los 3 sobres más recientes
            System.out.println("\n📋 Sobres más recientes:");
            allDocumentSets.stream()
                .limit(3)
                .forEach(info -> {
                    System.out.println("   - " + info.getDocumentSetName() + " (" + info.getStatusCode() + ")");
                });
            
        } catch (Exception e) {
            System.err.println("❌ Error buscando sobres: " + e.getMessage());
        }
    }
    
    /**
     * Ejemplo 3: Monitoreo de estado con retry
     */
    private static void monitorDocumentSetWithRetry(PscClientJava client, String documentSetId) {
        System.out.println("\n⏱️ Monitoreando estado del sobre con retry...");
        
        // Este ejemplo está comentado porque requiere un ID de sobre válido
        // Para usarlo, descomenta el código y proporciona un ID válido
        
        /*
        // Configuración de retry
        final int MAX_RETRIES = 10;
        final int DELAY_SECONDS = 5;
        
        // Función para verificar estado con retry
        CompletableFuture<DocumentSetInfo> monitorFuture = CompletableFuture.supplyAsync(() -> {
            DocumentSetInfo lastInfo = null;
            
            for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
                try {
                    // Obtener estado actual
                    lastInfo = client.getDocumentSets().getDocumentSet(documentSetId).get();
                    
                    System.out.println("   Intento " + (attempt + 1) + ": Estado = " + lastInfo.getStatusCode());
                    
                    // Si está completado o cancelado, terminar
                    if (lastInfo.getStatusCode() == DocumentSetStatusCode.COMPLETED || 
                        lastInfo.getStatusCode() == DocumentSetStatusCode.CANCELED) {
                        return lastInfo;
                    }
                    
                    // Esperar antes del siguiente intento
                    Thread.sleep(DELAY_SECONDS * 1000);
                    
                } catch (Exception e) {
                    System.err.println("   Error en intento " + (attempt + 1) + ": " + e.getMessage());
                    
                    try {
                        Thread.sleep(DELAY_SECONDS * 1000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Monitoreo interrumpido", ie);
                    }
                }
            }
            
            // Si llegamos aquí, se agotaron los intentos
            return lastInfo;
        });
        
        try {
            DocumentSetInfo finalInfo = monitorFuture.get();
            
            if (finalInfo != null) {
                System.out.println("✅ Estado final: " + finalInfo.getStatusCode());
                System.out.println("   Nombre: " + finalInfo.getDocumentSetName());
            } else {
                System.out.println("⚠️ No se pudo determinar el estado final");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error en monitoreo: " + e.getMessage());
        }
        */
        
        // Mensaje para el ejemplo
        System.out.println("   (Este ejemplo está comentado, proporciona un ID válido para usarlo)");
    }
    
    /**
     * Ejemplo 4: Manejo avanzado de errores
     */
    private static void demonstrateAdvancedErrorHandling(PscClientJava client) {
        System.out.println("\n🛡️ Demostrando manejo avanzado de errores...");
        
        // Caso 1: API Key inválida
        try (PscClientJava invalidClient = PscClientJava.production("invalid-api-key")) {
            SimpleDocumentSet documentSet = createSampleDocumentSet("Test Error Handling");
            
            invalidClient.getDocumentSets().createSimpleDocumentSet(documentSet)
                .handle((result, ex) -> {
                    if (ex != null) {
                        System.out.println("✅ Error capturado correctamente (API Key inválida)");
                        System.out.println("   Tipo: " + ex.getClass().getSimpleName());
                        System.out.println("   Mensaje: " + ex.getMessage());
                    } else {
                        System.err.println("❌ No se produjo el error esperado");
                    }
                    return null;
                })
                .join();
        } catch (Exception e) {
            System.out.println("✅ Error capturado en el cierre del cliente");
        }
        
        // Caso 2: Documento inválido
        SimpleDocumentSet invalidDocumentSet = new SimpleDocumentSet(
            "Documento Inválido",
            "Prueba de error",
            null, null,
            "Test Sender",
            "sender@example.com",
            30, false, null,
            new DocumentContent("invalid.pdf", "invalid-base64"), // Base64 inválido
            null // Destinatario nulo (requerido)
        );
        
        client.getDocumentSets().createSimpleDocumentSet(invalidDocumentSet)
            .handle((result, ex) -> {
                if (ex != null) {
                    System.out.println("✅ Error capturado correctamente (documento inválido)");
                    System.out.println("   Tipo: " + ex.getClass().getSimpleName());
                    System.out.println("   Mensaje: " + ex.getMessage());
                } else {
                    System.err.println("❌ No se produjo el error esperado");
                }
                return null;
            })
            .join();
    }
    
    /**
     * Ejemplo 5: Descargar y guardar documentos
     */
    private static void downloadAndSaveDocuments(PscClientJava client, String documentSetId, String documentId) {
        System.out.println("\n📥 Descargando y guardando documentos...");
        
        // Este ejemplo está comentado porque requiere IDs válidos
        // Para usarlo, descomenta el código y proporciona IDs válidos
        
        /*
        try {
            // Crear directorio de descargas
            File downloadsDir = new File("downloads");
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs();
            }
            
            // 1. Descargar documento original
            CompletableFuture<byte[]> originalFuture = client.getDocuments()
                .downloadOriginalDocument(documentSetId, documentId);
                
            // 2. Descargar documento firmado
            CompletableFuture<byte[]> signedFuture = client.getDocuments()
                .downloadSignedDocument(documentSetId, documentId);
                
            // 3. Descargar sobre completo
            CompletableFuture<byte[]> zipFuture = client.getDocumentSets()
                .downloadSignedDocumentSet(documentSetId);
                
            // Esperar a que todas las descargas terminen
            CompletableFuture.allOf(originalFuture, signedFuture, zipFuture).get();
            
            // Guardar archivos
            Files.write(Paths.get("downloads/original_" + documentId + ".pdf"), originalFuture.get());
            Files.write(Paths.get("downloads/signed_" + documentId + ".pdf"), signedFuture.get());
            Files.write(Paths.get("downloads/complete_" + documentSetId + ".zip"), zipFuture.get());
            
            System.out.println("✅ Archivos descargados correctamente:");
            System.out.println("   - Original: downloads/original_" + documentId + ".pdf");
            System.out.println("   - Firmado: downloads/signed_" + documentId + ".pdf");
            System.out.println("   - Completo: downloads/complete_" + documentSetId + ".zip");
            
        } catch (Exception e) {
            System.err.println("❌ Error descargando documentos: " + e.getMessage());
        }
        */
        
        // Mensaje para el ejemplo
        System.out.println("   (Este ejemplo está comentado, proporciona IDs válidos para usarlo)");
    }
    
    /**
     * Crea un sobre de ejemplo para las pruebas
     */
    private static SimpleDocumentSet createSampleDocumentSet(String name) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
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
            "Java Advanced User",      // name
            "java-advanced@example.com", // email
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
        return new SimpleDocumentSet(
            name + " - " + timestamp,  // documentSetName
            "Created from Java advanced example", // description
            "JAVA-ADV-" + System.currentTimeMillis(), // reference
            null,                      // teamId
            "Java Advanced Sender",    // senderName
            "java-advanced@example.com", // senderMail
            30,                        // expirationDaysTimeout
            false,                     // ltv
            null,                      // corporateSignature
            document,                  // document
            recipient                  // recipient
        );
    }
}