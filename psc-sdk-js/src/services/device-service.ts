import { BaseService } from './base-service';
import { UserDevice } from '../types/models';
import { PscConfig } from '../config/psc-config';

/**
 * Servicio para gestión de dispositivos de firma digital.
 * 
 * Este servicio permite consultar y gestionar los dispositivos registrados
 * para firma digital con certificados, incluyendo tarjetas inteligentes,
 * tokens USB y certificados en la nube.
 */
export class DeviceService extends BaseService {
    
    constructor(config: PscConfig) {
        super(config);
    }

    /**
     * Lista todos los dispositivos de firma registrados para el usuario.
     * 
     * Devuelve información de todos los dispositivos disponibles para
     * realizar firmas digitales, incluyendo:
     * - Tarjetas inteligentes
     * - Tokens USB
     * - Certificados en la nube
     * - HSMs (Hardware Security Modules)
     * 
     * @returns Promise con la lista de dispositivos registrados
     */
    async listUserDevices(): Promise<UserDevice[]> {
        return await this.get<UserDevice[]>('/PSC/v40/Device');
    }

    /**
     * Obtiene información detallada de un dispositivo específico.
     * 
     * Devuelve información completa de un dispositivo, incluyendo
     * certificados disponibles y su estado actual.
     * 
     * @param deviceId ID único del dispositivo
     * @returns Promise con la información detallada del dispositivo
     */
    async getDevice(deviceId: string): Promise<UserDevice> {
        return await this.get<UserDevice>(`/PSC/v40/Device/${deviceId}`);
    }
}