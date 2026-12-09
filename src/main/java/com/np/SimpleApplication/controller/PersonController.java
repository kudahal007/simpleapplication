package com.np.SimpleApplication.controller;

import com.np.SimpleApplication.dto.request.PersonRequestDto;
import com.np.SimpleApplication.dto.response.PersonResponseDto;
import com.np.SimpleApplication.services.PersonService;
import com.np.SimpleApplication.validation.Create;
import com.np.SimpleApplication.validation.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("api/person")
public class PersonController {
    private PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    @GetMapping
    public ResponseEntity<List<PersonResponseDto>> getPersons() {
        return ResponseEntity.ok(
                personService.getPersons()
        );
    }

    @PostMapping
    public ResponseEntity<PersonResponseDto> createPerson(@Validated(Create.class) @RequestBody PersonRequestDto personRequestDto) {
        PersonResponseDto savedPerson = personService.createPerson(personRequestDto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(savedPerson.getId())
                .toUri();

        return ResponseEntity.created(location).body(savedPerson);
    }
    @GetMapping("{id}")
    public ResponseEntity<PersonResponseDto> getPerson(@PathVariable String id){
        return ResponseEntity.ok(personService.getPersonById(id));
    }
    @PutMapping("{id}")
    public ResponseEntity<PersonResponseDto> updatePerson(@PathVariable String id,@Validated(Update.class) @RequestBody PersonRequestDto personRequestDto){

        return ResponseEntity.ok(personService.updatePerson(id,personRequestDto));
    }
}
