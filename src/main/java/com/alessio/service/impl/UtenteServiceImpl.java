package com.alessio.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.alessio.dto.request.UtenteRequestDTO;
import com.alessio.dto.response.UtenteResponseDTO;
import com.alessio.entity.Utente;
import com.alessio.exception.UtenteNotFoundException;
import com.alessio.mapper.UtenteMapper;
import com.alessio.repository.UtenteRepository;
import com.alessio.service.UtenteService;

@Service
public class UtenteServiceImpl implements UtenteService{
	
	private final UtenteRepository repository;
	private final UtenteMapper mapper;

	public UtenteServiceImpl(UtenteRepository repository, UtenteMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}
	
	@Override
	public UtenteResponseDTO create(UtenteRequestDTO dto) {
		Utente entity  = mapper.toEntity(dto);
		Utente salvato = repository.save(entity);
		return mapper.toResponseDTO(salvato);
	}

	@Override
	public Page<UtenteResponseDTO> getAll(Pageable pageable) {
		return repository.findAll(pageable)
				.map(mapper::toResponseDTO);
	}

	@Override
	public UtenteResponseDTO getById(Long id) {
		Utente utente = repository.findById(id)
				                  .orElseThrow(()-> new UtenteNotFoundException("Utente non trovato"));
		return mapper.toResponseDTO(utente);
	}

	@Override
	public UtenteResponseDTO update(Long id, UtenteRequestDTO dto) {
		Utente utente = repository.findById(id)
								  .orElseThrow(() -> new UtenteNotFoundException("Utente non trovato"));
		utente.setNome(dto.getNome());
		utente.setCognome(dto.getCognome());
		utente.setCodiceFiscale(dto.getCodiceFiscale());
		utente.setDataNascita(dto.getDataNascita());
		
	    Utente aggiornato = repository.save(utente);
	    
	    return mapper.toResponseDTO(aggiornato);
	}

	@Override
	public void delete(Long id) {
		if(!repository.existsById(id)) {
			throw new UtenteNotFoundException("Utente non trovato");
		}
		else {
			repository.deleteById(id);
		}
	}

	@Override
	public List<UtenteResponseDTO> search(String query) {
		if(query == null || query.isBlank()) {
			return repository.findAll()
							 .stream()
							 .map(mapper::toResponseDTO)
							 .toList();
		}
		return repository.findAll()
						 .stream()
						 .filter(u ->
					 			 u.getNome().toLowerCase().contains(query.toLowerCase()) ||
								 u.getCognome().toLowerCase().contains(query.toLowerCase()) ||
								 u.getCodiceFiscale().toLowerCase().contains(query.toLowerCase())
				) 
				.map(mapper::toResponseDTO)
				.toList();
	}

	@Override
	public UtenteResponseDTO searchExact(String codiceFiscale) {
		
		Utente utente = repository.findByCodiceFiscale(codiceFiscale)
				                  .orElseThrow(() -> new UtenteNotFoundException("Nessun utente trovato con quel codice fiscale"));
		
		return mapper.toResponseDTO(utente);
	}
	
	@Override
	public List<UtenteResponseDTO> fulltextSearch(String query) {
	    if (query == null || query.isBlank())
	        return repository.findAll()
	                         .stream()
	                         .map(mapper::toResponseDTO)
	                         .toList();

	    String[] terms = query.toLowerCase().split("\\s+");

	    return repository.findAll()
	            .stream()
	            .filter(u -> matchesFulltext(u, terms))
	            .map(mapper::toResponseDTO)
	            .toList();
	}

	private boolean matchesFulltext(Utente u, String[] terms) {
	    for (String t : terms) {
	        if (u.getNome().toLowerCase().contains(t) ||
	            u.getCognome().toLowerCase().contains(t) ||
	            u.getCodiceFiscale().toLowerCase().contains(t)) {
	            return true;
	        }
	    }
	    return false;
	}


}
