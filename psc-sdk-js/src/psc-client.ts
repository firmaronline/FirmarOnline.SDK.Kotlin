import { PscConfig, PscConfigFactory } from './config/psc-config';
import { DocumentSetService } from './services/document-set-service';
import { DocumentService } from './services/document-service';
import { DeviceService } from './services/device-service';

/**
 * Cliente principal del SDK PSC para JavaScript/TypeScript.
 * 
 * Este cliente proporciona acceso completo a la API de Firmar Online PSC,
 * incluyendo creación de sobres, gestión de documentos y consulta de estados.
 * 
 * ## Características principales:
 * - **Asíncrono**: Todas las operaciones devuelven Promises
 * - **Type-safe**: Tipado completo con TypeScript
 * - **Configuración flexible**: Soporta múltiples formas de configuración
 * - **Logging opcional**: Control granular del logging HTTP
 * - **Manejo de errores**: Excepciones específicas para diferentes tipos de error
 * 
 * ## Ejemplo de uso básico:
 * ```typescript
 * const client = PscClient.production('tu-api-key');
 * 
 * const documentSetId = await client.documentSets.createSimpleDocumentSet(documentSet);
 * const info = await client.documentSets.getDocumentSet(documentSetId);
 * ```
 * 
 * ## Uso con async/await:
 * ```typescript
 * async function example() {
 *     const client = PscClient.production('api-key');
 *     try {
 *         const result = await client.documentSets.createSimpleDocumentSet(documentSet);
 *         console.log('Sobre creado:', result);
 *     } catch (error) {
 *         console.error('Error:', error.message);
 *     }
 * }
 * ```
 */
export class PscClient {
    /**
     * Servicio para gestión de sobres de documentos.
     * 
     * Permite crear, consultar, cancelar y gestionar sobres de documentos
     * para firma electrónica y notificación certificada.
     */
    public readonly documentSets: DocumentSetService;

    /**
     * Servicio para gestión de documentos individuales.
     * 
     * Permite consultar información de documentos específicos,
     * descargar documentos originales y firmados.
     */
    public readonly documents: DocumentService;

    /**
     * Servicio para gestión de dispositivos de usuario.
     * 
     * Permite consultar dispositivos registrados para firma
     * con certificados digitales.
     */
    public readonly devices: DeviceService;

    /**
     * Crea una nueva instancia del cliente PSC.
     * 
     * @param config Configuración del cliente PSC
     */
    constructor(private config: PscConfig) {
        this.documentSets = new DocumentSetService(config);
        this.documents = new DocumentService(config);
        this.devices = new DeviceService(config);
    }

    /**
     * Crea un cliente configurado desde variables de entorno.
     * 
     * Variables de entorno requeridas:
     * - `PSC_API_KEY`: Tu API key de Firmar Online
     * - `PSC_BASE_URL`: URL base de la API (opcional, por defecto producción)
     * - `PSC_ENABLE_LOGGING`: Habilitar logging HTTP (opcional, por defecto false)
     * - `PSC_CONNECT_TIMEOUT_MS`: Timeout de conexión en ms (opcional, por defecto 30000)
     * - `PSC_REQUEST_TIMEOUT_MS`: Timeout de request en ms (opcional, por defecto 60000)
     * 
     * ## Ejemplo:
     * ```bash
     * export PSC_API_KEY="tu-api-key"
     * export PSC_BASE_URL="https://restapi.firmar.online"
     * export PSC_ENABLE_LOGGING="true"
     * ```
     * 
     * ```typescript
     * const client = PscClient.fromEnvironment();
     * ```
     * 
     * @returns Cliente PSC configurado desde variables de entorno
     * @throws PscConfigurationException si no se encuentra PSC_API_KEY
     */
    static fromEnvironment(): PscClient {
        return new PscClient(PscConfigFactory.fromEnvironment());
    }

    /**
     * Crea un cliente preconfigurado para el entorno de sandbox/desarrollo.
     * 
     * Este cliente está configurado para:
     * - URL: https://restapi.firmar.info (sandbox)
     * - Logging habilitado para debugging
     * - Timeouts estándar
     * 
     * **Importante**: Solo usar para desarrollo y testing.
     * 
     * ## Ejemplo:
     * ```typescript
     * const client = PscClient.sandbox('tu-api-key-sandbox');
     * ```
     * 
     * @param apiKey Tu API key para el entorno de sandbox
     * @returns Cliente PSC configurado para sandbox
     */
    static sandbox(apiKey: string): PscClient {
        return new PscClient(PscConfigFactory.sandbox(apiKey));
    }

    /**
     * Crea un cliente preconfigurado para el entorno de producción.
     * 
     * Este cliente está configurado para:
     * - URL: https://restapi.firmar.online (producción)
     * - Logging deshabilitado por defecto
     * - Timeouts optimizados para producción
     * 
     * ## Ejemplo:
     * ```typescript
     * const client = PscClient.production('tu-api-key-produccion');
     * ```
     * 
     * @param apiKey Tu API key para el entorno de producción
     * @returns Cliente PSC configurado para producción
     */
    static production(apiKey: string): PscClient {
        return new PscClient(PscConfigFactory.production(apiKey));
    }

    /**
     * Obtiene la configuración actual del cliente
     */
    getConfig(): PscConfig {
        return { ...this.config };
    }
}