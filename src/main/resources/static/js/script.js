const API_URL = "http://localhost:8081/api";
const USUARIO_ID = 1; // usuario que crea el backend al arrancar
const ESTADOS = ["PENDIENTE", "CONFIRMADO", "ENVIADO", "ENTREGADO", "CANCELADO"];

let productos = []; 
let categorias = []; 


function escaparHTML(texto) {
  return String(texto ?? "").replace(/[&<>"']/g, (c) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  })[c]);
}

function formatearPrecio(numero) {
  return Number(numero).toLocaleString("es-AR", { style: "currency", currency: "ARS" });
}

// "2027-03-04" -> "04/03/2027"
function formatearFecha(fechaISO) {
  return fechaISO ? fechaISO.split("-").reverse().join("/") : "";
}

// "2026-12-04T21:00:00" -> "04/12/2026, 21:00"
function formatearFechaHora(fechaISO) {
  return new Date(fechaISO).toLocaleString("es-AR", {
    day: "2-digit", month: "2-digit", year: "numeric", hour: "2-digit", minute: "2-digit",
  });
}

// Imagen del producto; si no tiene, un recuadro "Sin imagen"
function foto(url, nombre, clase = "") {
  if (!url) return `<div class="sin-imagen ${clase}">Sin imagen</div>`;
  return `<img src="${escaparHTML(url)}" class="${clase}" alt="${escaparHTML(nombre)}">`;
}

// Si una imagen no carga (URL rota), se reemplaza por el recuadro "Sin imagen"
document.addEventListener("error", (e) => {
  const img = e.target;
  if (img.tagName === "IMG") {
    const recuadro = document.createElement("div");
    recuadro.className = "sin-imagen " + img.className;
    recuadro.textContent = "Sin imagen";
    img.replaceWith(recuadro);
  }
}, true);


async function pedirAPI(ruta, opciones = {}) {
  let respuesta;
  try {
    respuesta = await fetch(API_URL + ruta, {
      headers: { "Content-Type": "application/json" },
      ...opciones,
    });
  } catch {
    throw new Error("No se pudo conectar con la API. ¿Está corriendo el backend?");
  }
  if (respuesta.status === 204) return null;
  const datos = await respuesta.json().catch(() => null);
  if (!respuesta.ok) {
    throw new Error(datos?.error || `Error ${respuesta.status}`);
  }
  return datos;
}

function mostrarMensaje(texto, tipo = "success") {
  const alerta = document.createElement("div");
  alerta.className = `alert alert-${tipo} alert-dismissible fade show shadow`;
  alerta.innerHTML = `${escaparHTML(texto)}
    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>`;
  document.getElementById("mensajes").appendChild(alerta);
  setTimeout(() => alerta.remove(), 5000);
}

function marcarError(idCampo, mensaje) {
  const campo = document.getElementById(idCampo);
  campo.classList.add("is-invalid");
  campo.focus();
  mostrarMensaje(mensaje, "danger");
}

function limpiarErrores(form) {
  form.querySelectorAll(".is-invalid").forEach((campo) => campo.classList.remove("is-invalid"));
  document.querySelectorAll("#mensajes .alert-danger").forEach((alerta) => alerta.remove());
}

// ================== CATEGORÍAS ==================

async function cargarCategorias() {
  try {
    categorias = await pedirAPI("/categorias");
    const opciones = categorias
      .map((c) => `<option value="${c.id}">${escaparHTML(c.nombre)}</option>`)
      .join("");

    const filtro = document.getElementById("filtro-categoria");
    const elegido = filtro.value;
    filtro.innerHTML = '<option value="">Todas las categorías</option>' + opciones;
    filtro.value = elegido;
    document.getElementById("producto-categoria").innerHTML =
      '<option value="">Sin categoría</option>' + opciones;

    mostrarCategorias();
  } catch (error) {
    document.getElementById("categorias-container").innerHTML =
      `<p class="text-center text-muted">${escaparHTML(error.message)}</p>`;
  }
}

function mostrarCategorias() {
  const contenedor = document.getElementById("categorias-container");

  if (categorias.length === 0) {
    contenedor.innerHTML = '<p class="text-center text-muted">Todavía no hay categorías.</p>';
    return;
  }

  contenedor.innerHTML = categorias.map((c) => `
    <article class="card categoria-card">
      <div class="card-body">
        <h5 class="card-title">${escaparHTML(c.nombre)}</h5>
        <div class="d-flex gap-2">
          <button class="btn btn-sm btn-tienda" data-categoria="ver" data-id="${c.id}">Ver productos</button>
          <button class="btn btn-sm btn-outline-danger" data-categoria="eliminar" data-id="${c.id}">Eliminar</button>
        </div>
      </div>
    </article>`).join("");
}

async function agregarCategoria(evento) {
  evento.preventDefault();
  limpiarErrores(evento.target);
  const nombre = document.getElementById("categoria-nombre").value.trim();

  if (!nombre) {
    marcarError("categoria-nombre", "Escribí el nombre de la categoría.");
    return;
  }

  try {
    await pedirAPI("/categorias", { method: "POST", body: JSON.stringify({ nombre }) });
    evento.target.reset();
    mostrarMensaje(`Categoría "${nombre}" agregada.`);
    cargarCategorias();
  } catch (error) {
    mostrarMensaje(error.message, "danger");
  }
}

async function eliminarCategoria(categoria) {
  if (!confirm(`¿Eliminar la categoría "${categoria.nombre}"?`)) return;
  try {
    await pedirAPI(`/categorias/${categoria.id}`, { method: "DELETE" });
    mostrarMensaje(`Categoría "${categoria.nombre}" eliminada.`);
    const filtro = document.getElementById("filtro-categoria");
    if (filtro.value === String(categoria.id)) filtro.value = "";
    cargarCategorias();
    cargarProductos();
  } catch (error) {
    mostrarMensaje("No se puede eliminar: la categoría todavía tiene productos.", "danger");
  }
}

function verProductosDeCategoria(categoria) {
  document.getElementById("buscador").value = "";
  document.getElementById("filtro-categoria").value = categoria.id;
  cargarProductos();
  document.getElementById("productos").scrollIntoView({ behavior: "smooth" });
}

// ================== PRODUCTOS ==================

async function cargarProductos() {
  const nombre = document.getElementById("buscador").value.trim();
  const categoria = document.getElementById("filtro-categoria").value;

  // Si se escribió un número, primero se busca por ID: GET /api/productos/{id}
  if (/^\d+$/.test(nombre)) {
    try {
      productos = [await pedirAPI(`/productos/${nombre}`)];
      mostrarProductos();
      return;
    } catch {
      // No hay producto con ese ID: se sigue buscando por nombre (ej. "1984")
    }
  }

  let ruta = "/productos";
  if (nombre) {
    ruta += "?nombre=" + encodeURIComponent(nombre);
  } else if (categoria) {
    ruta += "?categoria=" + categoria;
  }

  try {
    productos = await pedirAPI(ruta);
    mostrarProductos();
  } catch (error) {
    productos = [];
    document.getElementById("productos-container").innerHTML =
      `<p class="text-center text-muted">${escaparHTML(error.message)}</p>`;
  }
}

function mostrarProductos() {
  const contenedor = document.getElementById("productos-container");

  if (productos.length === 0) {
    contenedor.innerHTML = '<p class="text-center text-muted">No se encontraron productos.</p>';
    return;
  }

  contenedor.innerHTML = productos.map((p) => {
    const sinStock = p.stock === 0;

    let extra = "";
    if (p.tipo === "BEBIDA") {
      extra = `<p class="detalle">Volumen: ${p.volumenLitros} L</p>`;
    } else if (p.tipo === "COMIDA") {
      extra = `<p class="detalle ${p.vencido ? "text-danger" : ""}">
        Vence: ${formatearFecha(p.fechaVencimiento)}${p.vencido ? " (vencido)" : ""}</p>`;
    }

    let stock;
    if (sinStock) {
      stock = '<span class="badge bg-secondary">Sin stock</span>';
    } else if (p.stock <= 3) {
      stock = `<span class="badge badge-ultimas">¡Últimas ${p.stock} unidades!</span>`;
    } else {
      stock = `<span class="stock">Stock: ${p.stock}</span>`;
    }

    return `
      <article class="card producto">
        ${foto(p.imagenUrl, p.nombre, "card-img-top")}
        <div class="card-body d-flex flex-column">
          <div class="d-flex justify-content-between align-items-start gap-2">
            ${p.categoria ? `<span class="categoria">${escaparHTML(p.categoria.nombre)}</span>` : "<span></span>"}
            <span class="id-producto">ID ${p.id}</span>
          </div>
          <h5 class="card-title">${escaparHTML(p.nombre)}</h5>
          <p class="card-text descripcion">${escaparHTML(p.descripcion)}</p>
          ${extra}
          <div class="mt-auto">
            <p class="precio">${formatearPrecio(p.precio)}</p>
            <p class="mb-2">${stock}</p>
            <button class="btn btn-tienda w-100" data-accion="agregar" data-id="${p.id}"
                    ${sinStock ? "disabled" : ""}>Agregar al carrito</button>
            <div class="acciones-admin">
              <button class="btn btn-sm btn-outline-secondary" data-accion="editar" data-id="${p.id}">Editar</button>
              <button class="btn btn-sm btn-outline-danger" data-accion="eliminar" data-id="${p.id}">Eliminar</button>
            </div>
          </div>
        </div>
      </article>`;
  }).join("");
}

async function eliminarProducto(producto) {
  if (!confirm(`¿Eliminar "${producto.nombre}"? Esta acción no se puede deshacer.`)) return;
  try {
    await pedirAPI(`/productos/${producto.id}`, { method: "DELETE" });
    guardarCarrito(leerCarrito().filter((item) => item.id !== producto.id));
    mostrarMensaje(`"${producto.nombre}" fue eliminado.`);
    cargarProductos();
  } catch (error) {
    mostrarMensaje(error.message, "danger");
  }
}

// ================== FORMULARIO AGREGAR / EDITAR ==================

const productoModal = new bootstrap.Modal(document.getElementById("productoModal"));

function mostrarCamposSegunTipo() {
  const tipo = document.getElementById("producto-tipo").value;
  document.querySelector(".campo-bebida").style.display = tipo === "BEBIDA" ? "block" : "none";
  document.querySelector(".campo-comida").style.display = tipo === "COMIDA" ? "block" : "none";
  document.getElementById("producto-volumen").required = tipo === "BEBIDA";
  document.getElementById("producto-vencimiento").required = tipo === "COMIDA";
}

// Sin producto: formulario vacío para agregar. Con producto: precargado para editar.
function abrirFormulario(producto = null) {
  const form = document.getElementById("producto-form");
  form.reset();
  limpiarErrores(form);
  form.dataset.id = producto ? producto.id : "";
  document.getElementById("producto-modal-titulo").textContent =
    producto ? `Editar: ${producto.nombre}` : "Agregar producto";

  const tipo = document.getElementById("producto-tipo");
  tipo.value = producto ? producto.tipo : "GENERAL";
  tipo.disabled = producto !== null; // el tipo no se cambia al editar

  if (producto) {
    document.getElementById("producto-nombre").value = producto.nombre;
    document.getElementById("producto-descripcion").value = producto.descripcion || "";
    document.getElementById("producto-precio").value = producto.precio;
    document.getElementById("producto-stock").value = producto.stock;
    document.getElementById("producto-categoria").value = producto.categoria ? producto.categoria.id : "";
    document.getElementById("producto-imagen").value = producto.imagenUrl || "";
    document.getElementById("producto-volumen").value = producto.volumenLitros || "";
    document.getElementById("producto-vencimiento").value = producto.fechaVencimiento || "";
  }

  mostrarCamposSegunTipo();
  productoModal.show();
}

// Revisa los datos del formulario. Si algo está mal, marca el campo y devuelve false.
function validarProducto(tipo) {
  const valor = (id) => document.getElementById(id).value.trim();

  if (!valor("producto-nombre")) {
    marcarError("producto-nombre", "El nombre es obligatorio.");
    return false;
  }
  if (valor("producto-precio") === "" || !(Number(valor("producto-precio")) > 0)) {
    marcarError("producto-precio", "El precio debe ser un número mayor a 0.");
    return false;
  }
  const stock = Number(valor("producto-stock"));
  if (valor("producto-stock") === "" || !Number.isInteger(stock) || stock < 0) {
    marcarError("producto-stock", "El stock debe ser un número entero, 0 o mayor.");
    return false;
  }
  if (!document.getElementById("producto-imagen").checkValidity()) {
    marcarError("producto-imagen", "La URL de la imagen no es válida (tiene que empezar con http:// o https://).");
    return false;
  }
  if (tipo === "BEBIDA" && !(Number(valor("producto-volumen")) > 0)) {
    marcarError("producto-volumen", "El volumen debe ser un número mayor a 0.");
    return false;
  }
  if (tipo === "COMIDA" && !valor("producto-vencimiento")) {
    marcarError("producto-vencimiento", "La fecha de vencimiento es obligatoria.");
    return false;
  }
  return true;
}

async function guardarProducto(evento) {
  evento.preventDefault();
  const form = evento.target;
  const id = form.dataset.id;
  const tipo = document.getElementById("producto-tipo").value;
  const categoriaId = document.getElementById("producto-categoria").value;

  limpiarErrores(form);
  if (!validarProducto(tipo)) return;

  const datos = {
    tipo: tipo,
    nombre: document.getElementById("producto-nombre").value.trim(),
    descripcion: document.getElementById("producto-descripcion").value.trim(),
    precio: Number(document.getElementById("producto-precio").value),
    stock: Number(document.getElementById("producto-stock").value),
    imagenUrl: document.getElementById("producto-imagen").value.trim() || null,
    categoria: categoriaId ? { id: Number(categoriaId) } : null,
  };
  if (tipo === "BEBIDA") {
    datos.volumenLitros = Number(document.getElementById("producto-volumen").value);
  } else if (tipo === "COMIDA") {
    datos.fechaVencimiento = document.getElementById("producto-vencimiento").value;
  }

  try {
    // POST para crear, PUT para actualizar
    await pedirAPI(id ? `/productos/${id}` : "/productos", {
      method: id ? "PUT" : "POST",
      body: JSON.stringify(datos),
    });
    productoModal.hide();
    mostrarMensaje(id ? "Producto actualizado." : "Producto agregado.");
    cargarProductos();
  } catch (error) {
    mostrarMensaje(error.message, "danger");
  }
}

// ================== CARRITO ==================

function leerCarrito() {
  try {
    return JSON.parse(localStorage.getItem("carrito")) || [];
  } catch {
    return [];
  }
}

function guardarCarrito(carrito) {
  localStorage.setItem("carrito", JSON.stringify(carrito));
  actualizarCarrito();
}

function stockDisponible(id) {
  const producto = productos.find((p) => p.id === id);
  return producto ? producto.stock : Infinity;
}

function agregarAlCarrito(producto, boton) {
  const carrito = leerCarrito();
  const item = carrito.find((i) => i.id === producto.id);
  const enCarrito = item ? item.cantidad : 0;

  if (enCarrito + 1 > producto.stock) {
    mostrarMensaje(`No hay más stock de "${producto.nombre}".`, "warning");
    return;
  }

  if (item) {
    item.cantidad++;
  } else {
    carrito.push({
      id: producto.id,
      nombre: producto.nombre,
      precio: producto.precio,
      imagen: producto.imagenUrl,
      cantidad: 1,
    });
  }
  guardarCarrito(carrito);

  boton.textContent = "¡Agregado!";
  boton.disabled = true;
  setTimeout(() => {
    boton.textContent = "Agregar al carrito";
    boton.disabled = false;
  }, 1000);
}

function cambiarCantidad(id, cambio) {
  const carrito = leerCarrito();
  const item = carrito.find((i) => i.id === id);
  if (!item) return;

  const nueva = item.cantidad + cambio;
  if (nueva > stockDisponible(id)) {
    mostrarMensaje(`No hay más stock de "${item.nombre}".`, "warning");
    return;
  }
  if (nueva <= 0) {
    guardarCarrito(carrito.filter((i) => i.id !== id));
  } else {
    item.cantidad = nueva;
    guardarCarrito(carrito);
  }
}

function actualizarCarrito() {
  const carrito = leerCarrito();
  const lista = document.getElementById("carrito-items");
  let total = 0;
  let unidades = 0;

  if (carrito.length === 0) {
    lista.innerHTML = '<li class="text-center text-muted">Tu carrito está vacío</li>';
  } else {
    lista.innerHTML = carrito.map((item) => {
      const subtotal = item.precio * item.cantidad;
      total += subtotal;
      unidades += item.cantidad;
      return `
        <li class="cart-item">
          ${foto(item.imagen, item.nombre)}
          <div class="flex-grow-1">
            <p class="cart-item-title">${escaparHTML(item.nombre)}</p>
            <p class="cart-item-info">${formatearPrecio(item.precio)} c/u</p>
            <div class="d-flex align-items-center gap-2">
              <button class="btn btn-sm btn-outline-secondary" data-carrito="restar" data-id="${item.id}">−</button>
              <strong>${item.cantidad}</strong>
              <button class="btn btn-sm btn-outline-secondary" data-carrito="sumar" data-id="${item.id}">+</button>
              <span class="ms-auto cart-item-price">${formatearPrecio(subtotal)}</span>
            </div>
          </div>
        </li>`;
    }).join("");
  }

  document.getElementById("carrito-total").textContent = formatearPrecio(total);
  document.getElementById("cart-counter").textContent = unidades;
  document.getElementById("cart-counter-nav").textContent = unidades;
  document.getElementById("realizar-compra").disabled = carrito.length === 0;
}

function abrirCarrito() {
  document.getElementById("cart-sidebar").classList.add("abierto");
  document.getElementById("cart-overlay").classList.add("active");
}

function cerrarCarrito() {
  document.getElementById("cart-sidebar").classList.remove("abierto");
  document.getElementById("cart-overlay").classList.remove("active");
}

// ================== PEDIDOS ==================

async function realizarCompra() {
  const carrito = leerCarrito();
  if (carrito.length === 0) return;

  const boton = document.getElementById("realizar-compra");
  boton.disabled = true;

  try {
    // POST /api/pedidos -> el backend valida stock, lo descuenta y crea el pedido PENDIENTE
    const pedido = await pedirAPI("/pedidos", {
      method: "POST",
      body: JSON.stringify({
        usuarioId: USUARIO_ID,
        items: carrito.map((item) => ({ productoId: item.id, cantidad: item.cantidad })),
      }),
    });

    guardarCarrito([]);
    cerrarCarrito();
    document.getElementById("modal-pedido-id").textContent = pedido.id;
    document.getElementById("modal-total").textContent = formatearPrecio(pedido.total);
    new bootstrap.Modal(document.getElementById("compraExitosaModal")).show();

    cargarProductos(); // el stock cambió
    cargarPedidos();
  } catch (error) {
    // Por ejemplo, el 400 de StockInsuficienteException
    mostrarMensaje(error.message, "danger");
  } finally {
    actualizarCarrito();
  }
}

async function cargarPedidos() {
  const contenedor = document.getElementById("pedidos-container");

  try {
    const pedidos = await pedirAPI(`/usuarios/${USUARIO_ID}/pedidos`);

    if (pedidos.length === 0) {
      contenedor.innerHTML = '<p class="text-center text-muted">Todavía no hiciste pedidos.</p>';
      return;
    }

    contenedor.innerHTML = pedidos.map((pedido) => {
      const finalizado = pedido.estado === "CANCELADO" || pedido.estado === "ENTREGADO";
      const lineas = pedido.lineas.map((l) => `
        <li>${escaparHTML(l.producto.nombre)} × ${l.cantidad}
          <span class="text-muted">(${formatearPrecio(l.precioUnitario)} c/u)</span>
          — ${formatearPrecio(l.subtotal)}</li>`).join("");
      const opciones = ESTADOS.map((e) =>
        `<option value="${e}" ${e === pedido.estado ? "selected" : ""}>${e}</option>`).join("");

      return `
        <article class="card pedido mb-3">
          <div class="card-body">
            <div class="d-flex justify-content-between align-items-center flex-wrap gap-2">
              <h5 class="m-0">Pedido #${pedido.id}</h5>
              <span class="badge estado estado-${pedido.estado.toLowerCase()}">${pedido.estado}</span>
            </div>
            <p class="text-muted small mb-2">${formatearFechaHora(pedido.fecha)}</p>
            <ul class="mb-2">${lineas}</ul>
            <p class="fw-bold mb-2">Total: ${formatearPrecio(pedido.total)}</p>
            ${finalizado ? "" : `
              <div class="d-flex align-items-center gap-2">
                <label class="small" for="estado-${pedido.id}">Cambiar estado:</label>
                <select id="estado-${pedido.id}" class="form-select form-select-sm w-auto"
                        data-pedido="${pedido.id}">${opciones}</select>
              </div>`}
          </div>
        </article>`;
    }).join("");
  } catch (error) {
    contenedor.innerHTML = `<p class="text-center text-muted">${escaparHTML(error.message)}</p>`;
  }
}

async function cambiarEstado(select) {
  const id = select.dataset.pedido;
  const estado = select.value;

  if (estado === "CANCELADO" && !confirm(`¿Cancelar el pedido #${id}? El stock vuelve a los productos.`)) {
    cargarPedidos(); // vuelve el select al estado anterior
    return;
  }

  try {
    await pedirAPI(`/pedidos/${id}/estado`, { method: "PATCH", body: JSON.stringify({ estado }) });
    mostrarMensaje(`Pedido #${id}: ${estado}`);
    cargarProductos(); // si se canceló, cambió el stock
  } catch (error) {
    mostrarMensaje(error.message, "danger");
  }
  cargarPedidos();
}

// ================== EVENTOS ==================

document.addEventListener("DOMContentLoaded", () => {
  cargarCategorias();
  cargarProductos();
  cargarPedidos();
  actualizarCarrito();

  // Búsqueda: espera a que el usuario deje de tipear
  let espera;
  document.getElementById("buscador").addEventListener("input", () => {
    clearTimeout(espera);
    espera = setTimeout(cargarProductos, 300);
  });
  document.getElementById("filtro-categoria").addEventListener("change", () => {
    document.getElementById("buscador").value = "";
    cargarProductos();
  });

  // Botones de las tarjetas de producto
  document.getElementById("productos-container").addEventListener("click", (e) => {
    const boton = e.target.closest("button[data-accion]");
    if (!boton) return;
    const producto = productos.find((p) => p.id === Number(boton.dataset.id));
    if (!producto) return;

    if (boton.dataset.accion === "agregar") agregarAlCarrito(producto, boton);
    else if (boton.dataset.accion === "editar") abrirFormulario(producto);
    else if (boton.dataset.accion === "eliminar") eliminarProducto(producto);
  });

  // Botones + y − del carrito
  document.getElementById("carrito-items").addEventListener("click", (e) => {
    const boton = e.target.closest("button[data-carrito]");
    if (!boton) return;
    cambiarCantidad(Number(boton.dataset.id), boton.dataset.carrito === "sumar" ? 1 : -1);
  });

  // Categorías
  document.getElementById("categoria-form").addEventListener("submit", agregarCategoria);
  document.getElementById("categorias-container").addEventListener("click", (e) => {
    const boton = e.target.closest("button[data-categoria]");
    if (!boton) return;
    const categoria = categorias.find((c) => c.id === Number(boton.dataset.id));
    if (!categoria) return;
    if (boton.dataset.categoria === "ver") verProductosDeCategoria(categoria);
    else eliminarCategoria(categoria);
  });

  // Cambio de estado de un pedido
  document.getElementById("pedidos-container").addEventListener("change", (e) => {
    if (e.target.matches("select[data-pedido]")) cambiarEstado(e.target);
  });

  // Carrito
  document.getElementById("abrir-carrito").addEventListener("click", (e) => {
    e.preventDefault();
    abrirCarrito();
  });
  document.getElementById("cerrar-carrito").addEventListener("click", cerrarCarrito);
  document.getElementById("cart-overlay").addEventListener("click", cerrarCarrito);
  document.getElementById("vaciar-carrito").addEventListener("click", () => guardarCarrito([]));
  document.getElementById("realizar-compra").addEventListener("click", realizarCompra);

  // Formulario de producto
  document.getElementById("abrir-formulario").addEventListener("click", (e) => {
    e.preventDefault();
    abrirFormulario();
  });
  document.getElementById("producto-tipo").addEventListener("change", mostrarCamposSegunTipo);

  // Al corregir un campo marcado en rojo, se le quita la marca
  document.querySelectorAll("#producto-form, #categoria-form").forEach((form) => {
    form.addEventListener("input", (e) => e.target.classList.remove("is-invalid"));
  });
  document.getElementById("producto-form").addEventListener("submit", guardarProducto);
});