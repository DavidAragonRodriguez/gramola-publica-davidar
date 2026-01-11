package edu.uclm.esi.gramola.dao;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import edu.uclm.esi.gramola.model.Configuracion;

@Repository
public interface ConfiguracionDao extends JpaRepository<Configuracion, Integer> {

    // Busca una configuración por su nombre clave (ej: "url_frontend").
    // Devuelve un 'Optional' para obligarnos a comprobar si existe antes de usarla,
    // evitando el NullPointerException.
    Optional<Configuracion> findByClave(String clave);
}
