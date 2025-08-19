package utilitaire;

import jakarta.servlet.http.HttpSession;

public class MySession {
    private HttpSession session;

    public HttpSession getSession() {
        return session;
    }
    public void setSession(HttpSession session) {
        this.session = session;
    }

    public MySession(HttpSession session) {
        this.session = session;
    }

    public MySession() {
    }

    
    public void add(String key, Object object) {
        this.getSession().setAttribute(key, object);
    }

    public Object get(String key) {
        return this.getSession().getAttribute(key);
    }

    public void delete(String key) {
        this.getSession().removeAttribute(key);
    }
}