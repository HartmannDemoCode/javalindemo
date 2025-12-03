package dk.cphbusiness.rest.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import dk.cphbusiness.dtos.AddressDTO;
import dk.cphbusiness.exceptions.EntityNotFoundException;
import dk.cphbusiness.persistence.daos.PersonDAO;
import dk.cphbusiness.persistence.HibernateConfig;
import dk.cphbusiness.dtos.PersonDTO;
import dk.cphbusiness.exceptions.ApiException;
import dk.cphbusiness.persistence.model.*;
import dk.cphbusiness.rest.Populator;
import dk.cphbusiness.service.PersonMapper;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import io.javalin.validation.BodyValidator;

/**
 * Purpose: To demonstrate rest api with Javalin and a database.
 * Author: Thomas Hartmann
 */
public class PersonEntityController implements IController {

    private static PersonEntityController instance;
    private static PersonMapper personMapper;
    private static PersonDAO personDAO;

    private PersonEntityController() { }

    public static PersonEntityController getInstance() { // Singleton because we don't want multiple instances of the same class
        if (instance == null) {
            instance = new PersonEntityController();
        }
        // Everytime we request an instance, we get a new EMF, so we can get the proper EMF for test or prod
        personDAO = new PersonDAO(HibernateConfig.getEntityManagerFactory());
        personMapper = new PersonMapper();
        return instance;
    }


    @Override
    public Handler getAll() {
        return ctx -> {
            ctx.status(HttpStatus.OK).json(personDAO.getAll());
        };
    }

    @Override
    public Handler getById() {
        return ctx -> {
//            ctx.pathParamAsClass("id", Integer.class)
//                    .check(id -> id > 0 && id < 4, "Id must be between 1 and 3"); // Use a path param validator
            Long id = Long.parseLong(ctx.pathParam("id"));
            try {
                PersonDTO person = personDAO.findById(id);
                ctx.status(HttpStatus.OK).json(person);
            } catch(EntityNotFoundException ex){
                ctx.attribute("msg", "No person with that id");
                throw new ApiException(404, "No person with that id");
            }
        };
    }

    @Override
    public Handler create() {
        return ctx -> {
            BodyValidator<PersonDTO> validator = ctx.bodyValidator(PersonDTO.class);
//            validator.check(person -> person.getAge() > 0 && person.getAge() < 120, "Age must be greater than 0 and less than 120");
            PersonDTO person = ctx.bodyAsClass(PersonDTO.class);
            PersonDTO created = personDAO.create(person);
            ctx.json(created).status(HttpStatus.CREATED);
        };
    }

    @Override
    public Handler update() {
        return ctx -> {
            Long id = Long.parseLong(ctx.pathParam("id"));
            PersonDTO person = ctx.bodyAsClass(PersonDTO.class);
            person.setId(id);
            personDAO.update(person);
            ctx.json(person);
        };
    }

    @Override
    public Handler delete() {
        return ctx -> {
            Long id = Long.parseLong(ctx.pathParam("id"));
            PersonDTO found = personDAO.findById(id);
            if(found == null)
                throw new ApiException(404, "No person with that id");
            personDAO.delete(found);
            ctx.json(found);
        };
    }

    public Handler resetData(){
        return ctx -> {
            new Populator().createUsersAndRoles(HibernateConfig.getEntityManagerFactory());
            new Populator().createPersonEntities(HibernateConfig.getEntityManagerFactory());
            ctx.json(new ObjectMapper().createObjectNode().put("message", "Data reset"));
        };
    }
}
