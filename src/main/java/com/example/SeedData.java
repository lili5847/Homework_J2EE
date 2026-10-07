package com.example;

import java.math.BigDecimal;
import org.mindrot.jbcrypt.BCrypt;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Singleton
@Startup
public class SeedData {

    @PersistenceContext(unitName = "EnterpriseCrudPU")
    private EntityManager em;

    @PostConstruct
    public void init() {
        Long count = em.createQuery("SELECT COUNT(d) FROM Department d", Long.class)
                       .getSingleResult();
        if (count > 0) return;

        Department fa = dept("FA", "Finance and Accounting");
        Department hr = dept("HR", "Human Resources");
        Department it = dept("IT", "Information Technology");
        Department ma = dept("MA", "Marketing");

        emp("Alice Tan", "650.00", fa);
        emp("Bob Lim", "520.50", ma);
        emp("Carol Wong", "610.25", hr);
        emp("David Chan", "480.10", hr);
        emp("Emma Lee", "700.04", it);
        emp("Frank Ng", "521.00", it);

        SystemUser u = new SystemUser();
        u.setUsername("superroot");
        u.setPasswordHash(BCrypt.hashpw("admin123", BCrypt.gensalt()));
        u.setRole("SUPER_ADMIN");
        em.persist(u);
    }

    private Department dept(String code, String name) {
        Department d = new Department();
        d.setCode(code);
        d.setName(name);
        em.persist(d);
        return d;
    }

    private void emp(String name, String salary, Department d) {
        Employee e = new Employee();
        e.setFullName(name);
        e.setSalary(new BigDecimal(salary));
        e.setDepartment(d);
        em.persist(e);
    }
}