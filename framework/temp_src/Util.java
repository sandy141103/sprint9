package utilitaire;

import java.io.PrintWriter;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.net.URL;
import java.lang.annotation.Annotation;
import java.lang.reflect.*;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.*;
import utilitaire.MethodVerb;
import utilitaire.MySession;
import annotation.*;
import authentification.UserInterface;
import com.google.gson.Gson;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.HashSet;
import java.util.regex.Pattern;

public class Util {

    public static List<Class<?>> getListeClass(String packageController, ServletConfig servletConfig) throws Exception {
        List<Class<?>> listController = new ArrayList<>();
        String packageToScan = servletConfig.getInitParameter(packageController);

        if (packageToScan == null) {
            throw new Exception("PackageName : " + packageController + " est null !");
        }

        // Remplacer les points par des slashes pour former le chemin du package
        String packagePath = packageToScan.replace('.', '/');
        URL packageURL = Thread.currentThread().getContextClassLoader().getResource(packagePath);

        if (packageURL == null) {
            throw new Exception("Le Package : " + packageToScan + " est introuvable.");
        }

        String path = packageURL.getPath();
        String decodedPath = URLDecoder.decode(path, "UTF-8");
        File packageDir = new File(decodedPath);

        // Parcourir tous les fichiers dans le repertoire du package
        File[] files = packageDir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile() && file.getName().endsWith(".class")) {
                    String className = packageToScan + "." + file.getName().replace(".class", "");
                    Class<?> clazz = Class.forName(className);
                    if (clazz.isAnnotationPresent(Controller.class)) {
                        listController.add(clazz);
                    }
                }
            }
        }

        return listController;
    }

    public static String getAnnotationMethod(Method method){
        String url = "Get";
        if (method.isAnnotationPresent(Post.class)) {
            url = "Post";
        }
        return url;
    }

    public static HashMap<String, Mapping> getListControllerWithAnnotationMethodUrl(String packageController,
            ServletConfig servletConfig) throws Exception {
        List<Class<?>> controllers = Util.getListeClass(packageController, servletConfig);
        List<String> listeErreur = new ArrayList();
        HashMap<String, Mapping> myHashMap = new HashMap<>();
        for (Class<?> controller : controllers) {
            for (Method method : controller.getDeclaredMethods()) {
                if (method.isAnnotationPresent(Url.class)) {
                    Url getAnnotation = method.getAnnotation(Url.class);
                    String url = getAnnotation.value();
                    Mapping mapping = new Mapping(controller.getName(),new HashSet<>());
                    if (!myHashMap.isEmpty() && myHashMap.containsKey(url)) {
                        boolean isAdded = myHashMap.get(url).getListMethodVerb().add(new MethodVerb( method.getName(),getAnnotationMethod(method)));
                        if (!isAdded) {
                            listeErreur
                                .add("L'URL " + url + " est dupliquee dans la Class : " + controller.getName()
                                        + " , Method : " + method.getName() + ". \n");   
                        }
                    } else {
                        mapping.getListMethodVerb().add(new MethodVerb( method.getName(),getAnnotationMethod(method)));
                        myHashMap.put(url, mapping);
                    }
                }
            }
        }
        if (!listeErreur.isEmpty()) {
            StringBuilder erreurMessage = new StringBuilder();
            for (String erreur : listeErreur) {
                erreurMessage.append(erreur).append("\n");
            }
            throw new Exception(erreurMessage.toString());
        }
        return myHashMap;
    }

    public static Mapping getMappingByUrl(HashMap<String, Mapping> myHashMap, String pathInfo) throws Exception {
        Mapping map = null;
        for (String key : myHashMap.keySet()) {
            if (key.equals(pathInfo)) {
                map = myHashMap.get(key);
                break;
            }
        }
        return map;
    }

    public static HashMap<String , String[]> checkValidationMethode(Method methode, HttpServletRequest request)
            throws Exception {        
        Parameter[] arguments = methode.getParameters();
        Map<String, Object> objectInstances = new HashMap<>();
        String contentType = request.getContentType();

        HashMap<String , String[]> validations = new HashMap<String , String[]>();

        for (Parameter argument : arguments) {
            Object value = null;
            boolean estObjet = false;
            // Recupere l'annotation Arguments associee au parametre courant
            Argument annotationArg = argument.getAnnotation(Argument.class);
            String parameterName = argument.getName();
            if (annotationArg != null && annotationArg.name() != null) {
                parameterName = annotationArg.name();
            }
            String parameterValue = request.getParameter(parameterName);
            Class<?> parameterType = argument.getType();

            String[] elementInput = new String[3];

            elementInput[0] = parameterName;
            elementInput[1] = parameterValue;
            elementInput[2] = "";

            if (parameterType.isPrimitive() || parameterType.equals(String.class)) {
                try {
                    value = convertParamPrimitiveString(parameterName, parameterValue, parameterType);                
                } catch (Exception e) {
                    if (!elementInput[2].isEmpty()) {
                        elementInput[2] += " | ";
                    }
                    elementInput[2] += e.getMessage();
                }
            } else if (parameterType.equals(Date.class) || parameterType.equals(Timestamp.class)) {
                try {
                    value = convertParamDate(parameterName, parameterValue, parameterType);                
                } catch (Exception e) {
                    if (!elementInput[2].isEmpty()) {
                        elementInput[2] += " | ";
                    }
                    elementInput[2] += e.getMessage();
                }
            } else if (parameterType.equals(MySession.class)) {
                value = new MySession(request.getSession());                
                estObjet = true;
            } else if (parameterType.equals(FileType.class)) {
                try {
                    if (contentType != null && contentType.toLowerCase().startsWith("multipart/")) {
                        value = new FileType(request.getPart(parameterName));
                    } else {
                        if (!elementInput[2].isEmpty()) {
                            elementInput[2] += " | ";
                        }
                        elementInput[2] += "Le formulaire doit avoir une enctype=\"multipart/form-data\"";
                    }             
                } catch (Exception e) {
                    if (!elementInput[2].isEmpty()) {
                        elementInput[2] += " | ";
                    }
                    elementInput[2] += e.getMessage();
                }
            }
            else {
                List<String[]> validationResults = checkValidationObject(argument, parameterName, request, objectInstances);

                for (String[] validationResult : validationResults) {
                    if (validationResult.length > 0) {
                        validations.put(validationResult[0], validationResult);
                    }
                }
                estObjet = true;
            }

            if(!estObjet){
                validations.put(elementInput[0],elementInput);
            }
        }
        return validations;
    }

    public static boolean estValid(HashMap<String , String[]> listValidation) {
        for (String[] array : listValidation.values()) {
            if (array.length == 3) {
                if (array[2] != null && !array[2].isEmpty() && !"".equals(array[2])) {
                    return false;
                }
            }
        }
        return true;
    }

    public static List<Object> prepareParameters(Method methode, HttpServletRequest request)
            throws Exception {
        
        Parameter[] arguments = methode.getParameters();
        List<Object> resultats = new ArrayList<>();
        Map<String, Object> objectInstances = new HashMap<>();
        String contentType = request.getContentType();

        for (Parameter argument : arguments) {
            Object value = null;
            // Recupere l'annotation Arguments associee au parametre courant
            Argument annotationArg = argument.getAnnotation(Argument.class);
            String parameterName = argument.getName();
            if (annotationArg != null && annotationArg.name() != null) {
                parameterName = annotationArg.name();
            }
            String parameterValue = request.getParameter(parameterName);
            Class<?> parameterType = argument.getType();
            if (parameterType.isPrimitive() || parameterType.equals(String.class)) {
                value = convertParamPrimitiveString(parameterName, parameterValue, parameterType);
            } else if (parameterType.equals(Date.class) || parameterType.equals(Timestamp.class)) {
                value = convertParamDate(parameterName, parameterValue, parameterType);
            } else if (parameterType.equals(MySession.class)) {
                value = new MySession(request.getSession());
            } else if (parameterType.equals(FileType.class)) {
                if (contentType != null && contentType.toLowerCase().startsWith("multipart/")) {
                    value = new FileType(request.getPart(parameterName));
                }else{
                    throw new Exception("Le formulaire doit etre ajouter une enctype=\"multipart/form-data\"");
                }
            } else {
                value = convertParamObject(argument, parameterName, request, objectInstances);
            }
            resultats.add(value);
        }
        return resultats;
    }

    public static Object convertParamPrimitiveString(String parameterName, String value, Class<?> type)
            throws Exception {
        Object object = null;
        if (value != null && !"".equals(value)) {
            try {
                if (type == String.class) {
                    object = (value);
                } else if (type == int.class || type == Integer.class) {
                    object = (Integer.valueOf(value));
                } else if (type == boolean.class || type == Boolean.class) {
                    object = (Boolean.valueOf(value));
                } else if (type == long.class || type == Long.class) {
                    object = (Long.valueOf(value));
                } else if (type == double.class || type == Double.class) {
                    object = (Double.valueOf(value));
                } else if (type == float.class || type == Float.class) {
                    object = (Float.valueOf(value));
                } else if (type == short.class || type == Short.class) {
                    object = (Short.valueOf(value));
                } else if (type == byte.class || type == Byte.class) {
                    object = (Byte.valueOf(value));
                } else if (type == char.class || type == Character.class) {
                    object = (value.charAt(0));
                } else if(type == Date.class || type == Timestamp.class){
                    object = convertParamDate(parameterName, value, type);
                }
            } catch (Exception e) {
                throw new Exception("Type de " + value + " est invalide car c'est de type = " + type.getName());
            }
        } else if (value != null && type != String.class && type != Date.class && type != Timestamp.class ) {
            throw new Exception("Type " + type.getName() + " ne doit pas etre null dans le parametre " + parameterName);
        }
        return object;
    }

    public static Object convertParamDate(String parameterName, String value, Class<?> type)
            throws Exception {
        Object object = null;
        if (value != null && !"".equals(value)) {
            try {
                if (type == Date.class) {
                    object = Date.valueOf(value);
                } else if (type == Timestamp.class) {
                    object = Timestamp.valueOf(value);
                }
            } catch (Exception e) {
                throw new Exception("Type de " + value + " est invalide car c'est de type = " + type.getName());
            }
        } else if (value != null && type != String.class) {
            throw new Exception("Type " + type.getName() + " ne doit pas etre null dans le parametre " + parameterName);
        }
        return object;
    }

    public static Object convertParamObject(Parameter parameter, String parameterName, HttpServletRequest request,
                                        Map<String, Object> objectInstances) throws Exception {
        Object object = null;

        String[] paramterFullName = request.getParameterMap().keySet().stream()
                .filter(key -> key.startsWith(parameterName + "."))
                .toArray(String[]::new);

        if (paramterFullName.length > 0) {
            Object instance = objectInstances.computeIfAbsent(parameterName, key -> {
                try {
                    return parameter.getType().getDeclaredConstructor().newInstance();
                } catch (IllegalAccessException | IllegalArgumentException | InstantiationException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
                    throw new RuntimeException("Failed to create instance of " + parameterName, e);
                }
            });

            for (String paramName : paramterFullName) {
                String fieldName = paramName.substring(paramName.indexOf('.') + 1);
                String fieldValue = request.getParameter(paramName);

                invokeSetter(parameterName, instance, fieldName, fieldValue);
            }
            object = instance;
        }

        return object;
    }

    public static List<String[]> checkValidationObject(Parameter parameter, String parameterName, HttpServletRequest request, Map<String, Object> objectInstances) throws Exception {

        String[] paramterFullName = request.getParameterMap().keySet().stream()
                .filter(key -> key.startsWith(parameterName + "."))
                .toArray(String[]::new);

        List<String[]> validations=new ArrayList<>();

        if (paramterFullName.length > 0) {
            Object instance = objectInstances.computeIfAbsent(parameterName, key -> {
                try {
                    return parameter.getType().getDeclaredConstructor().newInstance();
                } catch (IllegalAccessException | IllegalArgumentException | InstantiationException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
                    throw new RuntimeException("Failed to create instance of " + parameterName, e);
                }
            });

            for (String paramName : paramterFullName) {
                String fieldName = paramName.substring(paramName.indexOf('.') + 1);
                String fieldValue = request.getParameter(paramName);

                // Validation du champ
                String validationMessage = checkValidation(instance, fieldName, fieldValue);
                String[] elementInput = new String[3];

                elementInput[0] = parameterName+"."+fieldName;
                elementInput[1] = fieldValue;
                elementInput[2] = validationMessage;

                validations.add(elementInput);
            }
        }

        return validations;
    }

    private static void invokeSetter(String parameterName, Object instance, String fieldName, String value)
            throws Exception {
        Method[] methods = instance.getClass().getMethods();
        String setterName = "set" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
        for (Method method : methods) {
            if (method.getName().equals(setterName)) {
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (parameterTypes.length == 1) {
                    Object convertedValue = convertParamPrimitiveString(parameterName, value, parameterTypes[0]);

                    method.invoke(instance, convertedValue);
                    return;
                }
            }
        }
        throw new NoSuchMethodException(
                "Setter method " + setterName + " not found in class " + instance.getClass().getName());
    }

    public static Method getMethode(String classeName, HashSet<MethodVerb> listMethodVerbs, String url ,String requestMethod)throws Exception{
        Class<?> classe = Class.forName(classeName);
        Method methode = null;
        for (Method mthd : classe.getMethods()) {
            for (MethodVerb methodVerb : listMethodVerbs) {
                if (mthd.getName().equals(methodVerb.getMethodName()) && mthd.isAnnotationPresent(Url.class)
                        && url.equals(((Url) mthd.getAnnotation(Url.class)).value()) && methodVerb.getVerbName().equalsIgnoreCase(requestMethod)) {
                    methode = mthd;                  
                    break;
                }
            }
        }
        if (methode == null) {
            throw new NoSuchMethodException("Methode : "+ requestMethod +" non trouve pour l'url : " + url);
        }
        return methode;
    }

    public static Object executeMethode(String classeName,Method methode, HttpServletRequest request)
            throws Exception {
        Class<?> classe = Class.forName(classeName);
        Object instance = classe.newInstance();
        Field session = isMySessionPresent(classe);
        if (session != null) {
            session.setAccessible(true);
            session.set(instance, new MySession(request.getSession()));
        }
        Object resultat = null;
        if (methode.getParameterCount() == 0) {
            // Methode sans parametres
            resultat = methode.invoke(instance, new Object[0]);
        } else {
            // Verifie si les parametres necessaires sont disponibles dans la requête
            List<Object> parameters = Util.prepareParameters(methode, request);
            if (parameters.size() == methode.getParameterCount()) {
                resultat = methode.invoke(instance, parameters.toArray(new Object[0]));
            } else {
                throw new Exception("Le nombre de parametres est insuffisant pour la methode " + methode.getName()
                        + " : " + parameters.size() + " / " + methode.getParameterCount());
            }
        }
        return resultat;
    }

    public static void redirectToModelView(HttpServletRequest request, HttpServletResponse response,
            ModelView modelView)
            throws Exception {
        HashMap<String, Object> data = modelView.getData();
        for (String cleData : data.keySet()) {
            Object valeurData = data.get(cleData);
            request.setAttribute(cleData, valeurData);
        }

        RequestDispatcher dispatcher = request.getRequestDispatcher("/" +
                modelView.getUrl());
        dispatcher.forward(request, response);
    }

    public static Field isMySessionPresent(Class<?> classe) {
        Field session = null;
        Field[] fields = classe.getDeclaredFields();
        for (Field field : fields) {
            if (field.getType().equals(MySession.class)) {
                session = field;
                break;
            }
        }
        return session;
    }

    public static void checkIsRestAPI(Method methode, Object valeur, HttpServletResponse response)
            throws Exception {
        if (methode.isAnnotationPresent(RestAPI.class)){
            // Configuration de la réponse HTTP pour envoyer du JSON
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            // Utiliser Gson pour convertir l'output en JSON
            Gson gson = new Gson();
            String jsonData = gson.toJson(valeur);
            if(valeur instanceof ModelView){
                jsonData = gson.toJson(((ModelView)valeur).getData());
            }
            response.getWriter().write(jsonData);
            response.getWriter().flush();
            response.getWriter().close();
        }
    }

    public static String generateErreurHtml(HttpServletResponse response,String message){
        StringBuilder msg = new StringBuilder();
        msg.append("<html><body>");
        msg.append("<h1>Status : "+ response.getStatus() +"</h1>");
        msg.append("<p>"+ message +"</p>");
        msg.append("</html></body>");

        return msg.toString();
    }

    public static String checkValidation(Object instance, String fieldName, String value) throws Exception {
        StringBuilder etat = new StringBuilder();
        Class<?> classe = instance.getClass();
        Field field = classe.getDeclaredField(fieldName);

        // Vérification pour @Required
        if (field.isAnnotationPresent(Required.class) && (value == null || value.trim().isEmpty())) {
            etat.append(field.getName()).append(" : is required.");
        }
        // Vérification pour @Numeric
        if (field.isAnnotationPresent(Numeric.class) && !isNumeric(value)) {
            if( field.isAnnotationPresent(Required.class) || (value != null && !value.trim().isEmpty()) ){
                if(!etat.isEmpty()) etat.append(" | ");
                etat.append(field.getName()).append(" : must be numeric.");
            }
        }
        // Vérification pour @Daty
        if (field.isAnnotationPresent(Daty.class) && !isValidFormat("yyyy-MM-dd", value)) {
            if( field.isAnnotationPresent(Required.class) || (value != null && !value.trim().isEmpty()) ){
                if(!etat.isEmpty()) etat.append(" | ");
                etat.append(field.getName()).append(" : must be a valid date (yyyy-MM-dd).");
            }
        }
        // Vérification pour @DateTime
        if (field.isAnnotationPresent(DateTime.class) && !isValidFormat("yyyy-MM-dd HH:mm:ss", value)) {
            if( field.isAnnotationPresent(Required.class) || (value != null && !value.trim().isEmpty()) ){
                if(!etat.isEmpty()) etat.append(" | ");
                etat.append(field.getName()).append(" : must be a valid datetime (yyyy-MM-dd HH:mm:ss).");
            }
        }
        // Vérification pour @Email
        if (field.isAnnotationPresent(Email.class) && !isEmail(value)) {
            if( field.isAnnotationPresent(Required.class) || (value != null && !value.trim().isEmpty()) ){
                if(!etat.isEmpty()) etat.append(" | ");
                etat.append(field.getName()).append(" : must be a valid email.");
            }
        }

        return etat.toString();
    }

    // Vérifie si la chaîne est requise (non nulle et non vide)
    public static boolean isRequired(String value) {
        return value != null && !value.trim().isEmpty();
    }

    // Vérifie si la chaîne est numeric
    public static boolean isNumeric(String value) {
        return value.matches("-?\\d+(\\.\\d+)?");
    }

    // Vérifie si la chaîne peut être castée en date (yyyy-MM-dd)
    public static boolean isDate(String value) {
        return isValidFormat("yyyy-MM-dd", value);
    }

    // Vérifie si la chaîne peut être castée en date et heure (yyyy-MM-dd HH:mm:ss)
    public static boolean isDateTime(String value) {
        return isValidFormat("yyyy-MM-dd HH:mm:ss", value);
    }

    // Vérifie si la chaîne est un email valide
    public static boolean isEmail(String value) {
        String emailRegex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(value).matches();
    }

    // Fonction utilitaire pour valider les formats de date et date-heure
    private static boolean isValidFormat(String format, String value) {
        if (value == null) return false;
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        sdf.setLenient(false); // Empêche les dates non valides (par exemple, 2024-02-30)
        try {
            sdf.parse(value);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    public static void isValid(Method methode, HttpServletRequest request, HttpServletResponse response) throws Exception{
        HashMap<String , String[]> validationMethode = Util.checkValidationMethode(methode,request);

        if(!Util.estValid(validationMethode)){

            String url = null;
            if (methode.isAnnotationPresent(ErrorValidation.class)) {
                ErrorValidation erreurValidation = methode.getAnnotation(ErrorValidation.class);
                url = erreurValidation.value();
            }

            if (url == null) {
                throw new Exception("Le controller doit etre annote @ErrorValidation pour les erreurs de validation");
            }

            String verbMethod = getAnnotationMethod(methode);

            HttpServletRequestWrapper requestWrapper = new HttpServletRequestWrapper(request) {
                @Override
                public String getMethod() {
                    return "GET";
                }
            };

            for (Map.Entry<String, String[]> entry : validationMethode.entrySet()) {
                String key = entry.getKey();
                String[] value = entry.getValue();

                requestWrapper.setAttribute("error_" + key, value[2]);
            }

            RequestDispatcher dispatcher = requestWrapper.getRequestDispatcher(url);
            dispatcher.forward(requestWrapper, response);
        }
    }

    //sprint 15
    public static boolean isExecutable(Method method, MySession session)throws Exception{
        if (method.isAnnotationPresent(Authentified.class)) {   
            
            UserInterface user = (UserInterface)session.get("user");
            if (user == null) {
                throw new Exception("Acces refuse, il faut etre connectee!");
            }

            if (method.isAnnotationPresent(MethodRole.class)) {
                MethodRole methodRole = method.getAnnotation(MethodRole.class);
                String[] roles = methodRole.roles();
                String[] userRoles = user.getRoles();
                for(String role : userRoles){
                    for(String authorizedRole : roles){
                        if(role.equalsIgnoreCase(authorizedRole)){
                            return true;
                        }
                    }
                }
                throw new Exception("Acces refuse, methode non autorisee!");
            }
        }
        return true;
    }
}
