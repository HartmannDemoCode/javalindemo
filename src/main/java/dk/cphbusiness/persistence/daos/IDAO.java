package dk.cphbusiness.persistence.daos;

import dk.cphbusiness.exceptions.EntityNotFoundException;
import dk.cphbusiness.persistence.model.IJPAEntity;

import java.util.List;
import java.util.Set;

/**
 * Purpose: This is an interface for making a DAO (Data Access Object) that can be used to perform CRUD operations on any entity.
 * Author: Thomas Hartmann
 * @param <T>
 */
interface IDAO<T> {


//    void setEntityManagerFactory(EntityManagerFactory emf);

//    EntityManagerFactory getEntityManagerFactory(); // used for getting emf from super class

    T findById(Object id) throws EntityNotFoundException;

    Set<T> getAll();

    T create(T t);

    T update(T t) throws EntityNotFoundException;

    void delete(T t) throws EntityNotFoundException;

}