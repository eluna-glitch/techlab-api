package com.techlab.productos;

import com.fasterxml.jackson.annotation.JsonTypeName;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@DiscriminatorValue("BEBIDA")
@JsonTypeName("BEBIDA")
public class Bebida extends Producto {

	@NotNull(message = "El volumen es obligatorio para una bebida.")
	@Positive(message = "El volumen debe ser mayor a 0.")
	private Double volumenLitros;

	public Bebida() {
	}

	public Bebida(String nombre, double precio, int stock, double volumenLitros) {
		super(nombre, precio, stock);
		setVolumenLitros(volumenLitros);
	}

	public Double getVolumenLitros() {
		return volumenLitros;
	}

	public void setVolumenLitros(Double volumenLitros) {
		if (volumenLitros == null || volumenLitros <= 0) {
			throw new IllegalArgumentException("El volumen debe ser mayor a 0.");
		}
		this.volumenLitros = volumenLitros;
	}

	public double precioPorLitro() {
		return getPrecio() / volumenLitros;
	}

	@Override
	public String toString() {
		String texto = super.toString() + "\n" +
				"Volumen: " + volumenLitros + " L";
		if (volumenLitros >= 1.5) {
			texto += " (tamaño familiar)";
		}
		return texto;
	}
}