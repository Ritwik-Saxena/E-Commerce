package com.example.backendspringproject.advice;

import com.example.backendspringproject.dto.ErrorDto;
import com.example.backendspringproject.exceptions.DuplicateCategoryException;
import com.example.backendspringproject.exceptions.ProductNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

public class ControllerAdvice {
    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorDto> handelProductNotFoundException(Exception e){
        ErrorDto errorDto = new ErrorDto();
        errorDto.setMessage(e.getMessage());

        ResponseEntity<ErrorDto> response = new ResponseEntity<>(errorDto, HttpStatus.NOT_FOUND);
        return response;

    }
    @ExceptionHandler(DuplicateCategoryException.class)
    public ResponseEntity<ErrorDto> handleDuplicateCategoryException(Exception e) {
        ErrorDto errorDTO = new ErrorDto();
        errorDTO.setMessage(e.getMessage());
        return new ResponseEntity<>(errorDTO, HttpStatus.CONFLICT);
    }
}
