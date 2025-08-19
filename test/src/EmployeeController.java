package controller;

import annotation.Controller;
import annotation.Get;
import annotation.Post;
import annotation.Url;
import annotation.RestAPI;
import annotation.Argument;
import annotation.ErrorValidation;
import annotation.Authentified;
import annotation.MethodRole;
import utilitaire.*;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import model.*;

@Controller
public class EmployeeController {
    private MySession session;

    public MySession getSession() {
        return session;
    }

    public void setSession(MySession session) {
        this.session = session;
    }

    @Get
    @Url("/loginPage")
    public ModelView loginPage() {
        ModelView modelAndView = new ModelView("login.jsp");
        return modelAndView;
    }

    @Post
    @Url("/login")
    public ModelView login(String anarana, @Argument(name = "motDePasse") String password, MySession mySession) {
        List<String[]> listeUtilisateur = new ArrayList<>();
        String[] utilisateur1 = { "Rakoto", "Rakoto" };
        String[] utilisateur2 = { "Rabe", "Rabe" };
        String[] utilisateur3 = { "Randria", "Randria" };
        String[] utilisateur4 = { "Rasoa", "Rasoa" };
        String[] utilisateur5 = { "Lolo", "Lolo" };
        listeUtilisateur.add(utilisateur1);
        listeUtilisateur.add(utilisateur2);
        listeUtilisateur.add(utilisateur3);
        listeUtilisateur.add(utilisateur4);
        listeUtilisateur.add(utilisateur5);

        for (int i = 0; i < listeUtilisateur.size(); i++) {
            if (anarana.equals(listeUtilisateur.get(i)[0]) && anarana.equals(listeUtilisateur.get(i)[1])) {
                ModelView modelAndView = new ModelView("loginReponse.jsp");
                modelAndView.addData("nom", anarana);
                modelAndView.addData("motDePasse", password);
                mySession.add("idUtilisateur", i);
                mySession.add("user",new User(anarana,password));
                return modelAndView;
            }
        }
        ModelView modelAndViewRetour = new ModelView("login.jsp");
        return modelAndViewRetour;
    }

    @Url("/inscriptionPage")
    public ModelView inscriptionPage() {
        ModelView modelAndView = new ModelView("inscription.jsp");
        return modelAndView;
    }

    @Get
    @Url("/inscrire")
    @RestAPI
    @ErrorValidation("/inscriptionPage")
    public String inscription(@Argument(name = "emp") Emp employe, Ville ville, MySession session) {
        return "Nom employe : " + employe.getNom() + 
               " / Prenom employe : " + employe.getPrenom() + 
               " / Age employe : " + employe.getAge() + 
               " / Naissance employe : " + employe.getDtn() + 
               " / Email employe : " + employe.getEmail() + 
               " / Date Entree employe : " + employe.getDateEntree() + 
               " / Nom Ville : " + ville.getNom() + 
               " / District Ville : " + ville.getDistrict();
    }

    @Post
    @Url("/inscrire")
    @ErrorValidation("/inscriptionPage")
    @Authentified
    @MethodRole(roles={"client", "admin"})
    public ModelView inscrire(@Argument(name = "emp") Emp employe, Ville ville, MySession session) {
        ModelView modelAndViewRetour = new ModelView("inscriptionReponse.jsp");
        modelAndViewRetour.addData("nom",employe.getNom());
        modelAndViewRetour.addData("prenom",employe.getPrenom());
        modelAndViewRetour.addData("age",employe.getAge());
        modelAndViewRetour.addData("email",employe.getEmail());
        modelAndViewRetour.addData("dtn",employe.getDtn());
        modelAndViewRetour.addData("dateEntree",employe.getDateEntree());
        modelAndViewRetour.addData("ville",ville);
        return modelAndViewRetour;
    }



    @Post
    @Url("/testString")
    public String testStringPost() {
        return "String en JSON Post";
    }

    @Get
    @Url("/testModelView")
    @RestAPI
    public ModelView testModelView() {
        ModelView modelAndView = new ModelView("loginReponse.jsp");
        List<String[]> listeUtilisateur = new ArrayList<>();
        String[] utilisateur1 = { "Rakoto", "Rakoto" };
        String[] utilisateur2 = { "Rabe", "Rabe" };
        String[] utilisateur3 = { "Randria", "Randria" };
        String[] utilisateur4 = { "Rasoa", "Rasoa" };
        String[] utilisateur5 = { "Lolo", "Lolo" };
        listeUtilisateur.add(utilisateur1);
        listeUtilisateur.add(utilisateur2);
        listeUtilisateur.add(utilisateur3);
        listeUtilisateur.add(utilisateur4);
        listeUtilisateur.add(utilisateur5);
        modelAndView.addData("utilisateurs", listeUtilisateur);
        modelAndView.addData("users", listeUtilisateur);
        return modelAndView;
    }

    @Get
    @Url("/deconnexion")
    public ModelView deconnexion() {
        this.getSession().delete("idUtilisateur");
        ModelView modelAndViewRetour = new ModelView("login.jsp");
        return modelAndViewRetour;
    }

    @Get
    @Url("/form")
    public ModelView form(){
        ModelView modelView = new ModelView("form.jsp");
        return modelView;
    }
    
    @Post
    @Url("/saveFile")
    public ModelView saveFile(@Argument(name="file")FileType fileType)throws Exception{
        fileType.upload("D:/IT-University/S4/Framework/Sprint12/upload", "file_"+System.nanoTime());
        ModelView modelView = new ModelView("fileSuccess.jsp");
        return modelView;
    }
}