/**
 * Tipo de acción que debe realizar el destinatario
 */
export enum RecipientActionType {
    CERTIFIED_NOTIFICATION = 10,
    ACCEPTANCE = 20,
    ACCEPTANCE_SIGNATURE = 21,
    BIO_SIGNATURE = 30,
    OTP_SIGNATURE = 40,
    OTP_WHATSAPP_SIGNATURE = 41,
    BIO_OTP_SIGNATURE = 50,
    BIO_OTP_WHATSAPP_SIGNATURE = 51,
    CRYPTO_API_SIGNATURE = 60,
    PKCS8_SIGNATURE = 62
}

/**
 * Tipo de autenticación del destinatario
 */
export enum RecipientAuthenticationType {
    NONE = 0,
    BASIC = 10,
    ACCESS_CODE = 20,
    MRZ_OCR = 30,
    MRZ = 31,
    OTP = 40,
    OTP_WHATSAPP = 41
}

/**
 * Estado de un sobre de documentos
 */
export enum DocumentSetStatusCode {
    NONE = 0,
    CREATED = 1,
    PENDING = 2,
    COMPLETED = 3,
    CANCELED = 4,
    EXPIRED = 5
}

/**
 * Estado de una acción de destinatario
 */
export enum RecipientActionStatusCode {
    NONE = 0,
    CREATED = 1,
    PENDING = 2,
    COMPLETED = 3,
    CANCELED = 4,
    EXPIRED = 5,
    FAILED = 6
}

/**
 * Tipo de rotación para widgets
 */
export enum RotationType {
    NONE = 0,
    ROTATE_90 = 90,
    ROTATE_180 = 180,
    ROTATE_270 = 270
}

/**
 * Método de envío
 */
export enum SendMethod {
    EMAIL = 1,
    SMS = 2,
    WHATSAPP = 3
}