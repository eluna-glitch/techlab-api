package com.techlab.productos;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;

@Entity
@DiscriminatorValue("COMIDA")
@JsonTypeName("COMIDA")
public class Comida extends Producto {

	@NotNull(message = "La fecha de vencimiento es obligatoria para una comida.")
	private LocalDate fechaVencimiento;

	public Comida() {
	}

	public Comida(String nombre, double precio, int stock, LocalDate fechaVencimiento) {
		super(nombre, precio, stock);
		setFechaVencimiento(fechaVencimiento);
	}

	public LocalDate getFechaVencimiento() {
		return fechaVencimiento;
	}

	public void setFechaVencimiento(LocalDate fechaVencimiento) {
		if (fechaVencimiento == null) {
			throw new IllegalArgumentException("La fecha de vencimiento es obligatoria.");
		}
		this.fechaVencimiento = fechaVencimiento;
	}

	// Aparece en el JSON como "vencido": true/false
	@JsonProperty(value = "vencido", access = JsonProperty.Access.READ_ONLY)
	public boolean estaVencido() {
		return LocalDate.now().isAfter(fechaVencimiento);
	}

	@Override
	public String toString() {
		String texto = super.toString() + "\n" +
				"Vence: " + fechaVencimiento;
		if (estaVencido()) {
			texto += " (VENCIDO)";
		}
		return texto;
	}
}