package com.example;

import java.io.Serializable;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Named
@SessionScoped
public class AuthBean implements Serializable {

    @PersistenceContext(unitName = "EnterpriseCrudPU")
    private transient EntityManager em;

    private String username;
    private String password;
    private String loggedUser;
    private String role;

    public String login() {
        List<SystemUser> list = em.createQuery(
                "SELECT u FROM SystemUser u WHERE u.username = :n", SystemUser.class)
                .setParameter("n", username).getResultList();

        if (list.isEmpty() || !BCrypt.checkpw(password, list.get(0).getPasswordHash())) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Invalid username or password", null));
            return null;
        }
        loggedUser = list.get(0).getUsername();
        role = list.get(0).getRole();
        password = null;
        FacesContext.getCurrentInstance().getExternalContext()
                .getSessionMap().put("loggedUser", loggedUser);
        FacesContext.getCurrentInstance().getExternalContext()
        .getSessionMap().put("role", role);
        return "dashboard?faces-redirect=true";
    }

    public String logout() {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        ec.invalidateSession();
        return "login?faces-redirect=true";
    }

    public boolean isSuperAdmin() { return "SUPER_ADMIN".equals(role); }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getLoggedUser() { return loggedUser; }
    public String getRole() { return role; }
}