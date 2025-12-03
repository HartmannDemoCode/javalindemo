package dk.cphbusiness.service;

import dk.cphbusiness.dtos.PersonDTO;
import dk.cphbusiness.persistence.model.Person;

public class PersonMapper {
    // map Person to PersonDTO

    public static Person toEntity(PersonDTO personDTO) {
        Person person = Person.builder()
                .firstName(personDTO.getFirstName())
                .lastName(personDTO.getLastName())
                .email(personDTO.getEmail())
                .birthDate(personDTO.getBirthDate())
                .build();
        if(personDTO.getId() !=null)
            person.setId(personDTO.getId());
        return person;
    }

    public static PersonDTO fromEntity(Person person) {
        return new PersonDTO(person);
    }
}
