package model;

import authentification.UserInterface;

public class User implements UserInterface{
    private String userName;
    private String password;


    public String getUserName(){
        return this.userName;
    }
    public void setUserName(String userName){
        this.userName = userName;
    }
    public String getPassword(){
        return this.password;
    }
    public void setPassword(String password){
        this.password = password;
    }

    public String[] getRoles(){
        return new String[]{"admin"};
    }

    public User(String userName, String password){
        this.setUserName(userName);
        this.setPassword(password);
    }

}
