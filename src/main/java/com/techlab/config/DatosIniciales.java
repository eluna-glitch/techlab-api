package com.techlab.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.techlab.categorias.Categoria;
import com.techlab.categorias.CategoriaRepository;
import com.techlab.productos.Bebida;
import com.techlab.productos.Comida;
import com.techlab.productos.Producto;
import com.techlab.productos.ProductoRepository;
import com.techlab.usuarios.Usuario;
import com.techlab.usuarios.UsuarioRepository;

// Carga datos de ejemplo la primera vez que arranca (si la base está vacía)
@Component
public class DatosIniciales implements CommandLineRunner {

	private final CategoriaRepository categoriaRepository;
	private final ProductoRepository productoRepository;
	private final UsuarioRepository usuarioRepository;

	public DatosIniciales(CategoriaRepository categoriaRepository, ProductoRepository productoRepository,
			UsuarioRepository usuarioRepository) {
		this.categoriaRepository = categoriaRepository;
		this.productoRepository = productoRepository;
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	public void run(String... args) {
		if (categoriaRepository.count() > 0) {
			return;
		}

		Categoria clasicos = categoriaRepository.save(new Categoria("Clásicos argentinos"));
		Categoria novelas = categoriaRepository.save(new Categoria("Novelas"));
		Categoria infantiles = categoriaRepository.save(new Categoria("Infantiles"));
		Categoria cafeteria = categoriaRepository.save(new Categoria("Cafetería"));

		usuarioRepository.save(new Usuario("Usuario Demo", "demo@tintaycafe.com"));

		libro("Martín Fierro", "José Hernández. El poema gauchesco por excelencia.", 12500, 8, clasicos,
				"https://editorialelateneo.com.ar/imagenes/productos/MARTIN-FIERRO_Jose-Hernandez-TAPA-BAJA.jpg");
		libro("Facundo", "Domingo F. Sarmiento. Civilización y barbarie.", 14000, 5, clasicos,
				"https://cdn.livriz.com/media/mediaspace/F9AFB48D-741D-4834-B760-F59344EEFF34/4/658167c6-2e9e-478e-8b5e-5351b325b066/9786313130504.jpg");
		libro("Don Quijote de la Mancha", "Miguel de Cervantes. Edición completa.", 28900, 4, novelas,
				"https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQOI8hIc05e3hoIgUAAfTNh_kZzhMhMUlvWt3t0Bny37g7YzqJf1N79lbU&s=10");
		libro("Orgullo y prejuicio", "Jane Austen. Un clásico de la novela inglesa.", 16500, 6, novelas,
				"https://www.edicontinente.com.ar/image/titulos/9788491051329.jpg");
		libro("Cuentos de la selva", "Horacio Quiroga. Cuentos para chicos.", 9800, 10, infantiles,
				"https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQxnFKR_YBpOa7ELHQdNlZCqwo_SqpWuRLCub7PbIEEWBybOOmw4ardxcnn&s=10");
		libro("Alicia en el país de las maravillas", "Lewis Carroll. Edición ilustrada.", 11200, 2, infantiles,
				"https://images.cdn1.buscalibre.com/fit-in/360x360/42/7f/427f18ddc9cb21b5d943a63517df875a.jpg");

		Bebida cafe = new Bebida("Café con leche", 3200, 50, 0.3);
		cafe.setDescripcion("Café de especialidad con leche espumada.");
		guardar(cafe, cafeteria, "https://i.blogs.es/421374/cafe-con-leche2/840_560.jpg");

		Bebida submarino = new Bebida("Submarino", 3800, 40, 0.35);
		submarino.setDescripcion("Leche caliente con barra de chocolate.");
		guardar(submarino, cafeteria,
				"https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTqV9mM8YoWuZhNs1isBJ4Q9RHTY1XkZDZTwNGIFk7O1g&s=10");

		Comida medialunas = new Comida("Medialunas x3", 2900, 20, LocalDate.now().plusDays(3));
		medialunas.setDescripcion("Medialunas de manteca del día.");
		guardar(medialunas, cafeteria,
				"https://http2.mlstatic.com/D_NQ_NP_940468-MLA92864602582_092025-O.webp");

		Comida budin = new Comida("Budín de limón", 4500, 6, LocalDate.now().plusDays(10));
		budin.setDescripcion("Porción de budín casero con glaseado.");
		guardar(budin, cafeteria,
				"https://resizer.glanacion.com/resizer/v2/budin-de-limon-facil-y-MVABUQJ4TJEYDM45JXAME4NN3I.jpg?auth=3cb8ecc14d2534b0d1a9ef6a6e5ca6cfd0dd14c17174a9204b8b198d2159850f&width=768&height=511&quality=70&smart=true");
	}

	private void libro(String nombre, String descripcion, double precio, int stock, Categoria categoria,
			String imagenUrl) {
		Producto libro = new Producto(nombre, precio, stock);
		libro.setDescripcion(descripcion);
		guardar(libro, categoria, imagenUrl);
	}

	private void guardar(Producto producto, Categoria categoria, String imagenUrl) {
		producto.setCategoria(categoria);
		producto.setImagenUrl(imagenUrl);
		productoRepository.save(producto);
	}
}
