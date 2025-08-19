import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Libro {
    private String titulo;
    private String autor;
    private Integer codigo;
    private boolean disponible;

    public Libro(String titulo, String autor, Integer codigo) {
        this.titulo = titulo;
        this.autor = autor;
        this.codigo = codigo;
        this.disponible = true;
    }

    public void mostrarDatos() {
        System.out.println("[" + codigo + "] " + titulo + " - " + autor + (disponible ? " Disponible" : " Prestado"));
    }

    public void marcarPrestado() { this.disponible = false; }
    public void marcarDisponible() { this.disponible = true; }
    public Integer getCodigo() { return codigo; }
    public boolean isDisponible() { return disponible; }
    public String getTitulo() { return titulo; }
}

class Usuario {
    private String nombre;
    private Integer idUsuario;
    private List<Libro> librosPrestados;

    public Usuario(String nombre, Integer idUsuario) {
        this.nombre = nombre;
        this.idUsuario = idUsuario;
        this.librosPrestados = new ArrayList<>();
    }

    public boolean prestarLibro(Libro libro) {
        if (librosPrestados.size() < 3) {
            librosPrestados.add(libro);
            return true;
        }
        return false;
    }

    public void devolverLibro(Libro libro) {
        librosPrestados.remove(libro);
    }

    public Integer getIdUsuario() { return idUsuario; }
    public String getNombre() { return nombre; }

    public void mostrarDatos() {
        System.out.println("Usuario: " + nombre + " ID: " + idUsuario);
        System.out.println("Libros  que han sido prestados:");
        if (librosPrestados.isEmpty()) {
            System.out.println(" Ninguno");
        } else {
            for (Libro l : librosPrestados) {
                System.out.println(" - " + l.getTitulo());
            }
        }
    }
}

class Prestamo {
    private Libro libro;
    private Usuario usuario;
    private LocalDate fechaInicio;
    private LocalDate fechaLimite;
    private LocalDate fechaEntrega;
    private int multa;

    public Prestamo(Libro libro, Usuario usuario, int diasPrestamo) {
        this.libro = libro;
        this.usuario = usuario;
        this.fechaInicio = LocalDate.now();
        this.fechaLimite = fechaInicio.plusDays(diasPrestamo);
        this.fechaEntrega = null;
        this.multa = 0;
    }

    public void devolver() {
        this.fechaEntrega = LocalDate.now();
        if (fechaEntrega.isAfter(fechaLimite)) {
            long diasRetraso = ChronoUnit.DAYS.between(fechaLimite, fechaEntrega);
            multa = (int) diasRetraso * 1000;
        }
        libro.marcarDisponible();
        usuario.devolverLibro(libro);
    }

    public int getMulta() { return multa; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public Libro getLibro() { return libro; }
    public Usuario getUsuario() { return usuario; }
}

class Biblioteca {
    private List<Libro> listaLibros;
    private List<Usuario> listaUsuarios;
    private List<Prestamo> historial;

    public Biblioteca() {
        listaLibros = new ArrayList<>();
        listaUsuarios = new ArrayList<>();
        historial = new ArrayList<>();
    }

    public void agregarLibro(Libro libro) { listaLibros.add(libro); }
    public void registrarUsuario(Usuario usuario) { listaUsuarios.add(usuario); }

    public Libro buscarLibro(Integer codigo) {
        for (Libro libro : listaLibros) {
            if (libro.getCodigo().equals(codigo)) return libro;
        }
        return null;
    }

    public Usuario buscarUsuario(Integer idUsuario) {
        for (Usuario usuario : listaUsuarios) {
            if (usuario.getIdUsuario().equals(idUsuario)) return usuario;
        }
        return null;
    }

    public void prestarLibro(Integer codigoLibro, Integer idUsuario, int diasPrestamo) {
        Libro libro = buscarLibro(codigoLibro);
        Usuario usuario = buscarUsuario(idUsuario);

        if (libro == null || usuario == null) {
            System.out.println("el libro o  el usuario no han sido encontrados");
            return;
        }
        if (!libro.isDisponible()) {
            System.out.println("El libro ya se encuentra prestado");
            return;
        }
        if (usuario.prestarLibro(libro)) {
            libro.marcarPrestado();
            Prestamo prestamo = new Prestamo(libro, usuario, diasPrestamo);
            historial.add(prestamo);
            System.out.println("El prestamo ha realizado.La Fecha limite es: " + prestamo.getFechaLimite());
        } else {
            System.out.println("El usuario ya tiene 3 libros prestados");
        }
    }

    public void devolverLibro(Integer codigoLibro, Integer idUsuario) {
        Usuario usuario = buscarUsuario(idUsuario);
        if (usuario == null) {
            System.out.println("El usuario no se ha encontrado");
            return;
        }

        for (Prestamo prestamo : historial) {
            if (prestamo.getLibro().getCodigo().equals(codigoLibro) &&
                prestamo.getUsuario().getIdUsuario().equals(idUsuario) &&
                !prestamo.getLibro().isDisponible()) {

                prestamo.devolver();
                System.out.println("Libro devuelto correctamente");
                if (prestamo.getMulta() > 0) {
                    System.out.println("La multa es de: $" + prestamo.getMulta());
                }
                return;
            }
        }
        System.out.println("No se encontro el prestamo");
    }

    public void mostrarLibros() {
        for (Libro libro : listaLibros) {
            libro.mostrarDatos();
        }
    }

    public void mostrarUsuarios() {
        for (Usuario usuario : listaUsuarios) {
            usuario.mostrarDatos();
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Biblioteca biblioteca = new Biblioteca();

        biblioteca.agregarLibro(new Libro("Orgullo y prejuicio", "Jane Austen", 1));
        biblioteca.agregarLibro(new Libro("Bajo la misma estrella", "John Green", 2));

        biblioteca.registrarUsuario(new Usuario("Juan", 1));
        biblioteca.registrarUsuario(new Usuario("Camila", 2));

        int opcion;
        do {
            System.out.println("\nMENU DE LA BIBLIOTECA");
            System.out.println("1. Mostrar los libros");
            System.out.println("2. Registrar el usuario");
            System.out.println("3. Prestar un libro");
            System.out.println("4. Devolver un libro");
            System.out.println("5. Mostrar los usuarios");
            System.out.println("6. Agregar un libro");
            System.out.println("0. Salir del menu");
            System.out.print("Opcion: ");
            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1:
                    biblioteca.mostrarLibros();
                    break;
                case 2:
                    System.out.print("Nombre del usuario: ");
                    String nombre = sc.nextLine();
                    System.out.print("ID del usuario: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    biblioteca.registrarUsuario(new Usuario(nombre, id));
                    System.out.println("Usuario registrado");
                    break;
                case 3:
                    System.out.print("Codigo del libro: ");
                    int codigoLibro = sc.nextInt();
                    System.out.print("ID del usuario: ");
                    int idUser = sc.nextInt();
                    System.out.print("Dias de prestamo: ");
                    int diasPrestamo = sc.nextInt();
                    sc.nextLine();
                    biblioteca.prestarLibro(codigoLibro, idUser, diasPrestamo);
                    break;
                case 4:
                    System.out.print("Codigo del libro: ");
                    int codigoDev = sc.nextInt();
                    System.out.print("ID del usuario: ");
                    int idDev = sc.nextInt();
                    sc.nextLine();
                    biblioteca.devolverLibro(codigoDev, idDev);
                    break;
                case 5:
                    biblioteca.mostrarUsuarios();
                    break;
                case 6:
                    System.out.print("Titulo del libro: ");
                    String titulo = sc.nextLine();
                    System.out.print("Autor del libro: ");
                    String autor = sc.nextLine();
                    System.out.print("Codigo del libro: ");
                    int codigo = sc.nextInt();
                    sc.nextLine();
                    biblioteca.agregarLibro(new Libro(titulo, autor, codigo));
                    System.out.println("El libro se ha agregado correctamente");
                    break;
            }
        } while (opcion != 0);

        sc.close();
    }
}