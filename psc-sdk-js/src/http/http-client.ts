import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios';
import { PscConfig } from '../config/psc-config';
import { PscApiException, PscNetworkException } from '../exceptions/psc-exceptions';

/**
 * Cliente HTTP para realizar peticiones a la API PSC
 */
export class HttpClient {
    private axiosInstance: AxiosInstance;

    constructor(private config: PscConfig) {
        this.axiosInstance = this.createAxiosInstance();
    }

    private createAxiosInstance(): AxiosInstance {
        const instance = axios.create({
            baseURL: this.config.baseUrl,
            timeout: this.config.requestTimeoutMs,
            headers: {
                'Content-Type': 'application/json',
                'User-Agent': 'PSC-SDK-JS/1.0.0'
            }
        });

        // Configurar autenticación
        this.setupAuthentication(instance);

        // Configurar interceptores
        this.setupInterceptors(instance);

        return instance;
    }

    private setupAuthentication(instance: AxiosInstance): void {
        instance.interceptors.request.use((config) => {
            if (this.config.bearerToken) {
                config.headers.Authorization = `Bearer ${this.config.bearerToken}`;
            } else if (this.config.apiKey) {
                config.headers.Authorization = `Api-Key ${this.config.apiKey}`;
            }
            return config;
        });
    }

    private setupInterceptors(instance: AxiosInstance): void {
        // Request interceptor para logging
        if (this.config.enableLogging) {
            instance.interceptors.request.use((config) => {
                console.log(`🚀 REQUEST: ${config.method?.toUpperCase()} ${config.url}`);
                if (config.data) {
                    console.log('📤 Data:', JSON.stringify(config.data, null, 2));
                }
                return config;
            });
        }

        // Response interceptor para logging y manejo de errores
        instance.interceptors.response.use(
            (response) => {
                if (this.config.enableLogging) {
                    console.log(`✅ RESPONSE: ${response.status} ${response.statusText}`);
                    console.log(`📥 Data:`, response.data);
                }
                return response;
            },
            (error) => {
                if (this.config.enableLogging) {
                    console.error(`❌ ERROR: ${error.message}`);
                    if (error.response) {
                        console.error(`Status: ${error.response.status}`);
                        console.error(`Data:`, error.response.data);
                    }
                }

                // Convertir errores de axios a excepciones PSC
                if (error.response) {
                    // Error de respuesta HTTP
                    const statusCode = error.response.status;
                    const errorBody = typeof error.response.data === 'string' 
                        ? error.response.data 
                        : JSON.stringify(error.response.data);
                    
                    throw new PscApiException(
                        `Request failed: ${statusCode} ${error.response.statusText}`,
                        statusCode,
                        errorBody,
                        error
                    );
                } else if (error.request) {
                    // Error de red
                    throw new PscNetworkException(
                        `Network error: ${error.message}`,
                        error
                    );
                } else {
                    // Error de configuración
                    throw new PscNetworkException(
                        `Request setup error: ${error.message}`,
                        error
                    );
                }
            }
        );
    }

    /**
     * Realiza una petición GET
     */
    async get<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
        const response = await this.axiosInstance.get<T>(url, config);
        return response.data;
    }

    /**
     * Realiza una petición POST
     */
    async post<T>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
        const response = await this.axiosInstance.post<T>(url, data, config);
        return response.data;
    }

    /**
     * Realiza una petición PUT
     */
    async put<T>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
        const response = await this.axiosInstance.put<T>(url, data, config);
        return response.data;
    }

    /**
     * Realiza una petición DELETE
     */
    async delete<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
        const response = await this.axiosInstance.delete<T>(url, config);
        return response.data;
    }

    /**
     * Descarga datos binarios
     */
    async downloadBytes(url: string): Promise<ArrayBuffer> {
        const response = await this.axiosInstance.get(url, {
            responseType: 'arraybuffer'
        });
        return response.data;
    }

    /**
     * Obtiene la instancia de axios para casos especiales
     */
    getAxiosInstance(): AxiosInstance {
        return this.axiosInstance;
    }
}