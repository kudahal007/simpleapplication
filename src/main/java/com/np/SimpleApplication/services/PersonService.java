package com.np.SimpleApplication.services;

import com.np.SimpleApplication.dto.request.PersonRequestDto;
import com.np.SimpleApplication.dto.response.PersonResponseDto;
import com.np.SimpleApplication.exceptions.PersonNotFoundException;
import com.np.SimpleApplication.model.Person;
import com.np.SimpleApplication.repository.PersonRepository;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PersonService {
    private PersonRepository personRepository;
    private ModelMapper mapper;

    public PersonService(PersonRepository personRepository, ModelMapper mapper) {
        this.personRepository = personRepository;
        this.mapper = mapper;
    }

    public PersonResponseDto createPerson(PersonRequestDto personDto) {
        Person savedPerson = personRepository.save(toEntity(personDto));
        return toDto(savedPerson);
    }

    public List<PersonResponseDto> getPersons() {
        var person = personRepository.findAll();
        return person.stream().map(this::toDto).toList();
    }

    private PersonResponseDto toDto(Person person) {
        return mapper.map(person, PersonResponseDto.class);
    }

    private Person toEntity(PersonRequestDto personRequestDto) {
        return mapper.map(personRequestDto, Person.class);
    }

    public PersonResponseDto getPersonById(String id) {
        Optional<Person> personIndb = personRepository.findById(Long.parseLong(id));
        Person person = personIndb.orElseThrow(() -> new PersonNotFoundException("Person not found with id :  " + id));
        return mapper.map(person, PersonResponseDto.class);
    }

    @Transactional
    public PersonResponseDto updatePerson(String id, PersonRequestDto personRequestDto) {
        return personRepository.findById(Long.parseLong(id))
                .map(person -> {
                    person.setName(personRequestDto.name());
                    person.setAddress(personRequestDto.address());
                    person.setProfession(personRequestDto.profession());
                    person.setIncome(personRequestDto.income());
                    return mapper.map(person, PersonResponseDto.class);
                }).orElseThrow(() -> new PersonNotFoundException("Person not found with id: " + id));
    }
}
