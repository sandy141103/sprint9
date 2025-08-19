package utilitaire;

import java.util.HashSet;

public class Mapping {
    private String className;
    private HashSet<MethodVerb> listMethodVerb; 

    public Mapping(String className,HashSet<MethodVerb> listMethodVerb) {
        this.setClassName(className);
        this.setListMethodVerb(listMethodVerb);
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public HashSet<MethodVerb> getListMethodVerb() {
        return listMethodVerb;
    }

    public void setListMethodVerb(HashSet<MethodVerb> listMethodVerb) {
        this.listMethodVerb = listMethodVerb;
    }
}
