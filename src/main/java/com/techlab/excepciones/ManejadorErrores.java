package com.techlab.excepciones;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Convierte las excepciones en respuestas HTTP con un JSON {"error": "mensaje"}
@RestControllerAdvice
public class ManejadorErrores {

	@ExceptionHandler(RecursoNoEncontradoException.class)
	public ResponseEntity<Map<String, String>> noEncontrado(RecursoNoEncontradoException e) {
		return error(HttpStatus.NOT_FOUND, e.getMessage());
	}

	@ExceptionHandler(StockInsuficienteException.class)
	public ResponseEntity<Map<String, String>> stockInsuficiente(StockInsuficienteException e) {
		return error(HttpStatus.BAD_REQUEST, e.getMessage());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, String>> argumentoInvalido(IllegalArgumentException e) {
		return error(HttpStatus.BAD_REQUEST, e.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> validacion(MethodArgumentNotValidException e) {
		String mensaje = e.getBindingResult().getFieldErrors().stream()
				.map(fe -> fe.getDefaultMessage())
				.collect(Collectors.joining(" "));
		return error(HttpStatus.BAD_REQUEST, mensaje);
	}

	// JSON mal formado, o un setter que lanzó IllegalArgumentException al leer el JSON
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, String>> jsonInvalido(HttpMessageNotReadableException e) {
		Throwable causa = e;
		while (causa != null) {
			if (causa instanceof IllegalArgumentException) {
				return error(HttpStatus.BAD_REQUEST, causa.getMessage());
			}
			causa = causa.getCause();
		}
		return error(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es un JSON válido.");
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, String>> integridad(DataIntegrityViolationException e) {
		return error(HttpStatus.CONFLICT,
				"La operación no se puede realizar: el registro está en uso o ya existe.");
	}

	private ResponseEntity<Map<String, String>> error(HttpStatus estado, String mensaje) {
		return ResponseEntity.status(estado).body(Map.of("error", mensaje));
	}
}