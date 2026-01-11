package edu.uclm.esi.gramola.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * Clase de utilidad para gestionar la seguridad de las contraseñas.
 * IMPORTANTE: Nunca guardamos las contraseñas en texto plano en la base de
 * datos.
 * Siempre guardamos su "huella digital" (hash) usando un algoritmo matemático
 * (SHA-256).
 */
public class PasswordUtils {

    /**
     * Encripta una contraseña usando el algoritmo SHA-256.
     * Este proceso es unidireccional: del hash no se puede volver a sacar la
     * contraseña original.
     * 
     * @param pwd La contraseña tal cual la escribe el usuario (ej: "1234").
     * @return La cadena encriptada (hash) en formato Base64 lista para guardar en
     *         la BD.
     */
    public static String encryptPassword(String pwd) {
        try {
            // 1. Instanciamos el algoritmo SHA-256.
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // 2. Convertimos el String a bytes y calculamos el hash.
            byte[] hash = digest.digest(pwd.getBytes(StandardCharsets.UTF_8));

            // 3. Convertimos los bytes resultantes (que son ilegibles) a una cadena de
            // texto usando codificación Base64, para que se pueda guardar bien en MySQL.
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception ex) {
            // Si falla el algoritmo de seguridad, detenemos todo porque es crítico.
            throw new RuntimeException("Error crítico encriptando password", ex);
        }
    }

    /**
     * Verifica si una contraseña introducida coincide con la guardada en la base de
     * datos.
     * * Como no podemos "desencriptar" la de la base de datos, lo que hacemos es:
     * 1. Encriptar la contraseña que acaba de escribir el usuario.
     * 2. Comparar si el resultado es idéntico al que tenemos guardado.
     * * @param pwdPlana La contraseña que el usuario escribe en el Login.
     * 
     * @param pwdEncriptada La contraseña (hash) que recuperamos de la BD.
     * @return true si coinciden, false si no.
     */
    public static boolean verifyPassword(String pwdPlana, String pwdEncriptada) {
        String nuevaEncriptacion = encryptPassword(pwdPlana);
        // Comparamos cadenas (Strings). Si son iguales, la contraseña es correcta.
        return nuevaEncriptacion.equals(pwdEncriptada);
    }
}
