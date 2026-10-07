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
public class UserBean implements Serializable {

    @Inject
    private DataService service;

    @Inject
    private AuthBean auth;

    private List<SystemUser> users;
    private SystemUser current = new SystemUser();
    private String password;

    @PostConstruct
    public void init() { users = service.users(); }

    public void edit(SystemUser u) {
        current = u;
        password = null;
    }

    public void save() {
        if (current.getId() == null && (password == null || password.isBlank())) {
            msg(FacesMessage.SEVERITY_ERROR, "A password is required for a new user.");
            return;
        }
        try {
            service.saveUser(current, password);
            msg(FacesMessage.SEVERITY_INFO, "User saved.");
            current = new SystemUser();
            password = null;
        } catch (Exception ex) {
            msg(FacesMessage.SEVERITY_ERROR, "Could not save (is the username already used?).");
        }
        users = service.users();
    }

    public void delete(SystemUser u) {
        if (u.getUsername().equals(auth.getLoggedUser())) {
            msg(FacesMessage.SEVERITY_ERROR, "You cannot delete the account you are logged in with.");
            return;
        }
        service.deleteUser(u.getId());
        msg(FacesMessage.SEVERITY_INFO, "User deleted.");
        users = service.users();
    }

    public List<String> getRoles() { return List.of("SUPER_ADMIN", "ADMIN", "USER"); }
    public List<SystemUser> getUsers() { return users; }
    public SystemUser getCurrent() { return current; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    private void msg(FacesMessage.Severity s, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(s, text, null));
    }
}