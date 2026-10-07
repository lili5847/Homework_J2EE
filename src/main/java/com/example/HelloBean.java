package com.example;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Named
@RequestScoped
public class HelloBean {

    @PersistenceContext(unitName = "EnterpriseCrudPU")
    private EntityManager em;

    public String getMessage() {
        Long count = em.createQuery("SELECT COUNT(d) FROM Department d", Long.class)
                       .getSingleResult();
        return "Connected to MySQL! Departments in database: " + count;
    }
}