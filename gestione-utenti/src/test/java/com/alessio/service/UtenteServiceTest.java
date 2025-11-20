package com.alessio.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.alessio.dto.request.UtenteRequestDTO;
import com.alessio.dto.response.UtenteResponseDTO;
import com.alessio.exception.UtenteNotFoundException;
import com.alessio.repository.UtenteRepository;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)//per i test utilizzo H2
public class UtenteServiceTest {

	@Autowired
	private UtenteRepository repository;
	
	@Autowired
	private UtenteService service;
	
	private UtenteRequestDTO buildUtente(String nome, String cognome, String codiceFiscale) {
		UtenteRequestDTO dto = new UtenteRequestDTO();
		dto.setNome(nome);
		dto.setCognome(cognome);
		dto.setCodiceFiscale(codiceFiscale);
		dto.setDataNascita(LocalDate.of(1980, 5, 10));
		return dto;
	}
	
	@BeforeEach
	public void setup() {
		repository.deleteAll();
	}
	
	@Test
	public void testCreate() {
		UtenteRequestDTO dto = buildUtente("Giulia", "Verdi", "VRDGLL90A01H501Z");
		UtenteResponseDTO response = service.create(dto);
		
		assertNotNull(response.getId());
		assertEquals("Giulia", response.getNome());
		assertEquals("Verdi", response.getCognome());
	}
	
	@Test
	public void testGetAll() {
	    service.create(buildUtente("Marco", "Rossi", "RSSMRC80A01F205X"));
	    service.create(buildUtente("Giulia", "Verdi", "VRDGLL90A01H502Z"));

	    Pageable pageable = PageRequest.of(0, 10);
	    Page<UtenteResponseDTO> page = service.getAll(pageable);

	    assertEquals(2, page.getContent().size());
	    assertEquals(0, page.getNumber());
	    assertEquals(10, page.getSize());
	}

	@Test
	public void testGetById() {
		UtenteResponseDTO created = service.create(buildUtente("Marco", "Rossi", "RSSMRC80A01F206X"));
		
		UtenteResponseDTO found = service.getById(created.getId());
		
		assertEquals(created.getId(), found.getId());
		assertEquals("Marco", found.getNome());
	}
	
	@Test
	public void testGetById_NotFound() {
		assertThrows(UtenteNotFoundException.class, () ->{
			service.getById(999L);
		});
	}
	
	@Test
	public void testUpdate() {
		UtenteResponseDTO created = service.create(buildUtente("Marco", "Rossi", "RSSMRC80A01F207X"));
		
		UtenteRequestDTO update = buildUtente("Marco", "Bianchi", "RSSMRC80A01F207X");
		
		UtenteResponseDTO updated = service.update(created.getId(), update);
		
		assertEquals("Marco", updated.getNome());
		assertEquals("Bianchi", updated.getCognome());
	}
	
	@Test
	public void testDelete() {
		UtenteResponseDTO created = service.create(buildUtente("Marco", "Rossi", "RSSMRC80A01F208X"));
		
		service.delete(created.getId());
		
		assertThrows(UtenteNotFoundException.class, () ->{
			service.getById(created.getId());
		});
	}
	
	@Test
	public void testDelete_NotFound() {
		assertThrows(UtenteNotFoundException.class, () ->{
			service.delete(999L);
		});
	}
	
	@Test
	public void testSearch_FullText() {
		 service.create(buildUtente("Marco", "Rossi", "RSSMRC80A01F29X"));
	     service.create(buildUtente("Marina", "Blu", "BLUMRN90A01H501Z"));
	     service.create(buildUtente("Luca", "Neri", "NLRLCA80A01F205X"));
	     
	     List<UtenteResponseDTO> result = service.search("mar");
	     
	     assertEquals(2, result.size());
	}
	
	@Test
	public void testSearchExact() {
		service.create(buildUtente("Luca", "Neri", "NLRLCA80A01F206X"));
		
		UtenteResponseDTO result = service.searchExact("NLRLCA80A01F206X");
		
		assertEquals("Luca", result.getNome());
	}
	
	@Test
	public void testSearchExact_NotFound() {
		assertThrows(UtenteNotFoundException.class, () ->{
			service.searchExact("NLXXXX80A01F205X");
		});
	}
}
