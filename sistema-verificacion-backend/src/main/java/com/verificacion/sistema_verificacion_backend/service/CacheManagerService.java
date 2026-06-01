package com.verificacion.sistema_verificacion_backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class CacheManagerService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * Guarda un valor en Redis asociado a una clave, con un tiempo de expiración (TTL)
     */
    public void guardarEnCache(String key, String value, long tiempoEnMinutos) {
        try {
            redisTemplate.opsForValue().set(key, value, tiempoEnMinutos, TimeUnit.MINUTES);
            System.out.println("-> [Redis Cloud] Datos guardados con éxito para la clave: " + key + " (TTL: " + tiempoEnMinutos + " min)");
        } catch (Exception e) {
            System.out.println("-> [Redis Cloud Error] No se pudo guardar en caché: " + e.getMessage());
        }
    }

    /**
     * Recupera un valor de Redis usando su clave
     */
    public String obtenerDeCache(String key) {
        try {
            String valor = redisTemplate.opsForValue().get(key);
            if (valor != null) {
                System.out.println("-> [Redis Cloud] ¡CACHE HIT! Datos recuperados al instante para la clave: " + key);
            } else {
                System.out.println("-> [Redis Cloud] ¡CACHE MISS! No existen datos para la clave: " + key);
            }
            return valor;
        } catch (Exception e) {
            System.out.println("-> [Redis Cloud Error] No se pudo leer de la caché: " + e.getMessage());
            return null;
        }
    }
}