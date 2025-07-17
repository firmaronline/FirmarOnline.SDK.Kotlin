/**
 * Excepción base para errores del SDK PSC
 */
export class PscException extends Error {
    constructor(message: string, public readonly cause?: Error) {
        super(message);
        this.name = 'PscException';
        
        // Mantener el stack trace
        if (Error.captureStackTrace) {
            Error.captureStackTrace(this, PscException);
        }
    }
}

/**
 * Excepción para errores de la API
 */
export class PscApiException extends PscException {
    constructor(
        message: string,
        public readonly statusCode: number,
        public readonly errorBody?: string,
        cause?: Error
    ) {
        super(message, cause);
        this.name = 'PscApiException';
    }
}

/**
 * Excepción para errores de red
 */
export class PscNetworkException extends PscException {
    constructor(message: string, cause?: Error) {
        super(message, cause);
        this.name = 'PscNetworkException';
    }
}

/**
 * Excepción para errores de configuración
 */
export class PscConfigurationException extends PscException {
    constructor(message: string, cause?: Error) {
        super(message, cause);
        this.name = 'PscConfigurationException';
    }
}

/**
 * Excepción para errores de serialización
 */
export class PscSerializationException extends PscException {
    constructor(message: string, cause?: Error) {
        super(message, cause);
        this.name = 'PscSerializationException';
    }
}