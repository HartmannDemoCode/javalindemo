package dk.cphbusiness.persistence.daos;


import com.fasterxml.jackson.databind.ObjectMapper;
import dk.cphbusiness.dtos.AddressDTO;
import dk.cphbusiness.dtos.HobbyDTO;
import dk.cphbusiness.dtos.PersonDTO;
import dk.cphbusiness.dtos.PhoneDTO;
import dk.cphbusiness.exceptions.EntityNotFoundException;
import dk.cphbusiness.persistence.model.*;
import dk.cphbusiness.service.PersonMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Purpose: This class is a specific DAO (Data Access Object) that can be used to perform CRUD operations on the Person entity plus some extra queries.
 * @param <T> The entity class that the DAO should be used for.
 * Author: Thomas Hartmann
 */
public class PersonDAO implements IDAO<PersonDTO> {

    EntityManagerFactory emf;
    PersonMapper personMapper = new PersonMapper();
    public PersonDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public PersonDTO findById(Object id) throws EntityNotFoundException {
        try(EntityManager em = emf.createEntityManager()) {
            Person person = em.find(Person.class, id);
            if (person == null) {
                throw new EntityNotFoundException("Unknown entity with id: " + id);
            }
            return new PersonDTO(person);
        }
    }

    @Override
    public Set<PersonDTO> getAll() {
        try(EntityManager em = emf.createEntityManager()) {
            List<Person> persons = em.createQuery("SELECT p FROM Person p", Person.class).getResultList();
            return PersonDTO.getEntities(new HashSet<>(persons));
        }
    }


    @Override
public PersonDTO create(PersonDTO person) {
    try(EntityManager em = emf.createEntityManager()) {
        Person entity = PersonMapper.toEntity(person);
        em.getTransaction().begin();
        em.persist(entity);
        em.getTransaction().commit();
        return PersonMapper.fromEntity(entity);
    }
}

@Override
public PersonDTO update(PersonDTO person) throws EntityNotFoundException {
    try(EntityManager em = emf.createEntityManager()) {
        Person found = em.find(Person.class, person.getId());
        if (found == null) {
            throw new EntityNotFoundException("Unknown entity with id: " + person.getId());
        }
        em.getTransaction().begin();
        em.merge(personMapper.toEntity(person));
        em.getTransaction().commit();
        return person;
    }
}

@Override
public void delete(PersonDTO entity) {

}
    public Set<Phone> getPhoneNumbers(int id) {
        try (EntityManager entityManager = emf.createEntityManager()) {
            entityManager.getTransaction().begin();
            Person person = entityManager.find(Person.class, id);
            entityManager.getTransaction().commit();
            return person.getPhones();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    public List<Person> getAllByZip(Integer zip) {
        try (EntityManager entityManager = emf.createEntityManager()) {
            entityManager.getTransaction().begin();
            List<Person> persons = entityManager.createQuery("SELECT p FROM Person p LEFT JOIN p.address address WHERE address IS NOT NULL OR address.zip.zip = :zip", Person.class)
                    .setParameter("zip", zip)
                    .getResultList();
            entityManager.getTransaction().commit();
            return persons;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    public Person getByPhone(String number) {
        try (EntityManager entityManager = emf.createEntityManager()) {
            entityManager.getTransaction().begin();
            Person person = entityManager.createQuery("SELECT p FROM Person p JOIN p.phones ph WHERE ph.number = :number", Person.class)
                    .setParameter("number", number)
                    .getSingleResult();
            entityManager.getTransaction().commit();
            return person;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    public List<Person> getAllByHobby(Hobby hobby) {
        try (EntityManager entityManager = emf.createEntityManager()) {
            entityManager.getTransaction().begin();
            List<Person> persons = entityManager.createQuery("SELECT DISTINCT p FROM Person p JOIN p.hobbies ph WHERE ph.hobby = :hobby", Person.class)
                    .setParameter("hobby", hobby)
                    .getResultList();
            entityManager.getTransaction().commit();
            return persons;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    public Person getPersonByEmail(String mail) {
        try (EntityManager entityManager = emf.createEntityManager()) {
            entityManager.getTransaction().begin();
            Person person = entityManager.createQuery("SELECT p FROM Person p WHERE p.email = :mail", Person.class)
                    .setParameter("mail", mail)
                    .getSingleResult();
            entityManager.getTransaction().commit();
            return person;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }
    public AddressDTO getAddressById(Long id) {
        try (EntityManager entityManager = emf.createEntityManager()) {
            Address address = entityManager.find(Address.class, id);
            return new AddressDTO(address);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }
    public PhoneDTO getPhoneById(Long id) {
        try (EntityManager entityManager = emf.createEntityManager()) {
            return new PhoneDTO(entityManager.find(Phone.class, id));
        }
    }

    public HobbyDTO getHobbyById(String id) {
        try (EntityManager entityManager = emf.createEntityManager()) {
            Hobby hobby = entityManager.find(Hobby.class, id);
            return new HobbyDTO(hobby);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }
    public Zip getZipById(String id) {
        try (EntityManager entityManager = emf.createEntityManager()) {
            Zip zip = entityManager.find(Zip.class, id);
            return zip;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

}