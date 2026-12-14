package com.conciertos.conciertos_conectados_api.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail manejarNoEncontrado(RecursoNoEncontradoException ex, HttpServletRequest request) {
        return crearProblemDetail(
                HttpStatus.NOT_FOUND,
                "Recurso no encontrado",
                ex.getMessage(),
                "urn:conciertos:error:recurso-no-encontrado",
                request
        );
    }

    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail manejarConflicto(ConflictoException ex, HttpServletRequest request) {
        return crearProblemDetail(
                HttpStatus.CONFLICT,
                "Conflicto de estado o recurso",
                ex.getMessage(),
                "urn:conciertos:error:conflicto",
                request
        );
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail manejarReglaNegocio(ReglaNegocioException ex, HttpServletRequest request) {
        return crearProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Violación de regla de negocio",
                ex.getMessage(),
                "urn:conciertos:error:regla-negocio",
                request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail manejarValidacion(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errores.put(error.getField(), error.getDefaultMessage()));
        ProblemDetail problem = crearProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Error de validación",
                "Uno o más campos enviados no son válidos",
                "urn:conciertos:error:validacion",
                request
        );
        problem.setProperty("errores", errores);
        return problem;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail manejarConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(violation ->
                errores.put(violation.getPropertyPath().toString(), violation.getMessage()));
        ProblemDetail problem = crearProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Error de validación de parámetros",
                "Uno o más parámetros no cumplen las restricciones",
                "urn:conciertos:error:validacion-parametros",
                request
        );
        problem.setProperty("errores", errores);
        return problem;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ProblemDetail manejarSolicitudMalformada(Exception ex, HttpServletRequest request) {
        return crearProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Solicitud inválida",
                "El formato del cuerpo o de los parámetros de la solicitud es inválido",
                "urn:conciertos:error:solicitud-invalida",
                request
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail manejarIntegridadDatos(DataIntegrityViolationException ex, HttpServletRequest request) {
        return crearProblemDetail(
                HttpStatus.CONFLICT,
                "Error de integridad de datos",
                "La operación viola una restricción de unicidad, referencia o validación en la base de datos",
                "urn:conciertos:error:integridad-datos",
                request
        );
    }

    @ExceptionHandler(DataAccessException.class)
    public ProblemDetail manejarErrorBaseDatos(DataAccessException ex, HttpServletRequest request) {
        return crearProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error de acceso a datos",
                "Se produjo un error al comunicarse con la base de datos",
                "urn:conciertos:error:base-datos",
                request
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail manejarAutenticacion(AuthenticationException ex, HttpServletRequest request) {
        return crearProblemDetail(
                HttpStatus.UNAUTHORIZED,
                "No autenticado",
                "Credenciales inválidas o token de autenticación ausente o expirado",
                "urn:conciertos:error:no-autenticado",
                request
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail manejarAccesoDenegado(AccessDeniedException ex, HttpServletRequest request) {
        return crearProblemDetail(
                HttpStatus.FORBIDDEN,
                "Acceso denegado",
                "No tienes permisos suficientes para realizar esta operación",
                "urn:conciertos:error:acceso-denegado",
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail manejarErrorGeneral(Exception ex, HttpServletRequest request) {
        return crearProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor",
                "Ocurrió un error inesperado procesando la solicitud",
                "urn:conciertos:error:interno",
                request
        );
    }

    private ProblemDetail crearProblemDetail(
            HttpStatus status,
            String title,
            String detail,
            String type,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create(type));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
