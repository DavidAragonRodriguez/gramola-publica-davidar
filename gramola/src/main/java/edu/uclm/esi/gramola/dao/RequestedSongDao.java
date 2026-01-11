package edu.uclm.esi.gramola.dao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import edu.uclm.esi.gramola.model.RequestedSong;
import edu.uclm.esi.gramola.model.User;

@Repository
public interface RequestedSongDao extends JpaRepository<RequestedSong, String> {

    // Esto es la cola de música pendiente de reproducir:
    // "Dame las canciones de ESTE bar, que NO hayan sonado todavía, ordenadas por
    // FECHA (las antiguas primero)". Es un FIFO (First In, First Out).
    List<RequestedSong> findByBarAndPlayedFalseOrderByDateAsc(User bar);

    // Comprobación de duplicados:
    // "¿Existe ya esta canción (uri) en la lista de espera de este bar?"
    // Lo usamos para avisar al usuario si intenta pagar por una canción que ya está
    // en cola.
    RequestedSong findFirstByBarAndUriAndPlayedFalse(User bar, String uri);

    // Método de utilidad usado para detectar canciones "zombies":
    // Busca canciones no reproducidas anteriores a una fecha concreta.
    List<RequestedSong> findByBarAndPlayedFalseAndDateLessThan(User bar, long date);
}
