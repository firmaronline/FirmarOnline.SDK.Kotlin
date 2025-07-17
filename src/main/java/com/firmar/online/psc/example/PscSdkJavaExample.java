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
            PscClientJava client = PscClientJava.sandbox("7715b86c-14ac-4118-a91a-58b13f422e39");
            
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
            System.err.println("❌ Error: " + e.getMessage());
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
                RecipientAuthenticationType.BASIC, // authType
                RecipientActionType.BIO_SIGNATURE, // actionType
                widget,                    // widget
                null,                      // accessCode
                null                       // attachments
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
            System.err.println("❌ Error al crear sobre: " + e.getMessage());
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
            System.err.println("❌ Error al obtener información del sobre: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Crear un PDF de ejemplo en base64
     */
    private static String createSamplePdfBase64() {
        // PDF mínimo válido con contenido de ejemplo
        String pdfContent = "%PDF-1.4\n" +
            "1 0 obj\n" +
            "<<\n" +
            "/Type /Catalog\n" +
            "/Pages 2 0 R\n" +
            ">>\n" +
            "endobj\n" +
            "\n" +
            "2 0 obj\n" +
            "<<\n" +
            "/Type /Pages\n" +
            "/Kids [3 0 R]\n" +
            "/Count 1\n" +
            ">>\n" +
            "endobj\n" +
            "\n" +
            "3 0 obj\n" +
            "<<\n" +
            "/Type /Page\n" +
            "/Parent 2 0 R\n" +
            "/MediaBox [0 0 612 792]\n" +
            "/Contents 4 0 R\n" +
            "/Resources <<\n" +
            "/Font <<\n" +
            "/F1 5 0 R\n" +
            ">>\n" +
            ">>\n" +
            ">>\n" +
            "endobj\n" +
            "\n" +
            "4 0 obj\n" +
            "<<\n" +
            "/Length 44\n" +
            ">>\n" +
            "stream\n" +
            "BT\n" +
            "/F1 12 Tf\n" +
            "100 700 Td\n" +
            "(Documento de ejemplo para firma) Tj\n" +
            "ET\n" +
            "endstream\n" +
            "endobj\n" +
            "\n" +
            "5 0 obj\n" +
            "<<\n" +
            "/Type /Font\n" +
            "/Subtype /Type1\n" +
            "/BaseFont /Helvetica\n" +
            ">>\n" +
            "endobj\n" +
            "\n" +
            "xref\n" +
            "0 6\n" +
            "0000000000 65535 f \n" +
            "0000000009 00000 n \n" +
            "0000000058 00000 n \n" +
            "0000000115 00000 n \n" +
            "0000000274 00000 n \n" +
            "0000000369 00000 n \n" +
            "trailer\n" +
            "<<\n" +
            "/Size 6\n" +
            "/Root 1 0 R\n" +
            ">>\n" +
            "startxref\n" +
            "466\n" +
            "%%EOF";
        
        // Convertir a base64
        return Base64.getEncoder().encodeToString(pdfContent.getBytes(StandardCharsets.UTF_8));
    }
}