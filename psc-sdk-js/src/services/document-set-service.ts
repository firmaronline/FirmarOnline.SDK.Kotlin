import { BaseService } from './base-service';
import { SimpleDocumentSet, DocumentSetInfo } from '../types/models';
import { PscConfig } from '../config/psc-config';

/**
 * Servicio para gestión completa de sobres de documentos.
 * 
 * Este servicio proporciona todas las operaciones necesarias para el ciclo de vida
 * completo de un sobre de documentos, desde su creación hasta su finalización.
 */
export class DocumentSetService extends BaseService {
    
    constructor(config: PscConfig) {
        super(config);
    }

    /**
     * Crea un sobre simple con un único documento y destinatario.
     * 
     * @param simpleDocumentSet Configuración del sobre simple
     * @returns Promise con el ID único del sobre creado
     */
    async createSimpleDocumentSet(simpleDocumentSet: SimpleDocumentSet): Promise<string> {
        const response = await this.post<string>('/PSC/v40/DocumentSet/Simple', simpleDocumentSet);
        // La API devuelve el ID entre comillas, las removemos
        return response.replace(/"/g, '');
    }

    /**
     * Obtiene información completa de un sobre de documentos.
     * 
     * @param documentSetId ID único del sobre a consultar
     * @returns Promise con la información completa del sobre
     */
    async getDocumentSet(documentSetId: string): Promise<DocumentSetInfo> {
        return await this.get<DocumentSetInfo>(`/PSC/v40/DocumentSet/${documentSetId}`);
    }

    /**
     * Lista todos los sobres de documentos del usuario.
     * 
     * @returns Promise con la lista de información de sobres
     */
    async listDocumentSets(): Promise<DocumentSetInfo[]> {
        return await this.get<DocumentSetInfo[]>('/PSC/v40/History');
    }

    /**
     * Obtiene únicamente el estado numérico de un sobre.
     * 
     * @param documentSetId ID único del sobre
     * @returns Promise con el código numérico del estado
     */
    async getDocumentSetStatus(documentSetId: string): Promise<number> {
        return await this.get<number>(`/PSC/v40/DocumentSet/Status/${documentSetId}`);
    }

    /**
     * Obtiene la URL pública del sobre para acceso directo.
     * 
     * @param documentSetId ID único del sobre
     * @returns Promise con la URL pública del sobre
     */
    async getDocumentSetUrl(documentSetId: string): Promise<string> {
        return await this.get<string>(`/PSC/v40/DocumentSet/Url/${documentSetId}`);
    }

    /**
     * Cancela un sobre de documentos pendiente.
     * 
     * Solo se pueden cancelar sobres que estén en estado PENDING o CREATED.
     * 
     * @param documentSetId ID único del sobre a cancelar
     * @returns Promise que se resuelve cuando la operación se completa
     */
    async cancelDocumentSet(documentSetId: string): Promise<void> {
        await this.put<void>(`/PSC/v40/DocumentSet/Cancel/${documentSetId}`);
    }

    /**
     * Envía un recordatorio a los destinatarios pendientes.
     * 
     * @param documentSetId ID único del sobre
     * @returns Promise que se resuelve cuando la operación se completa
     */
    async sendReminder(documentSetId: string): Promise<void> {
        await this.put<void>(`/PSC/v40/DocumentSet/Resend/${documentSetId}`);
    }

    /**
     * Purga permanentemente un sobre completado.
     * 
     * **ATENCIÓN**: Esta operación es irreversible.
     * Solo se pueden purgar sobres en estado COMPLETED o CANCELED.
     * 
     * @param documentSetId ID único del sobre a purgar
     * @returns Promise que se resuelve cuando la operación se completa
     */
    async purgeDocumentSet(documentSetId: string): Promise<void> {
        await this.put<void>(`/PSC/v40/DocumentSet/Purge/${documentSetId}`);
    }

    /**
     * Descarga el sobre completo firmado como archivo ZIP.
     * 
     * @param documentSetId ID único del sobre
     * @returns Promise con el contenido del archivo ZIP como ArrayBuffer
     */
    async downloadSignedDocumentSet(documentSetId: string): Promise<ArrayBuffer> {
        return await this.downloadBytes(`/PSC/v40/DocumentSet/Download/${documentSetId}`);
    }
}