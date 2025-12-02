package com.example.demo.services;


import com.example.demo.dtos.PersonDTO;
import com.example.demo.dtos.PersonDetailsDTO;
import com.example.demo.dtos.builders.PersonBuilder;
import com.example.demo.entities.Person;
import com.example.demo.repositories.PersonRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PersonService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PersonService.class);
    private final PersonRepository personRepository;
    private final UserSyncPublisher userSyncPublisher;
    private final WebClient authWebClient;
    
    @Autowired
    public PersonService(PersonRepository personRepository, UserSyncPublisher userSyncPublisher, WebClient authWebClient) {
        this.personRepository = personRepository;
        this.userSyncPublisher = userSyncPublisher;
        this.authWebClient = authWebClient;
    }

    public List<PersonDTO> findPersons() {
        List<Person> personList = personRepository.findAll();
        return personList.stream()
                .map(PersonBuilder::toPersonDTO)
                .collect(Collectors.toList());
    }

    public PersonDetailsDTO findPersonById(UUID id) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> {
                    LOGGER.error("Person with id {} was not found in db", id);
                    return new NoSuchElementException(Person.class.getSimpleName() + " with id: " + id);
                });
        return PersonBuilder.toPersonDetailsDTO(person);
    }


    public UUID insert(PersonDetailsDTO personDTO) {
        Person person = PersonBuilder.toEntity(personDTO);

        if (personDTO.getId() != null) {
            person.setId(personDTO.getId());
        }

        person = personRepository.save(person);
        LOGGER.debug("Person with id {} was inserted in db", person.getId());
        
        com.example.demo.dto.UserSyncMessage syncMessage = new com.example.demo.dto.UserSyncMessage(
            person.getId(),
            person.getName(),
            null,
            "USER_CREATED"
        );
        userSyncPublisher.publishUserCreated(syncMessage);
        
        return person.getId();
    }
    public PersonDetailsDTO update(UUID id, PersonDetailsDTO personDetailsDTO){
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(Person.class.getSimpleName() + " with id: " + id));
        person.setName(personDetailsDTO.getName());
        person.setAddress(personDetailsDTO.getAddress());
        person.setAge(personDetailsDTO.getAge());

        Person updatedPerson = personRepository.save(person);
        LOGGER.debug("Person with id {} was updated", id);
        return PersonBuilder.toPersonDetailsDTO(updatedPerson);
    }
    @Transactional
    public void delete(UUID id) {
        if (!personRepository.existsById(id)) {
            throw new NoSuchElementException(Person.class.getSimpleName() + " with id: " + id);
        }
        
        try {
            authWebClient.delete()
                    .uri("/auth/internal/user/{userId}", id)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            LOGGER.debug("UserCredentials deleted from AuthService for user {}", id);
        } catch (Exception e) {
            LOGGER.error("Error deleting UserCredentials from AuthService: {}", e.getMessage());
        }
        
        com.example.demo.dto.UserSyncMessage syncMessage = new com.example.demo.dto.UserSyncMessage(
            id,
            null,
            null,
            "USER_DELETED"
        );
        userSyncPublisher.publishUserDeleted(syncMessage);
        LOGGER.debug("Published user deletion message for user {}", id);

        personRepository.deleteById(id);
        LOGGER.debug("Person with id {} was deleted", id);
    }
    public PersonDetailsDTO partialUpdate(UUID id, PersonDetailsDTO personDetailsDTO) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(Person.class.getSimpleName() + " with id: " + id));
        if (personDetailsDTO.getName() != null) {
            person.setName(personDetailsDTO.getName());
        }
        if (personDetailsDTO.getAddress() != null) {
            person.setAddress(personDetailsDTO.getAddress());
        }
        if (personDetailsDTO.getAge() != null) {
            person.setAge(personDetailsDTO.getAge());
        }

        Person updatedPerson = personRepository.save(person);
        LOGGER.debug("Person with id {} was partially updated", id);
        return PersonBuilder.toPersonDetailsDTO(updatedPerson);
    }

}
