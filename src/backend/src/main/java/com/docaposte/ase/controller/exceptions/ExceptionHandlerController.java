// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller.exceptions;

import java.util.List;

import com.github.sardine.impl.SardineException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.docaposte.ase.enums.ApiTypeError;
import com.docaposte.ase.exception.ApiError;
import com.docaposte.ase.exception.DefaultErrorsMessages;
import com.docaposte.ase.exception.ForbiddenException;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.exceptions.ErrorResponse;
import com.docaposte.ase.exceptions.GenericException;
import com.docaposte.ase.exceptions.document.DirectoryAlreadyExistException;
import com.docaposte.ase.exceptions.document.PathNotFoundException;
import com.docaposte.ase.exceptions.groupFolders.BadRequestArgumentsException;
import com.docaposte.ase.exceptions.groupFolders.ResourceAlreadyAssignException;
import com.docaposte.ase.exceptions.groupFolders.ResourceAlreadyExistException;
import com.docaposte.ase.exceptions.groupFolders.ResourceNotExistException;
import com.fasterxml.jackson.core.JsonProcessingException;

import jakarta.ws.rs.BadRequestException;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class ExceptionHandlerController {

    //Http Code 409 Conflict
    @ExceptionHandler(ResourceAlreadyExistException.class)
    public ResponseEntity<ErrorResponse> handleExistingException(ResourceAlreadyExistException e) {
        HttpStatus status = HttpStatus.CONFLICT;
        return new ResponseEntity<>(new ErrorResponse(e.getMessage()), status);
    }

    //Http Error Sardine
    @ExceptionHandler(SardineException.class)
    public ResponseEntity<ErrorResponse> handleExistingException(SardineException e) {
        log.error("Error with Web Dav request", e);
        return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatusCode.valueOf(e.getStatusCode()));
    }

    //Http Code 404 Group Folder Not Found
    @ExceptionHandler(ResourceNotExistException.class)
    public ResponseEntity<ErrorResponse> handleNotExistingException(ResourceNotExistException e) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        return new ResponseEntity<>(new ErrorResponse(e.getMessage()), status);
    }

    //Http Code 409 Already Assign
    @ExceptionHandler(ResourceAlreadyAssignException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyAssignException(ResourceAlreadyAssignException e) {
        HttpStatus status = HttpStatus.CONFLICT;
        return new ResponseEntity<>(new ErrorResponse(e.getMessage()), status);
    }

    //Http Code 400 Missing Element
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> badRequest(MethodArgumentNotValidException exception) {
        List<String> errorCause = exception.getFieldErrors()
                .stream()
                .map(field -> "Error with the field '" + field.getField() + "' of object '" + field.getObjectName() + "' : " + field.getDefaultMessage())
                .sorted()
                .toList();
        var error = new ApiError("Wrong request format");
        error.setTypeError(ApiTypeError.FIELD_VALIDATION);
        error.setCauses(errorCause);
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    //Folder
    //Http Code 404 Path Family Not Found
    @ExceptionHandler(PathNotFoundException.class)
    public ResponseEntity<ErrorResponse> pathNotFound(PathNotFoundException e) {
        log.error("PathNotFoundException : ", e);
        HttpStatus status = HttpStatus.NOT_FOUND;
        return new ResponseEntity<>(new ErrorResponse(e.getMessage()), status);
    }

    //Http Code 409 Directory exist
    @ExceptionHandler(DirectoryAlreadyExistException.class)
    public ResponseEntity<ErrorResponse> directoryAlreadyExist(DirectoryAlreadyExistException e) {
        log.error("DirectoryAlreadyExistException : ", e);
        HttpStatus status = HttpStatus.CONFLICT;
        return new ResponseEntity<>(new ErrorResponse(e.getMessage()), status);
    }

    //Http Code 400 Privileges Incorrect
    @ExceptionHandler(BadRequestArgumentsException.class)
    public ResponseEntity<ErrorResponse> badPrivileges(BadRequestArgumentsException e) {
        log.error(DefaultErrorsMessages.UNEXPECTED_ERROR.getMessage(), e);
        HttpStatus status = HttpStatus.BAD_REQUEST;
        return new ResponseEntity<>(new ErrorResponse(e.getMessage()), status);
    }

    @ExceptionHandler(KeycloakException.class)
    public ResponseEntity<ApiError> keycloakError(KeycloakException e) {
        log.error("KeycloakException ", e);
        var error = new ApiError(e.getMessage());
        error.setTypeError(ApiTypeError.KEYCLOAK);
        return new ResponseEntity<>(error, HttpStatus.valueOf(e.getStatus()));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiError> badRequestException(BadRequestException e) {
        log.error("BadRequestException ", e);
        var error = new ApiError(e.getMessage());
        error.setTypeError(ApiTypeError.FIELD_VALIDATION);
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> badRequestException(IllegalArgumentException e) {
        log.error("IllegalArgumentException ", e);
        var error = new ApiError(e.getMessage());
        error.setTypeError(ApiTypeError.FIELD_VALIDATION);
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> badRequestException(HttpMessageNotReadableException e) {
        log.error("HttpMessageNotReadableException ", e);
        var error = new ApiError(e.getMessage());
        error.setTypeError(ApiTypeError.FIELD_VALIDATION);
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(GenericException.class)
    public ResponseEntity<ApiError> badRequestException(GenericException e) {
        log.error("Generic exception ", e);
        var error = new ApiError(e.getMessage());
        error.setTypeError(ApiTypeError.GENERIC);
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApiError> badRequestException(ForbiddenException e) {
        log.error("Access denied for user", e);
        var error = new ApiError(e.getMessage());
        error.setTypeError(e.getType());
        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> wrongMediaType(HttpMediaTypeNotSupportedException e) {
        log.error(DefaultErrorsMessages.UNEXPECTED_ERROR.getMessage(), e);
        var error = new ApiError(e.getMessage());
        error.setTypeError(ApiTypeError.GENERIC);
        return new ResponseEntity<>(error, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> exception(Exception e) {
        log.error(DefaultErrorsMessages.UNEXPECTED_ERROR.getMessage(), e);
        var error = new ApiError(e.getMessage());
        error.setTypeError(ApiTypeError.GENERIC);
        return new ResponseEntity<>(error, HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(JsonProcessingException.class)
    public ResponseEntity<String> handleJsonProcessingException(JsonProcessingException ex) {
        return new ResponseEntity<>("Erreur de traitement JSON", HttpStatus.BAD_REQUEST);
    }
}
