package com.alessio.controller;


import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alessio.dto.request.UtenteRequestDTO;
import com.alessio.dto.response.UtenteResponseDTO;
import com.alessio.service.UtenteService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/utenti")
public class UtenteController {

	private final UtenteService service;
	
	public UtenteController(UtenteService service) {
		this.service = service;
	}
	
	@GetMapping
	public Page<UtenteResponseDTO> getAll(Pageable pageable){
		return service.getAll(pageable);
	}
	
	@GetMapping("/{id}")
	public UtenteResponseDTO getById(@PathVariable Long id) {
		return service.getById(id);
	}
	
	@PostMapping
	public UtenteResponseDTO create(@Valid @RequestBody UtenteRequestDTO dto) {
		return service.create(dto);
	}
	
	@PutMapping("/{id}")
	public UtenteResponseDTO update(@PathVariable Long id, @Valid @RequestBody UtenteRequestDTO dto) {
		return service.update(id, dto);
	}
	
	@DeleteMapping("/{id}")
	public void delete(@PathVariable Long id) {
		service.delete(id);
	}
	
	@GetMapping("/search")
	public List<UtenteResponseDTO> search(@RequestParam String query){
		return service.search(query);
	}
	
	@GetMapping("/searchExact")
	public UtenteResponseDTO searchExact(@RequestParam String codiceFiscale) {
		return service.searchExact(codiceFiscale);
	}

	@GetMapping("/fulltext")
	public List<UtenteResponseDTO> fulltext(@RequestParam String query) {
	    return service.fulltextSearch(query);
	}

}
