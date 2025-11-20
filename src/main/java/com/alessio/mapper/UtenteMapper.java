package com.alessio.mapper;

import org.springframework.stereotype.Component;

import com.alessio.dto.request.UtenteRequestDTO;
import com.alessio.dto.response.UtenteResponseDTO;
import com.alessio.entity.Utente;

@Component
public class UtenteMapper {

	public UtenteResponseDTO toResponseDTO(Utente utente) {
		return new UtenteResponseDTO(
				utente.getId(),
				utente.getNome(),
				utente.getCognome(),
				utente.getCodiceFiscale(),
				utente.getDataNascita(),
				utente.getCreationDate(),
				utente.getLastModifyDate()
				);
	}
	
	public Utente toEntity(UtenteRequestDTO dto) {
		Utente u = new Utente();
		u.setNome(dto.getNome());
		u.setCognome(dto.getCognome());
		u.setCodiceFiscale(dto.getCodiceFiscale());
		u.setDataNascita(dto.getDataNascita());
		return u;
	}
}
