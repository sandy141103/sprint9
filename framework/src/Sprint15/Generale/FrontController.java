package controller;

import annotation.*;
import utilitaire.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.lang.reflect.*;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import com.google.gson.Gson;

@MultipartConfig
public class FrontController extends HttpServlet {
    HashMap<String, Mapping> myHashMap = new HashMap<>();

    public void initVariable() throws Exception {
        try {
            myHashMap = Util.getListControllerWithAnnotationMethodUrl("packageController", getServletConfig());
        } catch (Exception e) {
            throw e;
        }
    }

    public void init() throws ServletException {
        try {
            initVariable();
        } catch (Exception e) {
            e.printStackTrace();
            e.getStackTrace();
            throw new ServletException(e.getMessage());
        }
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PrintWriter out = response.getWriter();
        try {
            // url apres nom de domaine
            String requestURI = request.getRequestURI();
            // chemin du context
            String contextPath = request.getContextPath();
            // url apres le context
            String pathInfo = requestURI.substring(contextPath.length());
            int queryIndex = pathInfo.indexOf('?');
            String url = pathInfo;
            if (queryIndex != -1) {
                url = pathInfo.substring(0, queryIndex);
            }

            Mapping map = Util.getMappingByUrl(myHashMap, url);
            if (map == null) {
                response.setContentType("text/html");
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.write(Util.generateErreurHtml(response,"Pas mapping associe a cette URL"));
            } else {
                MySession session = new MySession(request.getSession());
                Method methode=Util.getMethode(map.getClassName(), map.getListMethodVerb(), url, request.getMethod());
                
                if(Util.isExecutable(methode, session)){
                    Util.isValid( methode, request, response);

                    Object valeur = Util.executeMethode(map.getClassName(),methode, request);  
                    Util.checkIsRestAPI(methode,valeur,response);
                    if (valeur instanceof ModelView) {
                        ModelView modelView = (ModelView) valeur;
                        Util.redirectToModelView(request, response, modelView);
                    } else if (valeur instanceof String) {
                        throw new Exception((String) valeur);
                    } else {
                        throw new Exception("Type de retour invalide");
                    }
                }
            }
        } catch (Exception e) {
            response.setContentType("text/html");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.write(Util.generateErreurHtml(response,e.getMessage()));
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}
