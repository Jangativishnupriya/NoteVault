
package com.notevault.NoteVault.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class CustomErrorController implements ErrorController {

    private static final Logger logger =
            LoggerFactory.getLogger(CustomErrorController.class);

    @RequestMapping("/error")
    public String handleError(
            HttpServletRequest request,
            org.springframework.ui.Model model) {

        Object status = request.getAttribute(
                RequestDispatcher.ERROR_STATUS_CODE
        );

        Object exception = request.getAttribute(
                RequestDispatcher.ERROR_EXCEPTION
        );

        Object uri = request.getAttribute(
                RequestDispatcher.ERROR_REQUEST_URI
        );

        int statusCode = status != null
                ? Integer.parseInt(status.toString())
                : 500;

        logger.warn(
                "Error dispatch | Status: {} | URI: {} | Exception: {}",
                statusCode,
                uri,
                exception
        );

        if (statusCode == 404) {
            return "404";
        }

        if (statusCode == 403) {
            return "403";
        }

        model.addAttribute(
                "errorMessage",
                "Something went wrong. Please try again later."
        );

        return "error";
    }
}
