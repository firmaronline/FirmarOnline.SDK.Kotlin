import { 
    RecipientActionType, 
    RecipientAuthenticationType, 
    DocumentSetStatusCode,
    RecipientActionStatusCode,
    RotationType 
} from './enums';

/**
 * Contenido de un documento
 */
export interface DocumentContent {
    name: string;
    b64PDFContent: string;
}

/**
 * Línea de texto para widgets
 */
export interface TextLine {
    fontSize: number;
    text: string;
}

/**
 * Widget de firma
 */
export interface Widget {
    b64Image?: string;
    customText?: TextLine[];
    rotation?: RotationType;
    width?: number;
    height?: number;
    page?: number;
    x?: number;
    y?: number;
}

/**
 * Código de acceso del destinatario
 */
export interface RecipientAccessCode {
    challenge?: string;
    response?: string;
    format?: string;
}

/**
 * Definición de anexo del destinatario
 */
export interface RecipientDefinitionAttachment {
    description: string;
    required: boolean;
}

/**
 * Destinatario para documento único
 */
export interface SingleDocumentRecipient {
    name: string;
    email?: string;
    cardId?: string;
    phoneNumber?: string;
    deviceId?: string;
    accessCode?: RecipientAccessCode;
    attachments?: RecipientDefinitionAttachment[];
    authType: RecipientAuthenticationType;
    actionType: RecipientActionType;
    widget?: Widget;
}

/**
 * Firma corporativa
 */
export interface CorporateSignature {
    certificateId?: string;
    reason?: string;
    location?: string;
    contact?: string;
}

/**
 * Sobre de documentos simple
 */
export interface SimpleDocumentSet {
    documentSetName: string;
    description?: string;
    reference?: string;
    teamId?: string;
    senderName?: string;
    senderMail: string;
    expirationDaysTimeout?: number;
    ltv: boolean;
    corporateSignature?: CorporateSignature;
    document: DocumentContent;
    recipient: SingleDocumentRecipient;
}

/**
 * Información de un documento
 */
export interface DocumentInfo {
    documentId: string;
    name: string;
    pages?: number;
    status?: string;
}

/**
 * Información de una acción de destinatario
 */
export interface RecipientActionInfo {
    actionType: RecipientActionType;
    actionStatus: RecipientActionStatusCode;
    completedDate?: string;
}

/**
 * Información de un destinatario
 */
export interface RecipientInfo {
    name: string;
    email?: string;
    recipientActions?: RecipientActionInfo[];
}

/**
 * Información de un sobre de documentos
 */
export interface DocumentSetInfo {
    documentSetId: string;
    documentSetName: string;
    description?: string;
    reference?: string;
    status?: string;
    statusCode: DocumentSetStatusCode;
    creationDate: string;
    expirationDate?: string;
    senderName?: string;
    senderMail?: string;
    recipients?: RecipientInfo[];
    documents?: DocumentInfo[];
}

/**
 * Dispositivo de usuario
 */
export interface UserDevice {
    deviceId: string;
    alias: string;
    isActive: boolean;
}