package utilitaire;

import java.util.Objects;

public class MethodVerb {
    private String methodName;
    private String verbName;
    
    public String getMethodName() {
        return methodName;
    }
    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }
    public String getVerbName() {
        return verbName;
    }
    public void setVerbName(String verbName) {
        this.verbName = verbName;
    }

    public MethodVerb(String methodName, String verbName) {
        this.setMethodName(methodName);
        this.setVerbName(verbName);
    }

    @Override
    public boolean equals(Object obj){
        return this.verbName.equals(((MethodVerb)obj).getVerbName()) &&  this.methodName.equals(((MethodVerb)obj).getMethodName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(methodName,verbName);
    }
}
