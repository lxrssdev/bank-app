package com.elara.spring.app.bankapp.controllers;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController{

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {

        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object message = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);

        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());

            model.addAttribute("status", statusCode);

            if (statusCode == 400) {
                model.addAttribute("title", "Solicitud incorrecta");
                model.addAttribute("message", "La solicitud enviada no es válida.");
                return "errors/error";
            }

            if (statusCode == 401) {
                model.addAttribute("title", "No autorizado");
                model.addAttribute("message", "Debes iniciar sesión para acceder a esta página.");
                return "errors/error";
            }

            if (statusCode == 403) {
                model.addAttribute("title", "Acceso denegado");
                model.addAttribute("message", "No tienes permisos para acceder a esta página.");
                return "errors/error";
            }

            if (statusCode == 404) {
                model.addAttribute("title", "Página no encontrada");
                model.addAttribute("message", "La página que buscas no existe.");
                return "errors/error";
            }

            if (statusCode == 405) {
                model.addAttribute("title", "Método no permitido");
                model.addAttribute("message", "La acción que intentaste realizar no está permitida.");
                return "errors/error";
            }

            if (statusCode == 500) {
                model.addAttribute("title", "Error del servidor");
                model.addAttribute("message", "Ocurrió un error interno en la aplicación.");
                return "errors/error";
            }
        }

        model.addAttribute("status", "Error");
        model.addAttribute("title", "Error inesperado");
        model.addAttribute("message", "Ocurrió un error inesperado.");

        return "errors/error";
    }
}