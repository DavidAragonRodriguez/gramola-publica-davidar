package edu.uclm.esi.gramola.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import edu.uclm.esi.gramola.model.StripeTransaction;

@Repository
public interface StripeTransactionDao extends JpaRepository<StripeTransaction, String> {
    // No necesitamos métodos extra. Con los que hereda de JpaRepository (save,
    // findOne) nos sobra para guardar el log de los pagos.
}
