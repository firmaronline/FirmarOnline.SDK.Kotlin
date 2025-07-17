import { BaseService } from './base-service';
import { DocumentInfo } from '../types/models';
import { PscConfig } from '../config/psc-config';

/**
 * Servicio para gestión de documentos individuales dentro de sobres.
 * 
 * Este servicio proporciona operaciones específicas para documentos,
 * incluyendo consulta de información, descarga de versiones originales
 * y firmadas, así como acceso a evidencias y pistas de auditoría.
 */
export class DocumentService extends BaseService {
    
    constructor(config: PscConfig) {
        super(config);
    }

    /**
     * Obtiene información detallada de un documento específico.
     * 
     * @param documentSetId ID único del sobre que contiene el documento
     * @param documentId ID único del documento
     * @returns Promise con la información completa del documento
     */
    async getDocument(documentSetId: string, documentId: string): Promise<DocumentInfo> {
        return await this.get<DocumentInfo>(`/PSC/v40/DocumentSet/Document/${documentSetId}/${documentId}`);
    }

    /**
     * Obtiene información de todos los documentos de un sobre.
     * 
     * @param documentSetId ID único del sobre
     * @returns Promise con la lista de información de documentos
     */
    async getDocuments(documentSetId: string): Promise<DocumentInfo[]> {
        return await this.get<DocumentInfo[]>(`/PSC/v40/DocumentSet/Document/${documentSetId}`);
    }

    /**
     * Descarga la versión original de un documento.
     * 
     * Devuelve el documento tal como fue subido originalmente,
     * sin firmas ni modificaciones.
     * 
     * @param documentSetId ID único del sobre
     * @param documentId ID único del documento
     * @returns Promise con el contenido del documento original como ArrayBuffer
     */
    async downloadOriginalDocument(documentSetId: string, documentId: string): Promise<ArrayBuffer> {
        return await this.downloadBytes(`/PSC/v40/DocumentSet/Document/Original/${documentSetId}/${documentId}`);
    }

    /**
     * Descarga la versión firmada de un documento.
     * 
     * Devuelve el documento con todas las firmas aplicadas y
     * certificados embebidos. Solo disponible para sobres completados.
     * 
     * @param documentSetId ID único del sobre
     * @param documentId ID único del documento
     * @returns Promise con el contenido del documento firmado como ArrayBuffer
     */
    async downloadSignedDocument(documentSetId: string, documentId: string): Promise<ArrayBuffer> {
        return await this.downloadBytes(`/PSC/v40/DocumentSet/Document/Signed/${documentSetId}/${documentId}`);
    }

    /**
     * Descarga las evidencias criptográficas del sobre.
     * 
     * Las evidencias incluyen:
     * - Certificados digitales utilizados
     * - Timestamps criptográficos
     * - Hashes de documentos
     * - Metadatos de firma
     * 
     * @param documentSetId ID único del sobre
     * @returns Promise con el archivo ZIP de evidencias como ArrayBuffer
     */
    async downloadEvidences(documentSetId: string): Promise<ArrayBuffer> {
        return await this.downloadBytes(`/PSC/v40/DocumentSet/Evidences/${documentSetId}`);
    }

    /**
     * Descarga la pista de auditoría técnica del sobre.
     * 
     * La pista de auditoría contiene un registro detallado de todas
     * las acciones técnicas realizadas durante el proceso de firma.
     * 
     * @param documentSetId ID único del sobre
     * @returns Promise con la pista de auditoría en formato PDF como ArrayBuffer
     */
    async downloadAuditTrail(documentSetId: string): Promise<ArrayBuffer> {
        return await this.downloadBytes(`/PSC/v40/DocumentSet/AuditTrail/${documentSetId}`);
    }

    /**
     * Descarga la pista de auditoría legal del sobre.
     * 
     * La pista de auditoría legal es un documento con valor probatorio
     * que puede ser utilizado como evidencia en procesos judiciales.
     * 
     * @param documentSetId ID único del sobre
     * @returns Promise con la pista de auditoría legal en formato PDF como ArrayBuffer
     */
    async downloadLegalAuditTrail(documentSetId: string): Promise<ArrayBuffer> {
        return await this.downloadBytes(`/PSC/v40/DocumentSet/LegalAuditTrail/${documentSetId}`);
    }
}