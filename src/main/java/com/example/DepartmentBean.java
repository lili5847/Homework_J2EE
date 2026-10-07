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
public class DepartmentBean implements Serializable {

    @Inject
    private DataService service;

    private List<Department> departments;
    private Department current = new Department();

    @PostConstruct
    public void init() { departments = service.departments(); }

    public void edit(Department d) { current = d; }

    public void save() {
        try {
            service.saveDepartment(current);
            msg(FacesMessage.SEVERITY_INFO, "Department saved.");
            current = new Department();
        } catch (Exception ex) {
            msg(FacesMessage.SEVERITY_ERROR, "Could not save (is the code already used?).");
        }
        departments = service.departments();
    }

    public void delete(Department d) {
        if (service.deleteDepartment(d.getId())) {
            msg(FacesMessage.SEVERITY_INFO, "Department deleted.");
        } else {
            msg(FacesMessage.SEVERITY_ERROR, "Cannot delete: employees still belong to this department.");
        }
        departments = service.departments();
    }

    public List<Department> getDepartments() { return departments; }
    public Department getCurrent() { return current; }

    private void msg(FacesMessage.Severity s, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(s, text, null));
    }
}