/**
 * Clase Main.java
 *
 * @author GUILLERMO MEANA GONZÁLEZ
 * @version 1.0
 */

package vista;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;

import dao.ConexionBD;
import entidades.*;
import enums.*;
import servicio.AlergiaServicio;
import servicio.EmpleadoServicio;
import servicio.PacienteServicio;
import servicio.SesionServicio;
import servicio.Validador;

public class Main {
    // Capa de vista: solo pide datos y enseña resultados
    // Toda la lógica (validar, guardar, buscar...) la hacen los servicios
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
        try {
            menuPrincipal();
        } catch (NoSuchElementException e) {
            // Salta si se cierra la entrada (por ejemplo con Ctrl+D) y ya no hay nada que leer
            System.out.println("No hay más datos de entrada. Saliendo del programa...");
        } finally {
            // Pase lo que pase, cerramos la única conexión con la BD antes de salir
            ConexionBD.cerrarConexion();
        }
    }

    // ---------- MENÚS ----------

    private static void menuPrincipal() {
        System.out.println("Bienvenido, Invitado. Por favor, introduzca sus datos para iniciar sesión.");
        int opcion;
        do {
            System.out.println("--- Bienvenido a la clínica ---");
            System.out.println("1. Iniciar sesión");
            System.out.println("2. Salir");
            System.out.println("-------------------------------");
            opcion = leerEntero("Introduzca una opción (1 - 2):");
            switch (opcion) {
                case 1 -> login();
                case 2 -> System.out.println("Saliendo del programa...");
                default -> System.out.println("Por favor, introduzca un número válido (1 - 2).");
            }
        } while (opcion != 2);
    }

    private static void login() {
        String usuario = leerTexto("Nombre de usuario:");
        String password = leerTexto("Contraseña:");

        // Las comprobaciones las hace el servicio
        try {
            if (sesionServicio.login(usuario, password)) {
                System.out.println("Bienvenido/a, " + sesionServicio.getSesionActual().getNombre() + ".");
                subMenu();
            } else {
                System.out.println("Algunas de sus credenciales son incorrectas, inténtelo de nuevo.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error al conectar con la base de datos: " + e.getMessage());
        }
    }

    private static void subMenu() {
        // Dependiendo del perfil el usuario puede hacer una cosa u otra
        switch (sesionServicio.getSesionActual().getPerfil()) {
            case SECRETARIADO -> accionesSecretariado();
            case ENFERMERIA -> accionesEnfermeria();
            case CIRUGIA -> accionesCirugia();
            case ADMIN -> accionesAdmin();
            default -> System.out.println("Perfil sin acciones disponibles.");
        }
    }

    private static void accionesAdmin() {
        // El admin puede hacer lo de Secretariado y lo de Enfermería
        int opcion;
        do {
            System.out.println("--- MENÚ ADMINISTRADOR ---");
            System.out.println("1. Acciones de Secretariado");
            System.out.println("2. Acciones de Enfermería");
            System.out.println("3. Cerrar sesión");
            opcion = leerEntero("Introduzca la opción a elegir (1 - 3):");
            switch (opcion) {
                case 1 -> accionesSecretariado();
                case 2 -> accionesEnfermeria();
                case 3 -> logout();
                default -> System.out.println("Introduzca un número válido (1 - 3).");
            }
        } while (opcion != 3);
    }

    private static void accionesSecretariado() {
        // Gestiona los datos de los empleados y de los pacientes
        int opcion;
        do {
            System.out.println("--- MENÚ SECRETARIADO ---");
            System.out.println("1. Dar de alta a un nuevo empleado");
            System.out.println("2. Nuevo paciente");
            System.out.println("3. Modificar paciente");
            System.out.println("4. Buscar pacientes");
            System.out.println("5. " + textoSalir());
            System.out.println("----------------------------");
            opcion = leerEntero("Introduzca la opción a elegir (1 - 5):");
            switch (opcion) {
                case 1 -> darAlta();
                case 2 -> nuevoPaciente();
                case 3 -> modificarPaciente();
                case 4 -> buscarPacientes();
                case 5 -> salir();
                default -> System.out.println("Introduzca un número válido (1 - 5).");
            }
        } while (opcion != 5);
    }

    private static void accionesEnfermeria() {
        // Gestiona el catálogo de alergias (ficheros .dat)
        int opcion;
        do {
            System.out.println("--- MENÚ ENFERMERÍA ---");
            System.out.println("1. Ver alergias");
            System.out.println("2. Nueva alergia a medicamento");
            System.out.println("3. Editar alergia");
            System.out.println("4. " + textoSalir());
            opcion = leerEntero("Introduzca la opción a elegir (1 - 4):");
            switch (opcion) {
                case 1 -> verAlergias();
                case 2 -> nuevaAlergia();
                case 3 -> editarAlergia();
                case 4 -> salir();
                default -> System.out.println("Introduzca un número válido (1 - 4).");
            }
        } while (opcion != 4);
    }

    private static void accionesCirugia() {
        int opcion;
        do {
            System.out.println("--- MENÚ CIRUGÍA ---");
            System.out.println("1. Ver mi ficha");
            System.out.println("2. Cerrar sesión");
            opcion = leerEntero("Introduzca la opción a elegir (1 - 2):");
            switch (opcion) {
                case 1 -> verFicha();
                case 2 -> logout();
                default -> System.out.println("Introduzca un número válido (1 - 2).");
            }
        } while (opcion != 2);
    }

    // El admin entra a Secretariado y Enfermería desde su menú
    // Así que al salir de ellos vuelve a su menú en vez de cerrar sesión
    private static boolean esAdmin() {
        return sesionServicio.getSesionActual().getPerfil() == Perfil.ADMIN;
    }

    private static String textoSalir() {
        return esAdmin() ? "Volver al menú de administrador" : "Cerrar sesión";
    }

    private static void salir() {
        if (!esAdmin()) {
            logout();
        }
    }

    private static void logout() {
        // La sesión vuelve a ser de Invitado
        sesionServicio.logout();
        System.out.println("Sesión cerrada. Hasta pronto.");
    }

    // ---------- CU2: ALTA DE EMPLEADOS ----------

    private static void darAlta() {
        // Primero pedimos los datos comunes. El ID lo genera la BD
        System.out.println("--- NUEVO ALTA ---");
        // Cada dato se comprueba nada más escribirlo, y si está mal se vuelve a pedir solo ese
        String nombre = leerValidado("Introduzca el nombre:", texto -> Validador.comprobarObligatorio(texto, "el nombre"));
        String apellidos = leerValidado("Introduzca los apellidos:", texto -> Validador.comprobarObligatorio(texto, "los apellidos"));
        String telefono = leerValidado("Introduzca el teléfono:", Validador::comprobarTelefono);
        String email = leerValidado("Introduzca el email:", Validador::comprobarEmail);
        String nifNie = leerNif("Introduzca el NIF / NIE:", empleadoServicio::comprobarNif);
        String direccion = leerValidado("Introduzca la dirección:", texto -> Validador.comprobarObligatorio(texto, "la dirección"));

        // Después los datos propios de cada tipo de empleado
        System.out.println("--------------");
        System.out.println("1. Cirujano");
        System.out.println("2. Secretariado");
        System.out.println("3. Enfermería");
        switch (leerEntero("Introduzca el tipo de empleado (1 - 3):")) {
            case 1 -> crearCredenciales(new Cirujano(null, nombre, apellidos, telefono, email, nifNie,
                    direccion, seleccionarEspecialidades()));
            case 2 -> crearCredenciales(new Secretariado(null, nombre, apellidos, telefono, email, nifNie,
                    direccion, leerAniosExperiencia()));
            case 3 -> crearCredenciales(new Enfermeria(null, nombre, apellidos, telefono, email, nifNie,
                    direccion, seleccionarCategoria()));
            default -> System.out.println("Tipo de empleado no válido. Se cancela el alta.");
        }
    }

    private static Set<Especialidad> seleccionarEspecialidades() {
        // Un cirujano tiene que tener al menos una especialidad
        Set<Especialidad> elegidas = new LinkedHashSet<>();
        System.out.println("Lista de especialidades:");
        for (Especialidad especialidad : Especialidad.values()) {
            System.out.println(especialidad.getId() + ". " + especialidad);
        }
        while (true) {
            int id = leerEntero("Introduzca el número de una especialidad (0 para terminar):");
            if (id == 0) {
                if (!elegidas.isEmpty()) {
                    return elegidas;
                }
                System.out.println("Tiene que elegir al menos una especialidad.");
            } else if (Especialidad.desdeId(id) == null) {
                System.out.println("No existe ninguna especialidad con el número " + id + ".");
            } else {
                elegidas.add(Especialidad.desdeId(id));
                System.out.println("Especialidades elegidas: " + elegidas);
            }
        }
    }

    private static int leerAniosExperiencia() {
        int anios = leerEntero("Introduzca los años de experiencia:");
        while (anios < 0) {
            System.out.println("Los años de experiencia no pueden ser negativos.");
            anios = leerEntero("Introduzca los años de experiencia:");
        }
        return anios;
    }

    private static Categoria seleccionarCategoria() {
        // Repetimos hasta que elija una categoría que exista
        while (true) {
            switch (leerEntero("Introduzca la categoría de la enfermería (1. A, 2. B, 3. C):")) {
                case 1 -> { return Categoria.A; }
                case 2 -> { return Categoria.B; }
                case 3 -> { return Categoria.C; }
                default -> System.out.println("Categoría no válida.");
            }
        }
    }

    private static void crearCredenciales(Empleado empleado) {
        // Pedimos usuario y contraseña. El guardado lo hace el servicio
        String usuario = leerValidado("Introduzca un usuario para el registro:", empleadoServicio::comprobarUsuario);
        String password = leerValidado("Introduzca una contraseña:", empleadoServicio::comprobarPassword);
        try {
            empleadoServicio.registrarEmpleado(empleado, usuario, password);
            System.out.println("Usuario registrado correctamente.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error al guardar en la base de datos: " + e.getMessage());
        }
    }

    // ---------- CU3: ALERGIAS ----------

    private static void verAlergias() {
        try {
            List<Alergia> alergias = alergiaServicio.listarAlergias();
            if (alergias.isEmpty()) {
                System.out.println("No hay ninguna alergia guardada.");
            }
            for (Alergia alergia : alergias) {
                System.out.println(alergia);
                System.out.println("----------");
            }
        } catch (IOException e) {
            System.out.println("Error al leer las alergias: " + e.getMessage());
        }
    }

    private static void nuevaAlergia() {
        // Pedimos los datos de la alergia y de su medicamento
        String nombreAlergia = leerTexto("Introduzca el nombre de la alergia:");
        String nombreMedicamento = leerTexto("Introduzca el nombre del medicamento:");
        String principioActivo = leerTexto("Introduzca el principio activo:");
        double dosisMaxima = leerDecimal("Introduzca la dosis máxima (en miligramos):");

        try {
            Alergia alergia = alergiaServicio.crearAlergia(nombreAlergia, nombreMedicamento, principioActivo, dosisMaxima);
            System.out.println("La alergia con ID " + alergia.getId() + " se ha guardado correctamente.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error al guardar la alergia: " + e.getMessage());
        }
    }

    private static void editarAlergia() {
        int id = leerEntero("Introduzca el ID de la alergia a editar:");
        try {
            Alergia alergia = alergiaServicio.buscarAlergia(id);
            if (alergia == null) {
                System.out.println("No existe ninguna alergia con ID " + id + ".");
                return;
            }

            // Igual que al modificar un paciente: Enter para mantener el valor actual
            System.out.println("--- EDITAR ALERGIA (Enter para mantener el valor actual) ---");
            Medicamento medicamento = alergia.getMedicamento();
            alergia.setNombre(leerTextoOMantener("Nombre de la alergia", alergia.getNombre()));
            medicamento.setNombre(leerTextoOMantener("Nombre del medicamento", medicamento.getNombre()));
            medicamento.setPrincipioActivo(leerTextoOMantener("Principio activo", medicamento.getPrincipioActivo()));
            String dosis = leerTextoOMantener("Dosis máxima (en mg)", String.valueOf(medicamento.getDosisMax()));
            try {
                medicamento.setDosisMax(Double.parseDouble(dosis.replace(',', '.')));
            } catch (NumberFormatException e) {
                System.out.println("Dosis no válida, se mantiene la actual.");
            }

            alergiaServicio.guardarAlergia(alergia);
            System.out.println("Alergia con ID " + id + " guardada correctamente.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error con el fichero de la alergia: " + e.getMessage());
        }
    }

    // ---------- CU4: PACIENTES ----------

    private static void nuevoPaciente() {
        // Pedimos los datos personales
        System.out.println("--- NUEVO PACIENTE ---");
        // Igual que en el alta de empleados, cada dato se comprueba nada más escribirlo
        String nombre = leerValidado("Introduzca el nombre completo:", texto -> Validador.comprobarObligatorio(texto, "el nombre"));
        String fecha = leerValidado("Introduzca la fecha de nacimiento (dd/mm/aaaa):", Main::comprobarFechaNac);
        LocalDate fechaNac = LocalDate.parse(fecha, FORMATO_FECHA);
        String telefono = leerValidado("Introduzca el teléfono:", Validador::comprobarTelefono);
        String email = leerValidado("Introduzca el email (opcional):", pacienteServicio::comprobarEmail);
        String direccion = leerTexto("Introduzca la dirección (opcional):");
        // Un paciente nuevo no tiene id todavía, así que no hay que excluir a nadie (0)
        String nifNie = leerNif("Introduzca el NIF / NIE:", texto -> pacienteServicio.comprobarNif(texto, 0));

        // Su historial. El nº de historia (0 de momento) lo genera la BD al guardarlo
        Historial historial = new Historial(0, leerTexto("Introduzca la descripción del historial:"));
        historial.setListaAlergias(pedirAlergias());

        // El ID del paciente también lo genera la BD
        Paciente paciente = new Paciente(null, nombre, fechaNac, telefono, email, direccion, nifNie, historial);
        try {
            pacienteServicio.crearPaciente(paciente);
            System.out.println("Paciente registrado con ID " + paciente.getId()
                    + " y nº de historia " + historial.getNumHistoria() + ".");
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
            String fecha = leerValidadoOMantener("Fecha de nacimiento (dd/mm/aaaa)",
                    paciente.getFechaNac().format(FORMATO_FECHA), Main::comprobarFechaNac);
            paciente.setFechaNac(LocalDate.parse(fecha, FORMATO_FECHA));
            paciente.setTelefono(leerValidadoOMantener("Teléfono", paciente.getTelefono(), Validador::comprobarTelefono));
            paciente.setEmail(leerValidadoOMantener("Email", paciente.getEmail(), pacienteServicio::comprobarEmail));
            paciente.setDireccion(leerTextoOMantener("Dirección", paciente.getDireccion()));
            // Al comprobar el NIF excluimos al propio paciente, que ya lo tiene
            paciente.setNifNie(leerValidadoOMantener("NIF / NIE", paciente.getNifNie(),
                    texto -> pacienteServicio.comprobarNif(texto.toUpperCase(), id)).toUpperCase());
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
     * Enseña el catálogo de alergias y deja elegir varias por su ID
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
            int id = leerEntero("Introduzca el ID de una alergia del paciente (0 para terminar):");
            while (id != 0) {
                Alergia alergia = alergiaServicio.buscarAlergia(id);
                if (alergia == null) {
                    System.out.println("No existe ninguna alergia con ID " + id + ".");
                } else {
                    elegidas.add(alergia);
                }
                id = leerEntero("Introduzca el ID de otra alergia (0 para terminar):");
            }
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
                    + " (" + medicamento.getPrincipioActivo() + ", máx. " + medicamento.getDosisMax() + " mg)");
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
    // Leemos siempre la línea entera con nextLine() y luego la convertimos
    // Así no se queda ningún salto de línea en el buffer, como pasaba con nextInt()

    /**
     * Pide un número entero hasta que el usuario escriba uno válido
     */
    private static int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Por favor, introduzca un número entero válido.");
            }
        }
    }

    /**
     * Pide un número con decimales hasta que el usuario escriba uno válido
     * Acepta tanto 12.5 como 12,5
     */
    private static double leerDecimal(String mensaje) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(mensaje).replace(',', '.'));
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
     * Pide un dato hasta que pase la comprobación
     * Si no la pasa, enseña el motivo y vuelve a pedir solo ese dato
     */
    private static String leerValidado(String mensaje, Comprobacion comprobacion) {
        while (true) {
            String texto = leerTexto(mensaje);
            try {
                comprobacion.comprobar(texto);
                return texto;
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                // Si la BD falla no tiene sentido repetir la pregunta
                // Seguimos, y el error volverá a salir al guardar
                System.out.println("Error en la base de datos: " + e.getMessage());
                return texto;
            }
        }
    }

    /**
     * Como leerTextoOMantener, pero comprobando el dato nuevo
     * Si se deja vacío se mantiene el actual, que ya era válido
     */
    private static String leerValidadoOMantener(String campo, String valorActual, Comprobacion comprobacion) {
        String texto = leerValidado(campo + " [" + valorActual + "]:", nuevo -> {
            if (!nuevo.isEmpty()) {
                comprobacion.comprobar(nuevo);
            }
        });
        return texto.isEmpty() ? valorActual : texto;
    }

    // El NIF lo pasamos siempre a mayúsculas, así da igual cómo lo escriba el usuario
    private static String leerNif(String mensaje, Comprobacion comprobacion) {
        return leerValidado(mensaje, texto -> comprobacion.comprobar(texto.toUpperCase())).toUpperCase();
    }

    // Formato dd/mm/aaaa y que no sea una fecha futura
    private static void comprobarFechaNac(String texto) {
        try {
            pacienteServicio.comprobarFechaNac(LocalDate.parse(texto, FORMATO_FECHA));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("fecha no válida, use el formato dd/mm/aaaa.");
        }
    }

    // Una comprobación de un dato: si no es válido, lanza IllegalArgumentException con el motivo
    // Es una interfaz funcional (un solo método), así que la podemos escribir con una lambda
    // o con una referencia a método, como Validador::comprobarTelefono
    private interface Comprobacion {
        void comprobar(String texto) throws SQLException;
    }
}
