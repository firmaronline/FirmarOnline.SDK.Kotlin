import { HttpClient } from '../http/http-client';
import { PscConfig } from '../config/psc-config';

/**
 * Servicio base que proporciona funcionalidades comunes
 */
export abstract class BaseService {
    protected httpClient: HttpClient;

    constructor(config: PscConfig) {
        this.httpClient = new HttpClient(config);
    }

    /**
     * Realiza una petición GET
     */
    protected async get<T>(url: string): Promise<T> {
        return await this.httpClient.get<T>(url);
    }

    /**
     * Realiza una petición POST
     */
    protected async post<T>(url: string, data?: any): Promise<T> {
        return await this.httpClient.post<T>(url, data);
    }

    /**
     * Realiza una petición PUT
     */
    protected async put<T>(url: string, data?: any): Promise<T> {
        return await this.httpClient.put<T>(url, data);
    }

    /**
     * Realiza una petición DELETE
     */
    protected async delete<T>(url: string): Promise<T> {
        return await this.httpClient.delete<T>(url);
    }

    /**
     * Descarga datos binarios
     */
    protected async downloadBytes(url: string): Promise<ArrayBuffer> {
        return await this.httpClient.downloadBytes(url);
    }
}