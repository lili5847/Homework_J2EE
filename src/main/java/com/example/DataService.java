package com.example;

import java.util.List;
import org.mindrot.jbcrypt.BCrypt;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class DataService {

    @PersistenceContext(unitName = "EnterpriseCrudPU")
    private EntityManager em;

    // ---- Departments ----
    public List<Department> departments() {
        return em.createQuery("SELECT d FROM Department d ORDER BY d.code", Department.class)
                 .getResultList();
    }

    public void saveDepartment(Department d) {
        if (d.getId() == null) em.persist(d); else em.merge(d);
    }

    /** returns false if employees still belong to the department */
    public boolean deleteDepartment(Long id) {
        Long used = em.createQuery(
                "SELECT COUNT(e) FROM Employee e WHERE e.department.id = :id", Long.class)
                .setParameter("id", id).getSingleResult();
        if (used > 0) return false;
        Department d = em.find(Department.class, id);
        if (d != null) em.remove(d);
        return true;
    }

    // ---- Employees ----
    public List<Employee> employees() {
        return em.createQuery("SELECT e FROM Employee e ORDER BY e.fullName", Employee.class)
                 .getResultList();
    }

    public void saveEmployee(Employee e, Long departmentId) {
        e.setDepartment(em.getReference(Department.class, departmentId));
        if (e.getId() == null) em.persist(e); else em.merge(e);
    }

    public void deleteEmployee(Long id) {
        Employee e = em.find(Employee.class, id);
        if (e != null) em.remove(e);
    }

    // ---- System users ----
    public List<SystemUser> users() {
        return em.createQuery("SELECT u FROM SystemUser u ORDER BY u.username", SystemUser.class)
                 .getResultList();
    }

    public void saveUser(SystemUser u, String rawPassword) {
        if (rawPassword != null && !rawPassword.isBlank()) {
            u.setPasswordHash(BCrypt.hashpw(rawPassword, BCrypt.gensalt()));
        }
        if (u.getId() == null) em.persist(u); else em.merge(u);
    }

    public void deleteUser(Long id) {
        SystemUser u = em.find(SystemUser.class, id);
        if (u != null) em.remove(u);
    }
}