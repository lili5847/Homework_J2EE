package com.example;

import java.io.Serializable;
import java.util.List;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@ViewScoped
public class EmployeeBean implements Serializable {

    @Inject
    private DataService service;

    private List<Employee> employees;
    private Employee current = new Employee();
    private Long departmentId;

    @PostConstruct
    public void init() { employees = service.employees(); }

    public void edit(Employee e) {
        current = e;
        departmentId = e.getDepartment().getId();
    }

    public void save() {
        try {
            service.saveEmployee(current, departmentId);
            msg(FacesMessage.SEVERITY_INFO, "Employee saved.");
            current = new Employee();
            departmentId = null;
        } catch (Exception ex) {
            msg(FacesMessage.SEVERITY_ERROR, "Could not save the employee.");
        }
        employees = service.employees();
    }

    public void delete(Employee e) {
        service.deleteEmployee(e.getId());
        msg(FacesMessage.SEVERITY_INFO, "Employee deleted.");
        employees = service.employees();
    }

    public List<Department> getDepartments() { return service.departments(); }
    public List<Employee> getEmployees() { return employees; }
    public Employee getCurrent() { return current; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }

    private void msg(FacesMessage.Severity s, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(s, text, null));
    }
}