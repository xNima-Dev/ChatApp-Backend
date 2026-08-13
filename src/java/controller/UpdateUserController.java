package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;

@WebServlet(name = "UpdateUserController", urlPatterns = {"/UpdateUserController"})
public class UpdateUserController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userIdStr = request.getParameter("userId");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (userIdStr == null || userIdStr.isEmpty()) {
            responseObject.addProperty("message", "User ID is required");
        } else if (firstName == null || firstName.isEmpty()) {
            responseObject.addProperty("message", "First name is required");
        } else if (lastName == null || lastName.isEmpty()) {
            responseObject.addProperty("message", "Last name is required");
        } else {
            try {
                int userId = Integer.parseInt(userIdStr);
                Session s = HibernateUtil.getSessionFactory().openSession();
                User user = (User) s.get(User.class, userId);

                if (user != null) {
                    user.setFirstName(firstName);
                    user.setLastName(lastName);
                    
                    Transaction tr = s.beginTransaction();
                    s.update(user);
                    tr.commit();
                    
                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "Profile updated successfully");
                    responseObject.add("user", gson.toJsonTree(user));
                } else {
                    responseObject.addProperty("message", "User not found");
                }
                s.close();
            } catch (Exception e) {
                responseObject.addProperty("message", "An error occurred: " + e.getMessage());
            }
        }
        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }
}
