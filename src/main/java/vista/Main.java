package vista;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;

import dao.ConexionBD;
import entidades.*;
import enums.*;
import servicio.AlergiaServicio;
import servicio.EmpleadoServicio;
import servicio.PacienteServicio;
import servicio.SesionServicio;

public class Main {

    // Variables estáticas
    static Scanner sc = new Scanner(System.in);
    // Servicios: la vista solo habla con ellos, nunca con los DAO
    static SesionServicio sesionServicio = new SesionServicio();
    static EmpleadoServicio empleadoServicio = new EmpleadoServicio();
    static AlergiaServicio alergiaServicio = new AlergiaServicio();
    static PacienteServicio pacienteServicio = new PacienteServicio();
    // Formato de las fechas que escribe el usuario
    // STRICT hace que fechas imposibles como 31/02/2000 den error en vez de ajustarse solas
    static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        menuPrincipal();
    }

    private static void menuPrincipal() {
        System.out.println("Bienvenido, Invitado. Por favor, introduzca sus datos para iniciar sesión.");
        int opcion = 0;

        do {
            // Menú principal
            System.out.println("--- Bienvenido a la clínica ---");
            System.out.println("1. Iniciar sesión");
            System.out.println("2. Salir");
            System.out.println("-------------------------------");
            System.out.println("Introduce una opción: ");
            try {
                opcion = sc.nextInt();
                sc.nextLine();

                switch (opcion) {
                    case 1:
                        login();
                        break;
                    case 2:
                        System.out.println("Saliendo del programa...");
                        // Cerramos la única conexión con la BD antes de salir
                        ConexionBD.cerrarConexion();
                        break;
                    default:
                        System.out.println("Por favor, introduce un número válido (1 - 2).");
                        break;
                }
            } catch (Exception e) {
                System.out.println("Por favor, introduzca un número válido (1 - 2).");
                // Limpiamos el scanner para evitar un bucle infinito
                sc.nextLine();
            }

        } while (opcion != 2);
    }

    private static void login() {
        // Pedimos los datos de inicio de sesión
        System.out.print("Nombre de usuario: ");
        String usuario = sc.nextLine().trim();
        System.out.print("Contraseña: ");
        String password = sc.nextLine().trim();

        // Las comprobaciones las hace el servicio
        try {
            if (sesionServicio.login(usuario, password)) {
                System.out.println("Bienvenido/a, " + sesionServicio.getSesionActual().getNombre() + ".");
                subMenu();
            } else {
                System.out.println("Algunas de sus credenciales son incorrectas, inténtelo de nuevo");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error al conectar con la base de datos: " + e.getMessage());
        }
    }

    private static void subMenu() {
        // Dependiendo del perfil el usuario puede hacer una cosa u otra
        Perfil perfil = sesionServicio.getSesionActual().getPerfil();
        if (perfil == Perfil.SECRETARIADO) {
            accionesSecretariado();
        } else if (perfil == Perfil.ENFERMERIA) {
            accionesEnfermeria();
        } else if (perfil == Perfil.CIRUGIA) {
            accionesCirugia();
        } else if (perfil == Perfil.ADMIN) {
            accionesAdmin();
        }
    }

    private static void accionesAdmin() {
        // El admin puede hacer lo de Secretariado y lo de Enfermería
        // Repetimos el menú hasta que cierre sesión
        while (sesionServicio.getSesionActual().getPerfil() == Perfil.ADMIN) {
            System.out.println("--- MENÚ ADMINISTRADOR ---");
            System.out.println("1. Acciones de Secretariado");
            System.out.println("2. Acciones de Enfermería");
            System.out.println("3. Cerrar sesión");
            System.out.println("Por favor, introduzca un número para escoger la acción:");
            int opcion = -1;
            try {
                opcion = sc.nextInt();
                sc.nextLine();
            } catch (InputMismatchException e) {
                // Limpiamos el scanner para evitar un bucle infinito
                sc.nextLine();
            }
            switch (opcion) {
                case 1:
                    accionesSecretariado();
                    break;
                case 2:
                    accionesEnfermeria();
                    break;
                case 3:
                    logout();
                    break;
                default:
                    System.out.println("Introduzca un número válido (1 - 3)");
                    break;
            }
        }
    }

    private static void accionesCirugia() {
        // Menú cirugía
        int opcion = -1;
        do {
            System.out.println("--- MENÚ CIRUGÍA ---");
            System.out.println("1. Ver mi ficha");
            System.out.println("2. Cerrar sesión");
            opcion = leerEntero("Introduzca la opción a elegir (1 - 2):");
            switch (opcion) {
                case 1:
                    verFicha();
                    break;
                case 2:
                    logout();
                    break;
                default:
                    System.out.println("Introduzca un número válido (1 - 2).");
                    break;
            }
        } while (opcion != 2);
    }

    private static void accionesSecretariado() {
        // Gestiona los datos de los empleados y de los pacientes
        int opcion = -1;
        do {
            System.out.println("--- MENÚ SECRETARIADO ---");
            System.out.println("1. Dar de alta a un nuevo empleado");
            System.out.println("2. Nuevo paciente");
            System.out.println("3. Modificar paciente");
            System.out.println("4. Buscar pacientes");
            System.out.println("5. Cerrar sesión");
            System.out.println("----------------------------");
            opcion = leerEntero("Por favor, escriba una opción (1 - 5):");

            switch (opcion) {
                case 1:
                    darAlta();
                    break;
                case 2:
                    nuevoPaciente();
                    break;
                case 3:
                    modificarPaciente();
                    break;
                case 4:
                    buscarPacientes();
                    break;
                case 5:
                    logout();
                    break;
                default:
                    System.out.println("Por favor, introduce un número válido (1 - 5).");
                    break;
            }
        } while (opcion != 5);
    }

    private static void accionesEnfermeria() {
        // Menú enfermería
        int opcion = 0;
        do {
            System.out.println("--- MENÚ ENFERMERÍA ---");
            System.out.println("1. Ver alergias");
            System.out.println("2. Nueva alergia a medicamento");
            System.out.println("3. Editar alergia");
            System.out.println("4. Cerrar sesión");
            System.out.println("Introduzca la opción a elegir (1 - 4):");
            try {
                opcion = sc.nextInt();
                sc.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Por favor, introduzca un número válido (1 - 4)");
            }
            switch (opcion) {
                case 1:
                    verAlergias();
                    break;
                case 2:
                    nuevaAlergia();
                    break;
                case 3:
                    // Pedimos al usuario el ID a cambiar
                    editarAlergia(leerEntero("Introduzca el ID a cambiar:"));
                    break;
                case 4:
                    logout();
                    break;
                default:
                    System.out.println("Introduzca un número válido (1 - 4).");
                    break;
            }
        } while (opcion != 4);
    }

    private static void darAlta() {
        // Primero pedimos los datos comunes. El ID lo genera la BD
        System.out.println("--- NUEVO ALTA ---");
        String nombre = leerTexto("Introduzca el nombre:");
        String apellidos = leerTexto("Introduzca los apellidos:");
        String telefono = leerTexto("Introduzca el teléfono:");
        String email = leerTexto("Introduzca el email:");
        String nifNie = leerTexto("Introduzca el NIF / NIE:").toUpperCase();
        String direccion = leerTexto("Introduzca la dirección:");

        // Pedimos al usuario el tipo de Empleado
        System.out.println("--------------");
        System.out.println("1. Cirujano");
        System.out.println("2. Secretariado");
        System.out.println("3. Enfermeria");
        int opcion = leerEntero("Por favor, introduzca el tipo de empleado (1 - 3):");
        switch (opcion) {
            case 1:
                // CIRUJANO
                Set<Especialidad> lista = seleccionarEspecialidades();
                crearCredenciales(new Cirujano(
                        null, nombre, apellidos, telefono, email, nifNie, direccion, lista));
                break;
            case 2:
                // SECRETARIADO
                int aniosExperiencia = leerEntero("Introduzca los años de experiencia:");
                crearCredenciales(new Secretariado(
                        null, nombre, apellidos, telefono, email, nifNie, direccion, aniosExperiencia));
                break;
            case 3:
                // ENFERMERÍA
                System.out.println("1. A");
                System.out.println("2. B");
                System.out.println("3. C");
                Categoria categoria = null;
                while (categoria == null) {
                    categoria = switch (leerEntero("Introduzca la categoría de la enfermería (1 - 3):")) {
                        case 1 -> Categoria.A;
                        case 2 -> Categoria.B;
                        case 3 -> Categoria.C;
                        default -> null;
                    };
                }
                crearCredenciales(new Enfermeria(
                        null, nombre, apellidos, telefono, email, nifNie, direccion, categoria));
                break;
            default:
                System.out.println("Tipo de empleado no válido. Se cancela el alta.");
                break;
        }
    }

    private static Set<Especialidad> seleccionarEspecialidades() {
        // Pedimos al usuario las distintas especialidades de cirujano
        // Mínimo 1
        int opcion = -1;
        LinkedHashSet<Especialidad> lista = new LinkedHashSet<>();
        do {
            System.out.println("Lista de especialidades:");
            for (Especialidad esp : Especialidad.values()) {
                System.out.println(esp.getId() + ". " + esp);
            }
            System.out.println("---------");

            opcion = leerEntero("Introduzca un número para añadir la especialidad (min 1, 0 para confirmar):");

            // Si ha escogido 0 comprobamos que la lista no está vacía primero
            if (opcion == 0) {
                if (lista.isEmpty()) {
                    System.out.println("Debes introducir una especialidad como mínimo.");
                } else {
                    return lista;
                }
            }

            // Añadimos la especialidad con ese id (si existe)
            Especialidad elegida = Especialidad.desdeId(opcion);
            if (elegida != null) {
                lista.add(elegida);
            }

            System.out.println("Lista de especialidades añadidas:");
            for (Especialidad esp : lista) {
                System.out.println(esp);
            }
        } while (opcion != 0);
        return lista;
    }

    private static void crearCredenciales(Empleado empleado) {
        // Pedimos usuario y contraseña
        // la validación y el guardado los hace el servicio
        System.out.println("Introduzca un usuario para el registro:");
        String usuario = sc.nextLine().trim();
        System.out.println("Introduzca una contraseña:");
        String password = sc.nextLine().trim();

        try {
            empleadoServicio.registrarEmpleado(empleado, usuario, password);
            System.out.println("Usuario registrado correctamente.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error al guardar en la base de datos: " + e.getMessage());
        }
    }

    private static void verAlergias() {
        try {
            // Llamamos directamente al servicio y así no tenemos que implementar nada aquí
            // En este caso el servicio se conecta a su vez a la clase DAO
            List<Alergia> alergias = alergiaServicio.listarAlergias();
            if (alergias.isEmpty()) {
                System.out.println("No hay ninguna Alergia guardada.");
            }
            for (Alergia alergia : alergias) {
                System.out.println(alergia);
                System.out.println("----------");
            }
        } catch (IOException e) {
            System.out.println("Error de entrada / salida: " + e.getMessage());
        }
    }

    private static void nuevaAlergia() {
        // Pedimos los datos al usuario de Alergia y Medicamento
        String nombreAlergia = leerTexto("Introduzca el nombre de la alergia:");
        String nombreMedicamento = leerTexto("Introduzca el nombre del medicamento:");
        String principioActivo = leerTexto("Introduzca el principio activo:");
        int dosisMaxima = leerEntero("Introduzca la dosis máxima (en miligramos):");

        try {
            Alergia alergia = alergiaServicio.crearAlergia(nombreAlergia, nombreMedicamento, principioActivo, dosisMaxima);
            System.out.println("La alergia con ID " + alergia.getId() + " se ha escrito correctamente.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error de entrada / salida.");
        }
    }

    private static void editarAlergia(int id) {
        try {
            Alergia alergia = alergiaServicio.buscarAlergia(id);
            if (alergia == null) {
                System.out.println("No existe ninguna alergia con ID " + id + ".");
                return;
            }

            // Hacemos menú por si quiere cambiar más de una cosa
            int opcion = -1;
            do {
                System.out.println("1. Nombre de la alergia");
                System.out.println("2. Nombre del medicamento ");
                System.out.println("3. Principio activo del medicamento");
                System.out.println("4. Dosis máxima (en mg) del medicamento");
                opcion = leerEntero("Introduzca qué variable quiere cambiar (0 para guardar cambios):");
                switch (opcion) {
                    case 1:
                        System.out.println("Introduzca el nuevo nombre de la alergia:");
                        alergia.setNombre(sc.nextLine());
                        break;
                    case 2:
                        System.out.println("Introduzca el nuevo nombre del medicamento:");
                        alergia.getMedicamento().setNombre(sc.nextLine());
                        break;
                    case 3:
                        System.out.println("Introduzca el nuevo principio activo:");
                        alergia.getMedicamento().setPrincipioActivo(sc.nextLine());
                        break;
                    case 4:
                        int nuevaDosisMaxima = leerEntero("Introduzca la nueva dosis máxima (en miligramos):");
                        if (nuevaDosisMaxima > 0) {
                            alergia.getMedicamento().setDosisMax(nuevaDosisMaxima);
                        } else {
                            System.out.println("La dosis máxima tiene que ser mayor que 0.");
                        }
                        break;
                }
            } while (opcion != 0);

            // Una vez hechos los cambios, guardamos la alergia
            alergiaServicio.guardarAlergia(alergia);
            System.out.println("Alergia con ID " + id + " cambiada y guardada correctamente.");
        } catch (IOException e) {
            System.out.println("Error de entrada / salida: " + e.getMessage());
        }
    }

    // ---------- CU4: PACIENTES ----------

    private static void nuevoPaciente() {
        // Pedimos los datos personales
        System.out.println("--- NUEVO PACIENTE ---");
        String nombre = leerTexto("Introduzca el nombre completo:");
        LocalDate fechaNac = leerFecha("Introduzca la fecha de nacimiento (dd/mm/aaaa):");
        String telefono = leerTexto("Introduzca el teléfono:");
        String email = leerTexto("Introduzca el email (opcional):");
        String direccion = leerTexto("Introduzca la dirección (opcional):");
        String nifNie = leerTexto("Introduzca el NIF / NIE:").toUpperCase();

        // Su historial. El nº de historia (0 de momento) lo genera la BD al guardarlo
        Historial historial = new Historial(0, leerTexto("Introduzca la descripción del historial:"));
        historial.setListaAlergias(pedirAlergias());

        // El ID del paciente también lo genera la BD
        Paciente paciente = new Paciente(null, nombre, fechaNac, telefono, email, direccion, nifNie, historial);
        try {
            pacienteServicio.crearPaciente(paciente);
            System.out.println("Paciente registrado con ID " + paciente.getId()
                    + " y nº de historia " + paciente.getHistorial().getNumHistoria() + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error al guardar en la base de datos: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error al guardar las alergias del historial: " + e.getMessage());
        }
    }

    private static void modificarPaciente() {
        int id = leerEntero("Introduzca el ID del paciente a modificar:");
        try {
            Paciente paciente = pacienteServicio.buscarPaciente(id);
            if (paciente == null) {
                System.out.println("No existe ningún paciente con ID " + id + ".");
                return;
            }

            // Enseñamos el valor actual de cada campo
            // Si el usuario pulsa Enter sin escribir nada, se mantiene
            System.out.println("--- MODIFICAR PACIENTE (Enter para mantener el valor actual) ---");
            paciente.setNombre(leerTextoOMantener("Nombre completo", paciente.getNombre()));
            String fechaActual = paciente.getFechaNac().format(FORMATO_FECHA);
            String fecha = leerTextoOMantener("Fecha de nacimiento (dd/mm/aaaa)", fechaActual);
            try {
                paciente.setFechaNac(LocalDate.parse(fecha, FORMATO_FECHA));
            } catch (DateTimeParseException e) {
                System.out.println("Fecha no válida, se mantiene la actual.");
            }
            paciente.setTelefono(leerTextoOMantener("Teléfono", paciente.getTelefono()));
            paciente.setEmail(leerTextoOMantener("Email", paciente.getEmail()));
            paciente.setDireccion(leerTextoOMantener("Dirección", paciente.getDireccion()));
            paciente.setNifNie(leerTextoOMantener("NIF / NIE", paciente.getNifNie()).toUpperCase());
            Historial historial = paciente.getHistorial();
            historial.setDescripcion(leerTextoOMantener("Descripción del historial", historial.getDescripcion()));

            System.out.println("Alergias actuales:");
            mostrarAlergias(historial);
            if (leerTexto("¿Quiere cambiar sus alergias? (s/n):").equalsIgnoreCase("s")) {
                historial.setListaAlergias(pedirAlergias());
            }

            pacienteServicio.modificarPaciente(paciente);
            System.out.println("Paciente con ID " + id + " modificado correctamente.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error en la base de datos: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error con los ficheros de alergias: " + e.getMessage());
        }
    }

    private static void buscarPacientes() {
        // Se puede filtrar por ninguno, uno o varios campos
        // Los campos que se dejen en blanco no se usan
        System.out.println("--- BUSCAR PACIENTES (deje en blanco los campos que no quiera usar) ---");
        String nombre = leerTexto("Nombre:");
        String telefono = leerTexto("Teléfono:");
        String email = leerTexto("Email:");
        String nifNie = leerTexto("NIF / NIE:");

        try {
            List<Paciente> pacientes = pacienteServicio.buscarPacientes(nombre, telefono, email, nifNie);
            if (pacientes.isEmpty()) {
                System.out.println("No hay ningún paciente que cumpla esos criterios.");
            }
            for (Paciente paciente : pacientes) {
                mostrarPaciente(paciente);
            }
            System.out.println(pacientes.size() + " paciente(s) encontrado(s).");
        } catch (SQLException e) {
            System.out.println("Error en la base de datos: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error con los ficheros de alergias: " + e.getMessage());
        }
    }

    /**
     * Enseña el catálogo de alergias y deja elegir varias por su ID (0 para terminar)
     */
    private static Set<Alergia> pedirAlergias() {
        Set<Alergia> elegidas = new LinkedHashSet<>();
        try {
            List<Alergia> catalogo = alergiaServicio.listarAlergias();
            if (catalogo.isEmpty()) {
                System.out.println("No hay alergias registradas.");
                return elegidas;
            }
            System.out.println("Alergias disponibles:");
            for (Alergia alergia : catalogo) {
                System.out.println(alergia.getId() + ". " + alergia.getNombre()
                        + " (" + alergia.getMedicamento().getNombre() + ")");
            }
            int id;
            do {
                id = leerEntero("Introduzca el ID de una alergia del paciente (0 para terminar):");
                if (id != 0) {
                    Alergia alergia = alergiaServicio.buscarAlergia(id);
                    if (alergia == null) {
                        System.out.println("No existe ninguna alergia con ID " + id + ".");
                    } else {
                        elegidas.add(alergia);
                    }
                }
            } while (id != 0);
        } catch (IOException e) {
            System.out.println("Error al leer las alergias: " + e.getMessage());
        }
        return elegidas;
    }

    private static void mostrarPaciente(Paciente paciente) {
        Historial historial = paciente.getHistorial();
        System.out.println("==============================");
        System.out.println("ID: " + paciente.getId());
        System.out.println("Nombre: " + paciente.getNombre());
        System.out.println("Fecha de nacimiento: " + paciente.getFechaNac().format(FORMATO_FECHA));
        System.out.println("Teléfono: " + paciente.getTelefono());
        System.out.println("Email: " + paciente.getEmail());
        System.out.println("Dirección: " + paciente.getDireccion());
        System.out.println("NIF / NIE: " + paciente.getNifNie());
        System.out.println("--- Historial nº " + historial.getNumHistoria() + " ---");
        System.out.println("Descripción: " + historial.getDescripcion());
        System.out.println("Alergias:");
        mostrarAlergias(historial);
    }

    private static void mostrarAlergias(Historial historial) {
        if (historial.getListaAlergias().isEmpty()) {
            System.out.println("  (ninguna)");
        }
        for (Alergia alergia : historial.getListaAlergias()) {
            Medicamento medicamento = alergia.getMedicamento();
            System.out.println("  - " + alergia.getNombre() + ": " + medicamento.getNombre()
                    + " (" + medicamento.getPrincipioActivo() + ", máx. " + medicamento.getDosisMax() + " mg/día)");
        }
    }

    // ---------- CU6: FICHA DEL CIRUJANO ----------

    private static void verFicha() {
        try {
            Cirujano cirujano = empleadoServicio.verFichaCirujano(sesionServicio.getSesionActual().getUsuario());
            if (cirujano == null) {
                System.out.println("No se ha encontrado su ficha.");
                return;
            }
            System.out.println("--- MI FICHA ---");
            System.out.println("Nombre: " + cirujano.getNombre() + " " + cirujano.getApellidos());
            System.out.println("Teléfono: " + cirujano.getTelefono());
            System.out.println("Email: " + cirujano.getEmail());
            System.out.println("NIF / NIE: " + cirujano.getNifNie());
            System.out.println("Dirección: " + cirujano.getDireccion());
            System.out.println("Especialidades:");
            for (Especialidad especialidad : cirujano.getEspecialidad()) {
                System.out.println("  - " + especialidad);
            }
        } catch (SQLException e) {
            System.out.println("Error en la base de datos: " + e.getMessage());
        }
    }

    // ---------- LECTURA DE DATOS ----------

    /**
     * Pide un número entero hasta que el usuario escriba uno válido
     * Leemos la línea entera con nextLine() y la convertimos a número
     * Así no se queda ningún salto de línea en el buffer, como pasa con nextInt()
     */
    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.println(mensaje);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Por favor, introduzca un número válido.");
            }
        }
    }

    private static String leerTexto(String mensaje) {
        System.out.println(mensaje);
        return sc.nextLine().trim();
    }

    /**
     * Pide un texto enseñando el valor actual entre corchetes
     * Si se deja vacío, devuelve el valor actual
     */
    private static String leerTextoOMantener(String campo, String valorActual) {
        String texto = leerTexto(campo + " [" + valorActual + "]:");
        return texto.isEmpty() ? valorActual : texto;
    }

    /**
     * Pide una fecha en formato dd/mm/aaaa hasta que el usuario escriba una válida
     */
    private static LocalDate leerFecha(String mensaje) {
        while (true) {
            try {
                return LocalDate.parse(leerTexto(mensaje), FORMATO_FECHA);
            } catch (DateTimeParseException e) {
                System.out.println("Fecha no válida. Use el formato dd/mm/aaaa.");
            }
        }
    }

    private static void logout() {
        // La sesión vuelve a ser de Invitado
        // La lógica la implementa la capa de servicios
        // Aquí en vista lo llamamos
        sesionServicio.logout();
        System.out.println("Sesión cerrada. Hasta pronto.");
    }
}
