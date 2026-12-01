package vista;

import java.io.IOException;
import java.util.*;

import dao.ConexionBD;
import entidades.*;
import enums.*;
import servicio.AlergiaServicio;
import servicio.EmpleadoServicio;
import servicio.SesionServicio;

public class Main {

    // Variables estáticas
    static Scanner sc = new Scanner(System.in);
    // Servicios: la vista solo habla con ellos, nunca con los DAO
    static SesionServicio sesionServicio = new SesionServicio();
    static EmpleadoServicio empleadoServicio = new EmpleadoServicio();
    static AlergiaServicio alergiaServicio = new AlergiaServicio();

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
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error de I/O: " + e.getMessage());
        }
    }

    private static void subMenu() {
        // Dependiendo del perfil el usuario puede hacer una cosa u otra
        Perfil perfil = sesionServicio.getSesionActual().getPerfil();
        if (perfil == Perfil.SECRETARIADO) {
            accionesSecretariado();
        } else if (perfil == Perfil.ENFERMERIA) {
            accionesEnfermeria();
        } else if (perfil == Perfil.ADMIN) {
            // El admin puede hacer los dos
            System.out.println("1. Acciones de Secretariado");
            System.out.println("2. Acciones de Enfermería");
            System.out.println("3. Cerrar sesión");
            System.out.println("Por favor, introduzca un número para escoger la acción:");
            int opcion = -1;
            try {
                opcion = sc.nextInt();
            } catch (Exception e) {
                System.out.println("Por favor, introduzca un número válido (1 - 3).");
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
                    System.out.println("Introduzca un número válido (1 - 2)");
                    break;
            }
        }
    }

    private static void accionesSecretariado() {
        // Gestiona los datos de los empleados y las citas con los pacientes
        int opcion = -1;
        do {
            System.out.println("--- MENÚ SECRETARIADO ---");
            System.out.println("1. Dar de alta a un nuevo empleado");
            System.out.println("2. Cerrar sesión");
            System.out.println("----------------------------");
            System.out.print("Por favor, escriba una opción: ");
            try {
                opcion = sc.nextInt();
                sc.nextLine();
            } catch (InputMismatchException err) {
                System.out.println("Por favor, introduzca una opción válida (1 - 2).");
            }

            switch (opcion) {
                case 1:
                    darAlta();
                    break;
                case 2:
                    logout();
                    break;
                default:
                    System.out.println("Por favor, introduce un número válido (1 - 2).");
                    break;
            }
        } while (opcion != 2);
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
                    System.out.println("Introduzca el ID a cambiar:");
                    int id = sc.nextInt();
                    sc.nextLine();
                    editarAlergia(id);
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
        // Primero pedimos los datos comunes
        System.out.println("--- NUEVO ALTA ---");
        System.out.println("Introduzca el ID:");
        Long id = null;
        try {
            id = sc.nextLong();
            sc.nextLine();
        } catch (Exception e) {
            System.out.println("Por favor, introduzca un número.");
        }
        System.out.println("Introduzca el nombre:");
        String nombre = sc.nextLine();
        System.out.println("Introduzca los apellidos:");
        String apellidos = sc.nextLine();
        System.out.println("Introduzca el teléfono:");
        String telefono = sc.nextLine();
        System.out.println("Introduzca el email:");
        String email = sc.nextLine();
        System.out.println("Introduzca el NIF / NIE:");
        String nifNie = sc.nextLine();
        System.out.println("Introduzca la dirección:");
        String direccion = sc.nextLine();

        // Pedimos al usuario el tipo de Empleado
        System.out.println("--------------");
        System.out.println("1. Cirujano");
        System.out.println("2. Secretariado");
        System.out.println("3. Enfermeria");
        System.out.println("Por favor, introduzca el tipo de empleado (1 - 3):");
        int opcion = 0;
        try {
            opcion = sc.nextInt();
            sc.nextLine();
        } catch (InputMismatchException e) {
            System.out.println("Por favor, introduzca un número válido (1 - 3");
        }
        switch (opcion) {
            case 1:
                // CIRUJANO
                Set<Especialidad> lista = seleccionarEspecialidades();
                Cirujano cirujano = new Cirujano(
                        id, nombre, apellidos, telefono, email, nifNie, direccion, lista);
                crearCredenciales(cirujano);
                break;
            case 2:
                // SECRETARIADO
                // Pedimos únicamente los años de experiencia
                System.out.println("Introduzca los años de experiencia:");
                int aniosExperiencia = 0;
                try {
                    aniosExperiencia = sc.nextInt();
                    sc.nextLine();
                } catch (InputMismatchException e) {
                    System.out.println("Por favor, introduzca un número válido");
                }
                Secretariado secretariado = new Secretariado(
                        id, nombre, apellidos, telefono, email, nifNie, direccion, aniosExperiencia);
                crearCredenciales(secretariado);
                break;
            case 3:
                // ENFERMERÍA
                // Pedimos la categoría (A, B, C) manualmente, solo una
                System.out.println("1. A");
                System.out.println("2. B");
                System.out.println("3. C");
                System.out.println("Introduzca la categoría de la enfermería (por defecto: A):");
                int opcionCat = 0;
                try {
                    opcionCat = sc.nextInt();
                    sc.nextLine();
                } catch (InputMismatchException e) {
                    System.out.println("Por favor, introduzca un número válido (1 - 3)");
                }
                Categoria cat = switch (opcionCat) {
                    case 1 -> Categoria.A;
                    case 2 -> Categoria.B;
                    case 3 -> Categoria.C;
                    default -> {
                        System.out.println("Por favor, introduzca una opción válida.");
                        yield Categoria.A;
                    }
                };
                Enfermeria enfermeria = new Enfermeria(
                        id, nombre, apellidos, telefono, email, nifNie, direccion, cat);
                crearCredenciales(enfermeria);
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
            System.out.println("Introduzca un número para añadir la especialidad (min 1, 0 para confirmar):");

            try {
                opcion = sc.nextInt();
                sc.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Por favor, introduzca un número válido.");
            }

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
        } catch (IOException e) {
            System.out.println("Ha ocurrido un error de entrada / salida");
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
        System.out.println("Introduzca el nombre de la alergia:");
        String nombreAlergia = sc.nextLine();
        System.out.println("Introduzca el nombre del medicamento:");
        String nombreMedicamento = sc.nextLine();
        System.out.println("Introduzca el principio activo:");
        String principioActivo = sc.nextLine();
        System.out.println("Introduzca la dosis máxima (en miligramos):");
        int dosisMaxima = 0;
        try {
            dosisMaxima = sc.nextInt();
        } catch (InputMismatchException e) {
            System.out.println("Por favor, introduzca un valor numérico.");
        }

        try {
            Alergia alergia = alergiaServicio.crearAlergia(nombreAlergia, nombreMedicamento, principioActivo, dosisMaxima);
            System.out.println("La alergia con ID " + alergia.getId() + " se ha escrito correctamente.");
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
                System.out.println("Introduzca qué variable quiere cambiar (0 para guardar cambios:");
                try {
                    opcion = sc.nextInt();
                    sc.nextLine();
                } catch (InputMismatchException e) {
                    System.out.println("Por favor, introduzca un número (1 - 4, 0 para salir y guardar cambios).");
                }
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
                        System.out.println("Introduzca la nueva dosis máxima (en miligramos):");
                        int nuevaDosisMaxima = 0;
                        try {
                            nuevaDosisMaxima = sc.nextInt();
                            sc.nextLine();
                        } catch (InputMismatchException e) {
                            System.out.println("Por favor, introduzca un número válido.");
                        }
                        alergia.getMedicamento().setDosisMax(nuevaDosisMaxima);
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

    private static void logout() {
        // La sesión vuelve a ser de Invitado
        // La lógica la implementa la capa de servicios
        // Aquí en vista lo llamamos
        sesionServicio.logout();
    }
}
