package com.zmo.controller;

import com.zmo.dao.RestaurantDao;
import com.zmo.entity.Restaurant;
import com.zmo.helper.FactoryProduct;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

@WebServlet("/RestaurantController")
public class RestaurantController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RestaurantDao dao = new RestaurantDao(FactoryProduct.getSessionFactory());
        List<Restaurant> restaurants = dao.getAllRestaurants();
        request.setAttribute("restaurants", restaurants);
        if ("1".equals(request.getParameter("success"))) {
            request.setAttribute("message", "Restaurant added successfully.");
        }
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String name = request.getParameter("name");
        String cuisine = request.getParameter("cuisine");
        String deliveryTime = request.getParameter("deliveryTime");

        if (isBlank(name) || isBlank(cuisine) || isBlank(deliveryTime)) {
            request.setAttribute("message", "Please fill in all restaurant details.");
            showRestaurantList(request, response);
            return;
        }

        Restaurant restaurant = new Restaurant(
                name.trim(), cuisine.trim(), deliveryTime.trim());
        RestaurantDao dao = new RestaurantDao(FactoryProduct.getSessionFactory());
        if (dao.saveRestaurant(restaurant)) {
            response.sendRedirect(response.encodeRedirectURL(
                    request.getContextPath() + "/RestaurantController?success=1"));
            return;
        }

        request.setAttribute("message", "Could not save the restaurant. Please try again.");
        showRestaurantList(request, response);
    }

    private void showRestaurantList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RestaurantDao dao = new RestaurantDao(FactoryProduct.getSessionFactory());
        request.setAttribute("restaurants", dao.getAllRestaurants());
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}