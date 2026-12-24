
package com.notevault.NoteVault.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletResponse;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404 - Entity not found
    @ExceptionHandler(EntityNotFoundException.class)
    public String handleEntityNotFound(
            EntityNotFoundException ex,
            Model model,
            HttpServletResponse response) {

        logger.warn("Requested resource not found: {}", ex.getMessage());

        response.setStatus(HttpStatus.NOT_FOUND.value());
        model.addAttribute(
                "errorMessage",
                "The requested note or resource was not found."
        );

        return "404";
    }

    // 404 - URL or static resource not found
    @ExceptionHandler(NoResourceFoundException.class)
    public String handleNoResourceFound(
            NoResourceFoundException ex,
            HttpServletResponse response) {

        logger.warn("Requested URL does not exist: {}", ex.getResourcePath());

        response.setStatus(HttpStatus.NOT_FOUND.value());
        return "404";
    }

    // 400 - Invalid argument
    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(
            IllegalArgumentException ex,
            Model model,
            HttpServletResponse response) {

        logger.warn("Invalid application request: {}", ex.getMessage());

        response.setStatus(HttpStatus.BAD_REQUEST.value());
        model.addAttribute("errorMessage", ex.getMessage());

        return "error";
    }

    // 409 - Invalid application state
    @ExceptionHandler(IllegalStateException.class)
    public String handleIllegalState(
            IllegalStateException ex,
            Model model,
            HttpServletResponse response) {

        logger.warn("Application state conflict: {}", ex.getMessage());

        response.setStatus(HttpStatus.CONFLICT.value());
        model.addAttribute("errorMessage", ex.getMessage());

        return "error";
    }

    // 409 - Database constraint conflict
    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrityViolation(
            DataIntegrityViolationException ex,
            Model model,
            HttpServletResponse response) {

        logger.error("Database constraint violation", ex);

        response.setStatus(HttpStatus.CONFLICT.value());
        model.addAttribute(
                "errorMessage",
                "This operation conflicts with existing data."
        );

        return "error";
    }

    // 500 - Unexpected exception
    @ExceptionHandler(Exception.class)
    public String handleGeneralException(
            Exception ex,
            Model model,
            HttpServletResponse response) {

        logger.error("Unexpected application error occurred", ex);

        response.setStatus(
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );

        model.addAttribute(
                "errorMessage",
                "Something went wrong. Please try again later."
        );

        return "error";
    }
}
