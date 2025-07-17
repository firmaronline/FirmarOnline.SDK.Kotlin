package com.firmar.online.psc.java;

import com.firmar.online.psc.config.PscConfig;
import com.firmar.online.psc.model.*;
import org.junit.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.junit.Assert.*;

/**
 * Pruebas de integración para verificar la interoperabilidad con Java.
 * 
 * Estas pruebas verifican que los adaptadores Java funcionan correctamente
 * y que la API es utilizable desde código Java.
 */
public class PscClientJavaTest {

    private static final String TEST_API_KEY = "test-api-key";
    
    @Test
    public void shouldCreateClientWithFactoryMethods() {
        // Verificar que los métodos de fábrica estáticos funcionan desde Java
        PscClientJava productionClient = PscClientJava.production(TEST_API_KEY);
        assertNotNull("El cliente de producción no debe ser nulo", productionClient);
        
        PscClientJava sandboxClient = PscClientJava.sandbox(TEST_API_KEY);
        assertNotNull("El cliente de sandbox no debe ser nulo", sandboxClient);
        
        // Cerrar clientes para liberar recursos
        productionClient.close();
        sandboxClient.close();
    }
    
    @Test
    public void shouldCreateClientWithCustomConfig() {
        // Verificar que se puede crear un cliente con configuración personalizada
        PscConfig config = PscConfig.production(TEST_API_KEY);
        
        PscClientJava client = PscClientJava.create(config);
        assertNotNull("El cliente con configuración personalizada no debe ser nulo", client);
        
        // Verificar que los servicios están disponibles
        assertNotNull("El servicio de sobres no debe ser nulo", client.getDocumentSets());
        assertNotNull("El servicio de documentos no debe ser nulo", client.getDocuments());
        assertNotNull("El servicio de dispositivos no debe ser nulo", client.getDevices());
        
        client.close();
    }
    
    @Test
    public void shouldReturnCompletableFutureFromMethods() {
        // Verificar que los métodos devuelven CompletableFuture
        PscClientJava client = PscClientJava.sandbox(TEST_API_KEY);
        
        // Crear un sobre simple (no se ejecutará realmente, solo verificamos el tipo)
        SimpleDocumentSet documentSet = createTestDocumentSet();
        CompletableFuture<String> future = client.getDocumentSets().createSimpleDocumentSet(documentSet);
        
        assertNotNull("El CompletableFuture no debe ser nulo", future);
        assertTrue("El resultado debe ser un CompletableFuture<String>", future instanceof CompletableFuture);
        
        client.close();
    }
    
    @Test
    public void shouldHandleExceptionsCorrectly() {
        // Verificar que las excepciones se manejan correctamente en Java
        PscClientJava client = PscClientJava.sandbox("invalid-api-key");
        
        // Intentar crear un sobre con una API key inválida
        SimpleDocumentSet documentSet = createTestDocumentSet();
        CompletableFuture<String> future = client.getDocumentSets().createSimpleDocumentSet(documentSet);
        
        try {
            // Esto debería fallar con una excepción
            String result = future.get();
            fail("Debería haber lanzado una excepción");
        } catch (InterruptedException e) {
            fail("No debería haber sido interrumpido");
        } catch (ExecutionException e) {
            // Verificar que la causa es una excepción de la API
            assertTrue("La causa debe ser una excepción de la API", 
                e.getCause().getClass().getName().contains("PscApiException"));
        }
        
        client.close();
    }
    
    @Test
    public void shouldConvertKotlinEnumsCorrectly() {
        // Verificar que los enums de Kotlin se pueden usar desde Java
        RecipientActionType actionType = RecipientActionType.BIO_SIGNATURE;
        assertEquals("El valor del enum debe ser correcto", 30, actionType.getValue());
        
        RecipientAuthenticationType authType = RecipientAuthenticationType.BASIC;
        assertEquals("El valor del enum debe ser correcto", 10, authType.getValue());
        
        DocumentSetStatusCode statusCode = DocumentSetStatusCode.COMPLETED;
        assertEquals("El valor del enum debe ser correcto", 3, statusCode.getValue());
    }
    
    /**
     * Crea un sobre de prueba para las pruebas
     */
    private SimpleDocumentSet createTestDocumentSet() {
        // Crear documento
        DocumentContent document = new DocumentContent(
            "test.pdf",
            "JVBERi0xLjMNCiXi48/TDQoNCjEgMCBvYmo=" // PDF truncado para la prueba
        );
        
        // Crear widget
        Widget widget = new Widget(
            null, null, null, 200, 50, 1, 100, 200
        );
        
        // Crear destinatario
        SingleDocumentRecipient recipient = new SingleDocumentRecipient(
            "Test User",
            "test@example.com",
            null, null, null, null, null,
            RecipientAuthenticationType.BASIC,
            RecipientActionType.BIO_SIGNATURE,
            widget
        );
        
        // Crear sobre
        return new SimpleDocumentSet(
            "Test Document Set",
            "Test Description",
            null, null,
            "Test Sender",
            "sender@example.com",
            30, false, null,
            document, recipient
        );
    }
}