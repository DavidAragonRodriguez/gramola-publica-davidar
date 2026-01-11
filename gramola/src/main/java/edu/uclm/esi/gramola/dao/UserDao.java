package edu.uclm.esi.gramola.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import edu.uclm.esi.gramola.model.User;

/**
 * DAO para gestionar los Usuarios.
 * Extiende de JpaRepository, lo que nos proporciona métodos como save(),
 * delete(), findById(), etc.
 * <User, String> significa: Gestiona la entidad 'User' y su clave primaria es
 * 'String' (el email).
 */
@Repository
public interface UserDao extends JpaRepository<User, String> {

    // Spring crea automáticamente: SELECT * FROM user WHERE email = ? AND pwd = ?
    // Se usa para el Login clásico.
    User findByEmailAndPwd(String email, String pwd);

    // Busca un usuario por su cookie de sesión propia (si la usáramos).
    User findByGramolaCookie(String gramolaCookie);

    // Busca usuario por el ID de cliente de Spotify (útil para identificar al bar).
    User findByClientId(String clientId);

    // --- CONSULTA PERSONALIZADA ---
    // Aquí buscamos al usuario dueño de un token de creación específico.
    // value = La sentencia SQL tal cual se ejecutaría en MySQL.
    @Query(value = "SELECT * FROM User WHERE creation_token_id = :userToken", nativeQuery = true)
    User findByCreationToken(@Param("userToken") String userToken);
}
