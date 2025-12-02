package com.example.demo.controllers;

import com.example.demo.dtos.PersonDTO;
import com.example.demo.dtos.PersonDetailsDTO;
import com.example.demo.dtos.UserProfileDTO;
import com.example.demo.services.PersonService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/people")
@Validated
@Tag(name = "Gestionarea Persoanelor (People)", description = "Endpoint-uri pentru administrarea datelor utilizatorilor în sistem.")
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    @Operation(summary = "Listează toate persoanele",
            description = "Returnează o listă de DTO-uri pentru toate persoanele. Necesită rolul ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de persoane returnată cu succes."),
            @ApiResponse(responseCode = "403", description = "Acces interzis (nu este ADMIN).")
    })
    public ResponseEntity<List<PersonDTO>> getPeople() {
        return ResponseEntity.ok(personService.findPersons());
    }

    @PostMapping
    @Operation(summary = "Adaugă o persoană nouă",
            description = "Creează o nouă persoană. Nu necesită autentificare.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Persoană creată cu succes."),
            @ApiResponse(responseCode = "400", description = "Cerere invalidă (eroare de validare).")
    })
    public ResponseEntity<Void> create(@Valid @RequestBody PersonDetailsDTO person) {
        UUID id = personService.insert(person);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();

        return ResponseEntity.created(location).build(); // 201 + Location header
    }
    @PostMapping("/from-auth")
    @Operation(summary = "Creează persoană din serviciul de autentificare",
            description = "Endpoint intern, apelat de serviciul de autentificare (Auth Service) pentru a crea o înregistrare de 'Persoană' după un 'Register' reușit. Nu necesită autentificare (asumat).")
    @ApiResponse(responseCode = "201", description = "Persoana creată cu succes.")
    public ResponseEntity<Void> createFromAuth(@RequestBody UserProfileDTO userProfileDTO) {
        PersonDetailsDTO person = new PersonDetailsDTO();
        System.out.println("HERE!!!!!!");
        person.setId(userProfileDTO.id());
        person.setName(userProfileDTO.name());
        person.setAddress(userProfileDTO.address());
        person.setAge(userProfileDTO.age());
        UUID id = personService.insert(person);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();

        return ResponseEntity.created(location).build(); // 201 + Location header
    }

    @GetMapping("/internal/{id}")
    @Operation(summary = "Obține persoana (intern)",
            description = "Endpoint intern pentru a obține detalii complete despre o persoană. Utilizat de alte microservicii.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Detalii persoană returnate."),
            @ApiResponse(responseCode = "404", description = "Persoana nu a fost găsită.")
    })
    public ResponseEntity<PersonDetailsDTO> getPersonInternal(@PathVariable UUID id) {
        System.out.println("Reached /people/internal/{id} with ID: " + id); // <-- ADĂUGAȚI ACEASTĂ LINIE
        PersonDetailsDTO person = personService.findPersonById(id);
        return ResponseEntity.ok(person);
    }
    @GetMapping("/{id}")
    @Operation(summary = "Obține persoana (public)",
            description = "Obține detalii complete despre o persoană (utilizare generală).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Detalii persoană returnate."),
            @ApiResponse(responseCode = "404", description = "Persoana nu a fost găsită.")
    })
    public ResponseEntity<PersonDetailsDTO> getPerson(@PathVariable UUID id) {
        return ResponseEntity.ok(personService.findPersonById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    @Operation(summary = "Actualizare completă (Full Update) a unei persoane",
            description = "Înlocuiește complet datele unei persoane existente. Necesită rolul ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Persoană actualizată cu succes."),
            @ApiResponse(responseCode = "403", description = "Acces interzis (nu este ADMIN)."),
            @ApiResponse(responseCode = "404", description = "Persoana nu a fost găsită.")
    })
    public ResponseEntity<PersonDetailsDTO> updatePerson(
            @PathVariable UUID id,
            @Valid @RequestBody PersonDetailsDTO personDTO) {
        PersonDetailsDTO updated = personService.update(id, personDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Șterge o persoană",
            description = "Șterge definitiv o persoană pe baza ID-ului. Necesită rolul ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Persoană ștearsă cu succes (No Content)."),
            @ApiResponse(responseCode = "403", description = "Acces interzis (nu este ADMIN)."),
            @ApiResponse(responseCode = "404", description = "Persoana nu a fost găsită.")
    })
    public ResponseEntity<Void> deletePerson(@PathVariable UUID id) {
        personService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    @Operation(summary = "Actualizare parțială (Partial Update) a unei persoane",
            description = "Actualizează doar câmpurile specificate în body-ul cererii. Necesită rolul ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Persoană actualizată parțial."),
            @ApiResponse(responseCode = "403", description = "Acces interzis (nu este ADMIN)."),
            @ApiResponse(responseCode = "404", description = "Persoana nu a fost găsită.")
    })
    public ResponseEntity<PersonDetailsDTO> patchUpdatePerson(
            @PathVariable UUID id,
            @RequestBody PersonDetailsDTO personDTO) {
        PersonDetailsDTO updated = personService.partialUpdate(id, personDTO);
        return ResponseEntity.ok(updated);
    }

}
