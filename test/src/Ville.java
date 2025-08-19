package model;

import annotation.*;

public class Ville {
    @Required
    String nom;
    String district;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public Ville(String nom, String district) {
        this.nom = nom;
        this.district = district;
    }

    public Ville() {
    }
}