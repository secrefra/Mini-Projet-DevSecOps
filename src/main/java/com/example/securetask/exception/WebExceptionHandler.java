package com.example.securetask.exception;

import com.example.securetask.controller.AdminController;
import com.example.securetask.controller.AuthController;
import com.example.securetask.controller.HomeController;
import com.example.securetask.controller.TaskWebController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;

/** Erreurs des pages web : page d'erreur neutre, sans détail technique. */
@ControllerAdvice(assignableTypes = {TaskWebController.class, AdminController.class,
        AuthController.class, HomeController.class})
public class WebExceptionHandler {

    @ExceptionHandler({TaskNotFoundException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView notFound() {
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("status", 404);
        mav.addObject("error", "Page introuvable");
        return mav;
    }
}
