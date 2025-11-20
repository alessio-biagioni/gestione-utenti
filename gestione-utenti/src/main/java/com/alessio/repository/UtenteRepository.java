package com.alessio.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alessio.entity.Utente;

public interface UtenteRepository extends JpaRepository<Utente, Long>{

	Optional<Utente> findByCodiceFiscale(String codiceFiscale);
}
