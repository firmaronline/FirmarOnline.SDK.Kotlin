import { PscConfigurationException } from '../exceptions/psc-exceptions';

/**
 * Configuración del cliente PSC
 */
export interface PscConfig {
    baseUrl: string;
    apiKey?: string;
    bearerToken?: string;
    connectTimeoutMs: number;
    requestTimeoutMs: number;
    enableLogging: boolean;
}

/**
 * Opciones para crear la configuración
 */
export interface PscConfigOptions {
    baseUrl?: string;
    apiKey?: string;
    bearerToken?: string;
    connectTimeoutMs?: number;
    requestTimeoutMs?: number;
    enableLogging?: boolean;
}

/**
 * Clase para construir configuraciones PSC
 */
export class PscConfigBuilder {
    private config: PscConfig = {
        baseUrl: 'https://restapi.firmar.online',
        connectTimeoutMs: 30000,
        requestTimeoutMs: 60000,
        enableLogging: false
    };

    /**
     * Establece la URL base de la API
     */
    baseUrl(url: string): PscConfigBuilder {
        this.config.baseUrl = url;
        return this;
    }

    /**
     * Establece la API key
     */
    apiKey(key: string): PscConfigBuilder {
        this.config.apiKey = key;
        return this;
    }

    /**
     * Establece el bearer token
     */
    bearerToken(token: string): PscConfigBuilder {
        this.config.bearerToken = token;
        return this;
    }

    /**
     * Establece el timeout de conexión en milisegundos
     */
    connectTimeout(ms: number): PscConfigBuilder {
        this.config.connectTimeoutMs = ms;
        return this;
    }

    /**
     * Establece el timeout de request en milisegundos
     */
    requestTimeout(ms: number): PscConfigBuilder {
        this.config.requestTimeoutMs = ms;
        return this;
    }

    /**
     * Habilita o deshabilita el logging
     */
    enableLogging(enabled: boolean): PscConfigBuilder {
        this.config.enableLogging = enabled;
        return this;
    }

    /**
     * Construye la configuración
     */
    build(): PscConfig {
        this.validate();
        return { ...this.config };
    }

    private validate(): void {
        if (!this.config.apiKey && !this.config.bearerToken) {
            throw new PscConfigurationException(
                'Debe proporcionar un API Key o Bearer Token'
            );
        }
    }
}

/**
 * Utilidades para crear configuraciones PSC
 */
export class PscConfigFactory {
    /**
     * Configuración desde variables de entorno
     */
    static fromEnvironment(): PscConfig {
        const apiKey = process.env.PSC_API_KEY;
        const bearerToken = process.env.PSC_BEARER_TOKEN;
        const baseUrl = process.env.PSC_BASE_URL || 'https://restapi.firmar.online';
        const enableLogging = process.env.PSC_ENABLE_LOGGING === 'true';
        const connectTimeoutMs = parseInt(process.env.PSC_CONNECT_TIMEOUT_MS || '30000');
        const requestTimeoutMs = parseInt(process.env.PSC_REQUEST_TIMEOUT_MS || '60000');

        if (!apiKey && !bearerToken) {
            throw new PscConfigurationException(
                'Debe configurar PSC_API_KEY o PSC_BEARER_TOKEN en las variables de entorno'
            );
        }

        return {
            baseUrl,
            apiKey,
            bearerToken,
            connectTimeoutMs,
            requestTimeoutMs,
            enableLogging
        };
    }

    /**
     * Configuración para desarrollo/sandbox
     */
    static sandbox(apiKey: string): PscConfig {
        return {
            baseUrl: 'https://restapi.firmar.info',
            apiKey,
            connectTimeoutMs: 30000,
            requestTimeoutMs: 60000,
            enableLogging: true
        };
    }

    /**
     * Configuración para producción
     */
    static production(apiKey: string): PscConfig {
        return {
            baseUrl: 'https://restapi.firmar.online',
            apiKey,
            connectTimeoutMs: 30000,
            requestTimeoutMs: 60000,
            enableLogging: false
        };
    }

    /**
     * Configuración personalizada
     */
    static custom(options: PscConfigOptions): PscConfig {
        const builder = new PscConfigBuilder();

        if (options.baseUrl) builder.baseUrl(options.baseUrl);
        if (options.apiKey) builder.apiKey(options.apiKey);
        if (options.bearerToken) builder.bearerToken(options.bearerToken);
        if (options.connectTimeoutMs) builder.connectTimeout(options.connectTimeoutMs);
        if (options.requestTimeoutMs) builder.requestTimeout(options.requestTimeoutMs);
        if (options.enableLogging !== undefined) builder.enableLogging(options.enableLogging);

        return builder.build();
    }
}

/**
 * Función helper para crear configuraciones con sintaxis fluida
 */
export function createPscConfig(): PscConfigBuilder {
    return new PscConfigBuilder();
}