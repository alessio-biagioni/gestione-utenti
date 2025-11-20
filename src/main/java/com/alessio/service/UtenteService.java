package com.alessio.service;


import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.alessio.dto.request.UtenteRequestDTO;
import com.alessio.dto.response.UtenteResponseDTO;

public interface UtenteService {
	
	UtenteResponseDTO create(UtenteRequestDTO dto);
	
	Page<UtenteResponseDTO> getAll(Pageable pageable);
	
	UtenteResponseDTO getById(Long id);
	
	UtenteResponseDTO update(Long id, UtenteRequestDTO dto);
	
	void delete(Long id);
	
	List<UtenteResponseDTO> search(String query);
	
	UtenteResponseDTO searchExact(String codiceFiscale);

	List<UtenteResponseDTO> fulltextSearch(String query);
}
