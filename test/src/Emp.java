package model;

import annotation.*;
import java.sql.Date;
import java.sql.Timestamp;

public class Emp {

    @Required
    String nom;

    String prenom;

    @Required
    @Numeric
    int age;

    @Required
    @Daty
    Date dtn;
    
    @Email
    String email;
    
    @DateTime
    Timestamp dateEntree;

    @Required
    Ville ville;

    public Emp(){
        
    }

    public Emp(int age, Timestamp dateEntree, Date dtn, String email, String nom, String prenom, Ville ville) {
        this.age = age;
        this.dateEntree = dateEntree;
        this.dtn = dtn;
        this.email = email;
        this.nom = nom;
        this.prenom = prenom;
        this.ville = ville;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Date getDtn() {
        return dtn;
    }

    public void setDtn(Date dtn) {
        this.dtn = dtn;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Timestamp getDateEntree() {
        return dateEntree;
    }

    public void setDateEntree(Timestamp dateEntree) {
        this.dateEntree = dateEntree;
    }

    public Ville getVille() {
        return ville;
    }

    public void setVille(Ville ville) {
        this.ville = ville;
    }
}