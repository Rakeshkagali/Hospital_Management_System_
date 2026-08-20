package com.hms.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.hms.exception.BusinessException;
import com.hms.exception.ResourceNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(BusinessException.class)
    public String businessError(BusinessException exception, RedirectAttributes redirect) {
        redirect.addFlashAttribute("errorMessage", exception.getMessage());
        return "redirect:/dashboard";
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public String notFound(ResourceNotFoundException exception, RedirectAttributes redirect) {
        redirect.addFlashAttribute("errorMessage", exception.getMessage());
        return "redirect:/404";
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String denied() { return "redirect:/403"; }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String integrityError(DataIntegrityViolationException exception, RedirectAttributes redirect) {
        log.warn("Database constraint prevented operation", exception);
        redirect.addFlashAttribute("errorMessage", "This record is already in use or contains duplicate data");
        return "redirect:/dashboard";
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public String validationError(ConstraintViolationException exception, RedirectAttributes redirect) {
        String message = exception.getConstraintViolations().stream().findFirst()
                .map(violation -> violation.getMessage()).orElse("Please correct the submitted values");
        redirect.addFlashAttribute("errorMessage", message);
        return "redirect:/dashboard";
    }
}
