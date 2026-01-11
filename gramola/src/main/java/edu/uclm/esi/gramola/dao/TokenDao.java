package edu.uclm.esi.gramola.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import edu.uclm.esi.gramola.model.Token;

@Repository
public interface TokenDao extends JpaRepository<Token, String> {
    // No necesitamos métodos extra. Con los que hereda de JpaRepository nos sobra
    // para gestionar los tokens.
}
