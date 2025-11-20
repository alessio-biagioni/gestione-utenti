package com.alessio.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UtenteRequestDTO {

	@NotBlank(message = "Il nome non può essere vuoto")
	private String nome;
	
	@NotBlank(message = "Il cognome non può essere vuoto")
	private String cognome;
	
	@NotBlank(message = "Il codice fiscale non può essere vuoto")
	@Size(min = 16, max = 16, message = "Il codice fiscale deve essere lungo 16 caratteri")
	private String codiceFiscale;
	
	@NotNull(message = "Data di nascita obbligatoria")
	@Past(message = "La data di nascita deve essere nel passato")
	private LocalDate dataNascita;
}
