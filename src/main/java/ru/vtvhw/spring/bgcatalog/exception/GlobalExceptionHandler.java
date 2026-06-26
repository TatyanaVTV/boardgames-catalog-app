package ru.vtvhw.spring.bgcatalog.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    @ResponseStatus(INTERNAL_SERVER_ERROR)
    public ModelAndView handleAll(Exception ex) {
        var mav = new ModelAndView("error");
        mav.addObject("status", 500);
        mav.addObject("message", "Error (500) — " + ex.getMessage());
        return mav;
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(NOT_FOUND)
    public ModelAndView handleNotFound(NotFoundException ex) {
        var mav = new ModelAndView("error");
        mav.addObject("status", 404);
        mav.addObject("message", "Error (404) — " + ex.getMessage());
        return mav;
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(NOT_FOUND)
    public ModelAndView handleNoHandler() {
        var mav = new ModelAndView("error");
        mav.addObject("status", 404);
        mav.addObject("message", "Error (404) — page not found");
        return mav;
    }
}
