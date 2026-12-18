import java.util.Scanner;
import util.ColoresANSI;
import util.LectorConsola;

public class Juego {

    // ============================================================
    // METODOS AUXILIARES DE COMBATE
    // ============================================================

    /** Devuelve el tipo elemental de un ataque: 0=Fuego, 1=Agua, 2=Planta, -1=Neutro. */
    private static int obtenerTipoAtaque(int indiceAtaque) {
        if (indiceAtaque <= 2) {
            return 0;
        } else if (indiceAtaque <= 5) {
            return 1;
        } else if (indiceAtaque <= 8) {
            return 2;
        }
        return -1;
    }

    /** Devuelve el tipo elemental de una criatura: 0=Fuego, 1=Agua, 2=Planta. */
    private static int obtenerTipoPokemon(int indicePokemon, String[] tipos) {
        switch (tipos[indicePokemon]) {
            case "Fuego":
            return 0;
            case "Agua":
            return 1;
            case "Planta":
            return 2;
            default:
            return 0;
        }
    }

    /** Devuelve el color ANSI asociado a un tipo: Fuego=rojo, Agua=azul, Planta=verde. */
    private static String colorDeTipo(String tipo) {
        switch (tipo) {
            case "Fuego":
                return ColoresANSI.ROJO;
            case "Agua":
                return ColoresANSI.AZUL;
            case "Planta":
                return ColoresANSI.VERDE;
            default:
                return ColoresANSI.RESET;
        }
    }

    /** Calcula la efectividad de un ataque frente al tipo del defensor. */
    private static double calcularMultiplicador(int tipoAtaque, int tipoDefensor) {
        double[][] efectividad = {
            {1.0, 0.5, 1.5},
            {1.5, 1.0, 0.5},
            {0.5, 1.5, 1.0}
        };

        if (tipoAtaque == -1) {
            return 1.0;
        }
        return efectividad[tipoAtaque][tipoDefensor];
    }

    /** Calcula el daño que causa el jugador, teniendo en cuenta sus bonus. */
    private static int calcularDanioJugador(int indiceAtaque, int indiceJugador,
    int indiceRival, int posicionEquipo, String[] tipos, int[] potenciaAtaques, int[][] estadisticas, int[] bonusAtaque) {
        int tipoAtaque = obtenerTipoAtaque(indiceAtaque);
        int tipoDefensor = obtenerTipoPokemon(indiceRival, tipos);
        double multiplicador = calcularMultiplicador(tipoAtaque, tipoDefensor);

        int dano = (int) ((potenciaAtaques[indiceAtaque]
        + estadisticas[indiceJugador][1]
        + bonusAtaque[posicionEquipo]
        - estadisticas[indiceRival][2] / 2.0) * multiplicador);

        if (dano < 1) {
            dano = 1;
        }
        return dano;
    }

    /** Calcula el daño que causa el rival, teniendo en cuenta la defensa del jugador. */
    private static int calcularDanioRival(int indiceAtaque, int indiceRival,
    int indiceJugador, int posicionEquipo, String[] tipos, int[] potenciaAtaques, int[][] estadisticas, int[] bonusDefensa) {
        int tipoAtaque = obtenerTipoAtaque(indiceAtaque);
        int tipoDefensor = obtenerTipoPokemon(indiceJugador, tipos);
        double multiplicador = calcularMultiplicador(tipoAtaque, tipoDefensor);

        int dano = (int) ((potenciaAtaques[indiceAtaque]
        + estadisticas[indiceRival][1]
        - (estadisticas[indiceJugador][2] + bonusDefensa[posicionEquipo]) / 2.0)
        * multiplicador);

        if (dano < 1) {
            dano = 1;
        }
        return dano;
    }

    /** Resta vida sin permitir que el valor quede por debajo de cero. */
    private static void aplicarDanioJugador(int posicionEquipo, int dano, int[] vidaActual) {
        vidaActual[posicionEquipo] -= dano;
        if (vidaActual[posicionEquipo] < 0) {
            vidaActual[posicionEquipo] = 0;
        }
    }

    /** Resta vida al Pokemon rival sin permitir valores negativos. */
    private static void aplicarDanioRival(int posicionRival, int dano, int[] vidaActualRival) {
        vidaActualRival[posicionRival] -= dano;
        if (vidaActualRival[posicionRival] < 0) {
            vidaActualRival[posicionRival] = 0;
        }
    }

    /** Cura a todas las criaturas del equipo hasta su vida maxima. */
    private static void curarEquipoCompleto(int[] vidaActual, int[] vidaMaxima, int[] cantidad) {
        for (int i = 0; i < cantidad[0]; i++) {
            vidaActual[i] = vidaMaxima[i];
        }
    }

    /** Muestra los tres ataques disponibles de una criatura. */
    private static void mostrarAtaques(int indicePokemon, String[] nombresAtaques, int[] potenciaAtaques, int[][] ataquesPokemon) {
        for (int i = 0; i < 3; i++) {
            int indiceAtaque = ataquesPokemon[indicePokemon][i];
            System.out.println(ColoresANSI.AMARILLO + (i + 1) + "." + ColoresANSI.RESET + " " + nombresAtaques[indiceAtaque]
            + " - Potencia: " + ColoresANSI.ROJO + potenciaAtaques[indiceAtaque] + ColoresANSI.RESET);
        }
    }

    /** Solicita y valida el ataque elegido por el jugador. */
    private static int leerAtaque(Scanner teclado) {
        int opcionAtaque;
        do {
            System.out.print(ColoresANSI.AMARILLO + "Introduce el numero del ataque: " + ColoresANSI.RESET);
            opcionAtaque = LectorConsola.leerEntero(teclado, "");
            if (opcionAtaque < 1 || opcionAtaque > 3) {
                System.out.println(ColoresANSI.ROJO + "Ataque no valido." + ColoresANSI.RESET);
            }
        } while (opcionAtaque < 1 || opcionAtaque > 3);
        return opcionAtaque - 1;
    }

    public static void main(String[] args) {
        // Todos los datos y variables del juego se declaran dentro de main.
        final Scanner teclado = new Scanner(System.in);
        
            // Datos de los Pokemon
            final String[] nombres = {
                "Charmander", "Bulbasaur", "Squirtle", "Ninetales",
                "Tangela", "Vaporeon", "Reshiram", "Shaymin", "Kyogre",
                "Greninja", "Arcanine", "Chikorita", "Ho-Oh",
                "Gyarados", "Sceptile"
            };
            // Tipos de cada pokemon
            final String[] tipos = {
                "Fuego", "Planta", "Agua", "Fuego",
                "Planta", "Agua", "Fuego", "Planta", "Agua",
                "Agua", "Fuego", "Planta", "Fuego",
                "Agua", "Planta"
            };
            // Nombres de ataques
            final String[] nombresAtaques = {
                "Ascuas", "Rueda Fuego", "Lanzallamas",
                "Pistola Agua", "Burbuja", "Hidrobomba",
                "Latigo Cepa", "Hoja Afilada", "Energibola",
                "Placaje", "Ataque Rapido", "Golpe Cuerpo"
            };
            // La potencia de cada ataque
            final int[] potenciaAtaques = {
                20, 35, 50,
                20, 35, 50,
                20, 35, 50,
                15, 25, 40
            };
            // Id de los ataques
            final int[][] ataquesPokemon = {
                {0, 1, 9},
                {6, 7, 9},
                {3, 4, 9},
                {0, 1, 9},
                {6, 7, 9},
                {3, 4, 9},
                {0, 2, 11},
                {6, 8, 9},
                {3, 5, 11},
                {3, 4, 10},
                {0, 2, 11},
                {6, 7, 9},
                {0, 2, 11},
                {3, 5, 11},
                {6, 8, 9}
            };
        
            // Estadisticas base: vida, ataque y defensa
            final int[][] estadisticas = {
                {39, 52, 43},
                {45, 49, 49},
                {44, 48, 65},
                {73, 76, 75},
                {65, 55, 115},
                {75, 65, 60},
                {100, 120, 100},
                {100, 100, 100},
                {100, 150, 90},
                {72, 95, 67},
                {90, 110, 80},
                {45, 49, 65},
                {106, 130, 90},
                {95, 100, 79},
                {70, 110, 75}
            };
        
            final int PRECIO_CARAMELO = 10;
        
            // Equipo del jugador
            final int[] equipo = new int[30];
            final int[] nivel = new int[30];
            final int[] experiencia = new int[30];
            final int[] vidaActual = new int[30];
            final int[] vidaMaxima = new int[30];
            final int[] bonusAtaque = new int[30];
            final int[] bonusDefensa = new int[30];
            int[] cantidad = {0};
        
            // Equipo de combate
            final int[] equipoCombate = new int[3];
            int[] cantidadCombate = {0};
        
            // Equipo del rival
            final int[] equipoRival = new int[4];
            final int[] nivelRival = new int[4];
            final int[] vidaActualRival = new int[4];
            int[] cantidadRival = {0};
        
            // Inventario
            int[] caramelos = {0};
            int[] monedas = {0};
        
        
            boolean[] juegoActivo = {true};
            boolean[] puebloAlcanzado = {false};
            boolean[] rutaSegundoGimnasioExplorada = {false};
            boolean[] cuevaFinalExplorada = {false};
        
            // 0 = Nereo, 1 = Volkar, 2 = Damian
            int[] etapaHistoria = {0};


        while (juegoActivo[0]) {
            int opcionPrincipal = mostrarMenuPrincipal(teclado);

            switch (opcionPrincipal) {
                case 1:
                iniciarPartida(teclado, nombres, tipos, nombresAtaques, potenciaAtaques, ataquesPokemon, estadisticas, PRECIO_CARAMELO, equipo, nivel, experiencia, vidaActual, vidaMaxima, bonusAtaque, bonusDefensa, cantidad, equipoCombate, cantidadCombate, equipoRival, nivelRival, vidaActualRival, cantidadRival, caramelos, monedas, juegoActivo, puebloAlcanzado, rutaSegundoGimnasioExplorada, cuevaFinalExplorada, etapaHistoria);
                break;
                case 2:
                System.out.println(ColoresANSI.GRIS + "Saliendo del juego..." + ColoresANSI.RESET);
                juegoActivo[0] = false;
                break;
                default:
                System.out.println(ColoresANSI.ROJO + "Opcion no valida." + ColoresANSI.RESET);
                break;
            }
        }

        teclado.close();
    }

    private static int mostrarMenuPrincipal(Scanner teclado) {
        System.out.println();
        System.out.println(ColoresANSI.AMARILLO + "================================" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.NEGRITA + ColoresANSI.AMARILLO + "   ACADEMIA DE CRIATURAS" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.AMARILLO + "================================" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.AMARILLO + "1." + ColoresANSI.RESET + " Empezar partida");
        System.out.println(ColoresANSI.AMARILLO + "2." + ColoresANSI.RESET + " Salir");
        System.out.print(ColoresANSI.AMARILLO + "Elige una opcion: " + ColoresANSI.RESET);
        return LectorConsola.leerEntero(teclado, "");
    }

    private static void iniciarPartida(Scanner teclado, String[] nombres, String[] tipos, String[] nombresAtaques, int[] potenciaAtaques, int[][] ataquesPokemon, int[][] estadisticas, int PRECIO_CARAMELO, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] bonusAtaque, int[] bonusDefensa, int[] cantidad, int[] equipoCombate, int[] cantidadCombate, int[] equipoRival, int[] nivelRival, int[] vidaActualRival, int[] cantidadRival, int[] caramelos, int[] monedas, boolean[] juegoActivo, boolean[] puebloAlcanzado, boolean[] rutaSegundoGimnasioExplorada, boolean[] cuevaFinalExplorada, int[] etapaHistoria) {
        elegirPokemonInicial(teclado, estadisticas, equipo, nivel, vidaActual, vidaMaxima, cantidad);
        System.out.println();
        System.out.println(ColoresANSI.NEGRITA + ColoresANSI.VERDE + "¡Bienvenido a tu aventura!" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.VERDE + "Tu primer Pokemon es " + nombres[equipo[0]] + "." + ColoresANSI.RESET);

        while (juegoActivo[0]) {
            int opcionAventura = mostrarMenuAventura(teclado);
            gestionarOpcionAventura(opcionAventura, teclado, nombres, tipos, nombresAtaques, potenciaAtaques, ataquesPokemon, estadisticas, PRECIO_CARAMELO, equipo, nivel, experiencia, vidaActual, vidaMaxima, bonusAtaque, bonusDefensa, cantidad, equipoCombate, cantidadCombate, equipoRival, nivelRival, vidaActualRival, cantidadRival, caramelos, monedas, juegoActivo, puebloAlcanzado, rutaSegundoGimnasioExplorada, cuevaFinalExplorada, etapaHistoria);
        }
    }

    private static void elegirPokemonInicial(Scanner teclado, int[][] estadisticas, int[] equipo, int[] nivel, int[] vidaActual, int[] vidaMaxima, int[] cantidad) {
        int opcionInicial;

        System.out.println();
        System.out.println(ColoresANSI.CIAN + "Elige tu Pokemon inicial:" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.AMARILLO + "1." + ColoresANSI.RESET + " " + ColoresANSI.ROJO + "Charmander" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.AMARILLO + "2." + ColoresANSI.RESET + " " + ColoresANSI.AZUL + "Squirtle" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.AMARILLO + "3." + ColoresANSI.RESET + " " + ColoresANSI.VERDE + "Bulbasaur" + ColoresANSI.RESET);
        System.out.print(ColoresANSI.AMARILLO + "Elige tu Pokemon: " + ColoresANSI.RESET);
        opcionInicial = LectorConsola.leerEntero(teclado, "");

        while (opcionInicial < 1 || opcionInicial > 3) {
            System.out.println(ColoresANSI.ROJO + "Opcion no valida." + ColoresANSI.RESET);
            System.out.print(ColoresANSI.AMARILLO + "Elige 1, 2 o 3: " + ColoresANSI.RESET);
            opcionInicial = LectorConsola.leerEntero(teclado, "");
        }

        if (opcionInicial == 1) {
            equipo[cantidad[0]] = 0;
        } else if (opcionInicial == 2) {
            equipo[cantidad[0]] = 2;
        } else {
            equipo[cantidad[0]] = 1;
        }

        nivel[cantidad[0]] = 1;
        vidaActual[cantidad[0]] = estadisticas[equipo[cantidad[0]]][0];
        vidaMaxima[cantidad[0]] = estadisticas[equipo[cantidad[0]]][0];
        cantidad[0]++;
    }

    private static int mostrarMenuAventura(Scanner teclado) {
        System.out.println();
        System.out.println(ColoresANSI.AMARILLO + "================================" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.NEGRITA + ColoresANSI.AMARILLO + "       MENU DE AVENTURA" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.AMARILLO + "================================" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.AMARILLO + "1." + ColoresANSI.RESET + " Seguir jugando");
        System.out.println(ColoresANSI.AMARILLO + "2." + ColoresANSI.RESET + " Ver mis criaturas");
        System.out.println(ColoresANSI.AMARILLO + "3." + ColoresANSI.RESET + " Ir a la tienda");
        System.out.println(ColoresANSI.AMARILLO + "4." + ColoresANSI.RESET + " Ver inventario");
        System.out.println(ColoresANSI.AMARILLO + "5." + ColoresANSI.RESET + " Preparar el equipo del combate");
        System.out.println(ColoresANSI.AMARILLO + "6." + ColoresANSI.RESET + " Usar caramelo");
        System.out.println(ColoresANSI.AMARILLO + "7." + ColoresANSI.RESET + " Salir del juego");
        System.out.print(ColoresANSI.AMARILLO + "Elige una opcion: " + ColoresANSI.RESET);
        return LectorConsola.leerEntero(teclado, "");
    }

    private static void gestionarOpcionAventura(int opcion, Scanner teclado, String[] nombres, String[] tipos, String[] nombresAtaques, int[] potenciaAtaques, int[][] ataquesPokemon, int[][] estadisticas, int PRECIO_CARAMELO, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] bonusAtaque, int[] bonusDefensa, int[] cantidad, int[] equipoCombate, int[] cantidadCombate, int[] equipoRival, int[] nivelRival, int[] vidaActualRival, int[] cantidadRival, int[] caramelos, int[] monedas, boolean[] juegoActivo, boolean[] puebloAlcanzado, boolean[] rutaSegundoGimnasioExplorada, boolean[] cuevaFinalExplorada, int[] etapaHistoria) {
        switch (opcion) {
            case 1:
            seguirHistoria(teclado, nombres, tipos, nombresAtaques, potenciaAtaques, ataquesPokemon, estadisticas, PRECIO_CARAMELO, equipo, nivel, experiencia, vidaActual, vidaMaxima, bonusAtaque, bonusDefensa, cantidad, equipoCombate, cantidadCombate, equipoRival, nivelRival, vidaActualRival, cantidadRival, caramelos, monedas, juegoActivo, puebloAlcanzado, rutaSegundoGimnasioExplorada, cuevaFinalExplorada, etapaHistoria);
            break;
            case 2:
            mostrarCriaturas(nombres, tipos, nombresAtaques, potenciaAtaques, ataquesPokemon, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, bonusAtaque, bonusDefensa, cantidad);
            break;
            case 3:
            irTienda(teclado, PRECIO_CARAMELO, caramelos, monedas);
            break;
            case 4:
            verInventario(caramelos, monedas);
            break;
            case 5:
            prepararEquipoCombate(teclado, nombres, equipo, cantidad, equipoCombate, cantidadCombate);
            break;
            case 6:
            usarCaramelo(teclado, nombres, equipo, nivel, vidaActual, vidaMaxima, bonusAtaque, bonusDefensa, cantidad, caramelos);
            break;
            case 7:
            System.out.println();
            System.out.println(ColoresANSI.GRIS + "Saliendo del juego..." + ColoresANSI.RESET);
            juegoActivo[0] = false;
            break;
            default:
            System.out.println(ColoresANSI.ROJO + "Opcion no valida." + ColoresANSI.RESET);
            break;
        }
    }



    /**
    * Ejecuta un combate usando el equipo que el jugador ya ha preparado.
    * @param nombreRival nombre del entrenador al que nos enfrentamos
    * @param combateFinal indica si se trata del combate contra Damian
    * @return true si se derrota a todo el equipo rival
    */
    private static boolean realizarCombate(String nombreRival, boolean combateFinal, Scanner teclado, String[] nombres, String[] tipos, String[] nombresAtaques, int[] potenciaAtaques, int[][] ataquesPokemon, int[][] estadisticas, int[] equipo, int[] vidaActual, int[] bonusAtaque, int[] bonusDefensa, int[] equipoCombate, int[] cantidadCombate, int[] equipoRival, int[] nivelRival, int[] vidaActualRival, int[] cantidadRival) {
        int pokemonJugadorActual = 0;
        int pokemonRivalActual = 0;

        System.out.println();
        if (combateFinal) {
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.ROJO + "========== COMBATE FINAL ==========" + ColoresANSI.RESET);
        } else {
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.ROJO + "=== EQUIPO DE " + nombreRival.toUpperCase() + " ===" + ColoresANSI.RESET);
        }

        for (int i = 0; i < cantidadRival[0]; i++) {
            System.out.println(ColoresANSI.AMARILLO + (i + 1) + "." + ColoresANSI.RESET + " " + nombres[equipoRival[i]]);
            System.out.println(ColoresANSI.AMARILLO + "Nivel: " + nivelRival[i] + ColoresANSI.RESET);
            System.out.println(ColoresANSI.AMARILLO + "Vida: " + vidaActualRival[i] + ColoresANSI.RESET);
        }

        System.out.println();
        if (!combateFinal) {
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.ROJO + "¡COMIENZA EL COMBATE!" + ColoresANSI.RESET);
        }

        while (pokemonJugadorActual < cantidadCombate[0] && pokemonRivalActual < cantidadRival[0]) {
            int posicionJugador = equipoCombate[pokemonJugadorActual];
            int indicePokemonJugador = equipo[posicionJugador];
            int indicePokemonRival = equipoRival[pokemonRivalActual];

            System.out.println();
            System.out.println(ColoresANSI.CIAN + (combateFinal ? "----------------------------------------" : "--------------------------------") + ColoresANSI.RESET);
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.VERDE + "TU TURNO" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.VERDE + nombres[indicePokemonJugador] + " - Vida: " + vidaActual[posicionJugador] + ColoresANSI.RESET);

            if (combateFinal) {
                System.out.println(ColoresANSI.ROJO + nombres[indicePokemonRival] + " de " + nombreRival + " - Vida: " + vidaActualRival[pokemonRivalActual] + ColoresANSI.RESET);
            } else {
                System.out.println(ColoresANSI.ROJO + nombres[indicePokemonRival] + " - Vida: " + vidaActualRival[pokemonRivalActual] + ColoresANSI.RESET);
            }

            System.out.println();
            System.out.println(ColoresANSI.CIAN + "Elige un ataque:" + ColoresANSI.RESET);
            mostrarAtaques(indicePokemonJugador, nombresAtaques, potenciaAtaques, ataquesPokemon);

            int indiceAtaqueJugador = ataquesPokemon[indicePokemonJugador][leerAtaque(teclado)];
            double multiplicadorJugador = calcularMultiplicador(
            obtenerTipoAtaque(indiceAtaqueJugador), obtenerTipoPokemon(indicePokemonRival, tipos));
            int danoJugador = calcularDanioJugador(indiceAtaqueJugador,
            indicePokemonJugador, indicePokemonRival, posicionJugador, tipos, potenciaAtaques, estadisticas, bonusAtaque);

            System.out.println();
            System.out.println(ColoresANSI.VERDE + nombres[indicePokemonJugador] + " utiliza " + nombresAtaques[indiceAtaqueJugador] + "!" + ColoresANSI.RESET);
            mostrarEfectividad(multiplicadorJugador);
            System.out.println(ColoresANSI.VERDE + "Ha causado " + danoJugador + " puntos de daño." + ColoresANSI.RESET);
            aplicarDanioRival(pokemonRivalActual, danoJugador, vidaActualRival);

            if (vidaActualRival[pokemonRivalActual] == 0) {
                if (combateFinal) {
                    System.out.println(ColoresANSI.ROJO + nombres[indicePokemonRival] + " de " + nombreRival + " ha sido debilitado." + ColoresANSI.RESET);
                } else {
                    System.out.println(ColoresANSI.ROJO + nombres[indicePokemonRival] + " ha sido debilitado." + ColoresANSI.RESET);
                }

                pokemonRivalActual++;
                if (pokemonRivalActual >= cantidadRival[0]) {
                    break;
                }

                System.out.println(ColoresANSI.ROJO + nombreRival + ": ¡Adelante, "
                + nombres[equipoRival[pokemonRivalActual]] + "!" + ColoresANSI.RESET);
                continue;
            }

            System.out.println();
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.ROJO + "TURNO DE " + nombreRival.toUpperCase() + ColoresANSI.RESET);

            int posicionAtaqueRival = (int) (Math.random() * 3);
            int indiceAtaqueRival = ataquesPokemon[indicePokemonRival][posicionAtaqueRival];
            double multiplicadorRival = calcularMultiplicador(
            obtenerTipoAtaque(indiceAtaqueRival), obtenerTipoPokemon(indicePokemonJugador, tipos));
            int danoRival = calcularDanioRival(indiceAtaqueRival,
            indicePokemonRival, indicePokemonJugador, posicionJugador, tipos, potenciaAtaques, estadisticas, bonusDefensa);

            System.out.println(ColoresANSI.ROJO + nombres[indicePokemonRival] + " utiliza " + nombresAtaques[indiceAtaqueRival] + "!" + ColoresANSI.RESET);
            mostrarEfectividad(multiplicadorRival);
            System.out.println(ColoresANSI.ROJO + "Ha causado " + danoRival + " puntos de daño." + ColoresANSI.RESET);
            aplicarDanioJugador(posicionJugador, danoRival, vidaActual);

            if (vidaActual[posicionJugador] == 0) {
                System.out.println(ColoresANSI.ROJO + nombres[indicePokemonJugador] + " ha sido debilitado." + ColoresANSI.RESET);
                pokemonJugadorActual++;

                if (pokemonJugadorActual >= cantidadCombate[0]) {
                    System.out.println(ColoresANSI.ROJO + "¡Te has quedado sin Pokemon!" + ColoresANSI.RESET);
                    break;
                }

                int siguientePokemon = equipo[equipoCombate[pokemonJugadorActual]];
                System.out.println(ColoresANSI.VERDE + "¡Adelante, " + nombres[siguientePokemon] + "!" + ColoresANSI.RESET);
            }
        }

        System.out.println();
        if (combateFinal) {
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.MORADO + "========== FIN DEL COMBATE FINAL ==========" + ColoresANSI.RESET);
        } else {
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.MORADO + "========== FIN DEL COMBATE ==========" + ColoresANSI.RESET);
        }

        return pokemonRivalActual >= cantidadRival[0];
    }

    /** Muestra el mensaje de efectividad cuando el ataque tiene ventaja o desventaja. */
    private static void mostrarEfectividad(double multiplicador) {
        if (multiplicador > 1.0) {
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.VERDE + "¡Es muy eficaz!" + ColoresANSI.RESET);
        } else if (multiplicador < 1.0) {
            System.out.println(ColoresANSI.AMARILLO + "No es muy eficaz..." + ColoresANSI.RESET);
        }
    }

    // Parte 2: Historia principal. Cada metodo representa una etapa de la aventura.
    /** Encuentra una criatura aleatoria y la añade al equipo si hay espacio. */
    private static void capturarPokemonAleatorio(String[] nombres, int[][] estadisticas, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] cantidad) {
        int indicePokemon = (int) (Math.random() * nombres.length);
        System.out.println(ColoresANSI.VERDE + "¡Has encontrado a " + nombres[indicePokemon] + "!" + ColoresANSI.RESET);

        if (cantidad[0] < equipo.length) {
            equipo[cantidad[0]] = indicePokemon;
            nivel[cantidad[0]] = 1;
            experiencia[cantidad[0]] = 0;
            vidaActual[cantidad[0]] = estadisticas[indicePokemon][0];
            vidaMaxima[cantidad[0]] = estadisticas[indicePokemon][0];
            cantidad[0]++;
            System.out.println(ColoresANSI.VERDE + nombres[indicePokemon] + " se ha unido a tu equipo." + ColoresANSI.RESET);
        } else {
            System.out.println(ColoresANSI.ROJO + "Tu equipo esta lleno." + ColoresANSI.RESET);
        }
    }

    /** Reparte 100 puntos de experiencia a cada criatura del equipo de combate. */
    private static void repartirExperiencia(String[] nombres, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] bonusAtaque, int[] bonusDefensa, int[] equipoCombate, int[] cantidadCombate) {
        for (int i = 0; i < cantidadCombate[0]; i++) {
            int posicionEquipo = equipoCombate[i];

            if (nivel[posicionEquipo] < 100) {
                experiencia[posicionEquipo] += 100;

                if (experiencia[posicionEquipo] >= 100) {
                    experiencia[posicionEquipo] -= 100;
                    nivel[posicionEquipo]++;
                    System.out.println(ColoresANSI.NEGRITA + ColoresANSI.VERDE + nombres[equipo[posicionEquipo]]
                    + " ha subido al nivel " + nivel[posicionEquipo] + "!" + ColoresANSI.RESET);

                    vidaMaxima[posicionEquipo] += 3;
                    vidaActual[posicionEquipo] += 3;
                    bonusAtaque[posicionEquipo] += 3;
                    bonusDefensa[posicionEquipo] += 3;
                    System.out.println(ColoresANSI.VERDE + "¡Sus estadisticas han aumentado en 3 puntos!" + ColoresANSI.RESET);
                }
            } else {
                System.out.println(ColoresANSI.ROJO + nombres[equipo[posicionEquipo]]
                + " ya ha alcanzado el nivel maximo." + ColoresANSI.RESET);
            }

            System.out.println(ColoresANSI.AMARILLO + "Experiencia: " + experiencia[posicionEquipo] + "/100" + ColoresANSI.RESET);
        }
    }

    private static void seguirHistoria(Scanner teclado, String[] nombres, String[] tipos, String[] nombresAtaques, int[] potenciaAtaques, int[][] ataquesPokemon, int[][] estadisticas, int PRECIO_CARAMELO, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] bonusAtaque, int[] bonusDefensa, int[] cantidad, int[] equipoCombate, int[] cantidadCombate, int[] equipoRival, int[] nivelRival, int[] vidaActualRival, int[] cantidadRival, int[] caramelos, int[] monedas, boolean[] juegoActivo, boolean[] puebloAlcanzado, boolean[] rutaSegundoGimnasioExplorada, boolean[] cuevaFinalExplorada, int[] etapaHistoria) {
        int etapaInicio = etapaHistoria[0];
        historiaPuebloRoca(teclado, nombres, tipos, nombresAtaques, potenciaAtaques, ataquesPokemon, estadisticas, PRECIO_CARAMELO, equipo, nivel, experiencia, vidaActual, vidaMaxima, bonusAtaque, bonusDefensa, cantidad, equipoCombate, cantidadCombate, equipoRival, nivelRival, vidaActualRival, cantidadRival, caramelos, monedas, puebloAlcanzado, etapaHistoria);
        historiaCiudadBrasal(etapaInicio, teclado, nombres, tipos, nombresAtaques, potenciaAtaques, ataquesPokemon, estadisticas, PRECIO_CARAMELO, equipo, nivel, experiencia, vidaActual, vidaMaxima, bonusAtaque, bonusDefensa, cantidad, equipoCombate, cantidadCombate, equipoRival, nivelRival, vidaActualRival, cantidadRival, caramelos, monedas, rutaSegundoGimnasioExplorada, etapaHistoria);
        historiaSantuario(etapaInicio, teclado, nombres, tipos, nombresAtaques, potenciaAtaques, ataquesPokemon, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, bonusAtaque, bonusDefensa, cantidad, equipoCombate, cantidadCombate, equipoRival, nivelRival, vidaActualRival, cantidadRival, caramelos, monedas, juegoActivo, cuevaFinalExplorada, etapaHistoria);
    }

    private static void explorarArbusto(Scanner teclado, String[] nombres, int[][] estadisticas, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] cantidad, int[] caramelos, int[] monedas) {


        System.out.println();
        System.out.println("Sigues avanzando en tu aventura...");
        System.out.println("Llegas a un bosque y encuentras");
        System.out.println("un arbusto que parece esconder algo.");

        char respuesta;

        do {
            System.out.println();
            System.out.println(ColoresANSI.CIAN + "¿Quieres mirar en el arbusto?" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.VERDE + ColoresANSI.NEGRITA + "S" + ColoresANSI.RESET + " = Mirar");
            System.out.println(ColoresANSI.ROJO + ColoresANSI.NEGRITA + "N" + ColoresANSI.RESET + " = Pasar de largo");
            System.out.print(ColoresANSI.AMARILLO + "Tu respuesta: " + ColoresANSI.RESET);

            respuesta = teclado.next().charAt(0);

            if (respuesta != 'S' && respuesta != 's' && respuesta != 'N' && respuesta != 'n') {
                System.out.println(ColoresANSI.ROJO + "Respuesta no valida. Escribe S o N." + ColoresANSI.RESET);
            }

        } while (respuesta != 'S' && respuesta != 's' && respuesta != 'N' && respuesta != 'n');

        if (respuesta == 'S' || respuesta == 's') {

            int evento = (int) (Math.random() * 12) + 1;

            switch (evento) {

                case 1:
                monedas[0] = monedas[0] + 10;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 10 monedas." + ColoresANSI.RESET);
                break;

                case 2:
                monedas[0] = monedas[0] + 50;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 50 monedas." + ColoresANSI.RESET);
                break;

                case 3:
                monedas[0] = monedas[0] + 100;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 100 monedas." + ColoresANSI.RESET);
                break;

                case 4:
                monedas[0] = monedas[0] + 500;
                System.out.println(ColoresANSI.VERDE + "¡GUAU! Has encontrado 500 monedas." + ColoresANSI.RESET);
                break;

                case 5:
                caramelos[0] = caramelos[0] + 1;
                System.out.println(ColoresANSI.VERDE + "Has encontrado un caramelo." + ColoresANSI.RESET);
                break;

                case 6:
                caramelos[0] = caramelos[0] + 3;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 3 caramelos." + ColoresANSI.RESET);
                break;

                case 7:
                caramelos[0] = caramelos[0] + 5;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 5 caramelos." + ColoresANSI.RESET);
                break;

                case 8:
                caramelos[0] = caramelos[0] + 12;
                System.out.println(ColoresANSI.VERDE + "¡Has encontrado 12 caramelos!" + ColoresANSI.RESET);
                break;

                case 9:
                System.out.println(ColoresANSI.ROJO + ColoresANSI.NEGRITA + "Ladron:" + ColoresANSI.RESET + " ¡Dame 50 monedas!");
                if (monedas[0] >= 50) {
                    monedas[0] = monedas[0] - 50;
                    System.out.println(ColoresANSI.ROJO + "Te he quitado 50 monedas JAJAJA." + ColoresANSI.RESET);
                } else {
                    System.out.println(ColoresANSI.ROJO + "No tienes tantas monedas. Esta vez te has salvado." + ColoresANSI.RESET);
                }
                break;

                case 10:
                capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                break;


                case 11:
                capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                break;

                case 12:
                capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                break;
            }

        } else {
            System.out.println(ColoresANSI.GRIS + "Pasas de largo y continuas tu aventura." + ColoresANSI.RESET);
        }


    }

    private static void explorarRuinas(Scanner teclado, String[] nombres, int[][] estadisticas, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] cantidad, int[] caramelos, int[] monedas) {

        System.out.println();
        System.out.println("Sigues avanzando en tu aventura...");
        System.out.println("Llegas a unas ruinas abandonadas.");
        System.out.println("Entras y encuentras un cofre lleno de polvo.");

        char respuesta2;

        do {
            System.out.println();
            System.out.println(ColoresANSI.CIAN + "¿Quieres abrir el cofre?" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.VERDE + ColoresANSI.NEGRITA + "S" + ColoresANSI.RESET + " = Abrir");
            System.out.println(ColoresANSI.ROJO + ColoresANSI.NEGRITA + "N" + ColoresANSI.RESET + " = Dejarlo ahi");
            System.out.print(ColoresANSI.AMARILLO + "Tu respuesta: " + ColoresANSI.RESET);

            respuesta2 = teclado.next().charAt(0);

            if (respuesta2 != 'S' && respuesta2 != 's' && respuesta2 != 'N' && respuesta2 != 'n') {
                System.out.println(ColoresANSI.ROJO + "Respuesta no valida. Escribe S o N." + ColoresANSI.RESET);
            }

        } while (respuesta2 != 'S' && respuesta2 != 's' && respuesta2 != 'N' && respuesta2 != 'n');

        if (respuesta2 == 'S' || respuesta2 == 's') {

            int eventoRuinas = (int) (Math.random() * 12) + 1;

            switch (eventoRuinas) {

                case 1:
                monedas[0] = monedas[0] + 50;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 50 monedas." + ColoresANSI.RESET);
                break;

                case 2:
                monedas[0] = monedas[0] + 100;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 100 monedas." + ColoresANSI.RESET);
                break;

                case 3:
                monedas[0] = monedas[0] + 500;
                System.out.println(ColoresANSI.VERDE + "¡Has encontrado 500 monedas!" + ColoresANSI.RESET);
                break;

                case 4:
                caramelos[0] = caramelos[0] + 3;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 3 caramelos." + ColoresANSI.RESET);
                break;

                case 5:
                caramelos[0] = caramelos[0] + 5;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 5 caramelos." + ColoresANSI.RESET);
                break;

                case 6:
                caramelos[0] = caramelos[0] + 12;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 12 caramelos." + ColoresANSI.RESET);
                break;

                case 7:
                System.out.println(ColoresANSI.ROJO + ColoresANSI.NEGRITA + "Ladron:" + ColoresANSI.RESET + " ¡Dame 50 monedas!");
                if (monedas[0] >= 50) {
                    monedas[0] = monedas[0] - 50;
                    System.out.println(ColoresANSI.ROJO + "Te he quitado 50 monedas." + ColoresANSI.RESET);
                } else {
                    System.out.println(ColoresANSI.ROJO + "No tienes suficientes monedas." + ColoresANSI.RESET);
                }
                break;

                case 8:
                System.out.println(ColoresANSI.ROJO + ColoresANSI.NEGRITA + "Ladron:" + ColoresANSI.RESET + " ¡Dame 80 monedas!");
                if (monedas[0] >= 80) {
                    monedas[0] = monedas[0] - 80;
                    System.out.println(ColoresANSI.ROJO + "Te he quitado 80 monedas." + ColoresANSI.RESET);
                } else {
                    System.out.println(ColoresANSI.ROJO + "No tienes suficientes monedas." + ColoresANSI.RESET);
                }
                break;

                case 9:

                capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                break;

                case 10:
                capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                break;

                case 11:
                capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                break;

                case 12:

                capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                break;
            }

        } else {
            System.out.println(ColoresANSI.GRIS + "Dejas el cofre donde esta y continuas tu camino." + ColoresANSI.RESET);
        }


    }

    private static void explorarBosqueYRuinas(Scanner teclado, String[] nombres, int[][] estadisticas, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] cantidad, int[] caramelos, int[] monedas, boolean[] puebloAlcanzado) {
        if (!puebloAlcanzado[0]) {
            explorarArbusto(teclado, nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad, caramelos, monedas);

            // SEGUNDO EVENTO: RUINAS
            explorarRuinas(teclado, nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad, caramelos, monedas);

            System.out.println();
            System.out.println("Despues de explorar las ruinas, sigues tu camino...");
            System.out.println("A lo lejos ves un pueblo.");
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.CIAN + "¡Has llegado a Pueblo de Roca!" + ColoresANSI.RESET);
            System.out.println("Aqui se encuentra el primer gimnasio.");
            puebloAlcanzado[0] = true;
        }
    }

    private static void gestionarServiciosPuebloRoca(Scanner teclado, int PRECIO_CARAMELO, int[] vidaActual, int[] vidaMaxima, int[] cantidad, int[] caramelos, int[] monedas) {
        boolean enPueblo = true;

        while (enPueblo) {
            System.out.println();
            System.out.println(ColoresANSI.AMARILLO + "================================" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.AMARILLO + "          PUEBLO DE ROCA" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.AMARILLO + "================================" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.AMARILLO + "1." + ColoresANSI.RESET + " Visitar el Centro Pokemon");
            System.out.println(ColoresANSI.AMARILLO + "2." + ColoresANSI.RESET + " Visitar la tienda");
            System.out.println(ColoresANSI.AMARILLO + "3." + ColoresANSI.RESET + " Ver inventario");
            System.out.println(ColoresANSI.AMARILLO + "4." + ColoresANSI.RESET + " Continuar hacia el primer gimnasio");
            System.out.print(ColoresANSI.AMARILLO + "Elige una opcion: " + ColoresANSI.RESET);

            int opcionPueblo = LectorConsola.leerEntero(teclado, "");

            switch (opcionPueblo) {
                case 1:
                System.out.println();
                System.out.println(ColoresANSI.NEGRITA + ColoresANSI.CIAN + "=== CENTRO POKEMON ===" + ColoresANSI.RESET);
                curarEquipoCompleto(vidaActual, vidaMaxima, cantidad);
                System.out.println(ColoresANSI.VERDE + "¡Todos tus Pokemon han recuperado su vida!" + ColoresANSI.RESET);
                break;
                case 2:
                irTienda(teclado, PRECIO_CARAMELO, caramelos, monedas);
                break;
                case 3:
                verInventario(caramelos, monedas);
                break;
                case 4:
                enPueblo = false;
                break;
                default:
                System.out.println(ColoresANSI.ROJO + "Opcion no valida." + ColoresANSI.RESET);
                break;
            }
        }
    }


    private static void historiaPuebloRoca(Scanner teclado, String[] nombres, String[] tipos, String[] nombresAtaques, int[] potenciaAtaques, int[][] ataquesPokemon, int[][] estadisticas, int PRECIO_CARAMELO, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] bonusAtaque, int[] bonusDefensa, int[] cantidad, int[] equipoCombate, int[] cantidadCombate, int[] equipoRival, int[] nivelRival, int[] vidaActualRival, int[] cantidadRival, int[] caramelos, int[] monedas, boolean[] puebloAlcanzado, int[] etapaHistoria) {
        // =====================================
        // PRIMERA PARTE: BOSQUE Y RUINAS
        // =====================================

        explorarBosqueYRuinas(teclado, nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad, caramelos, monedas, puebloAlcanzado);

        // =====================================
        // PUEBLO DE ROCA: SERVICIOS
        // =====================================

        if (etapaHistoria[0] == 0) {

            gestionarServiciosPuebloRoca(teclado, PRECIO_CARAMELO, vidaActual, vidaMaxima, cantidad, caramelos, monedas);

            // =====================================
            // PRIMER GIMNASIO: NEREO
            // =====================================

            System.out.println();
            System.out.println(ColoresANSI.AMARILLO + "================================" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.AMARILLO + "          PRIMER GIMNASIO" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.AMARILLO + "================================" + ColoresANSI.RESET);
            System.out.println("Entras al gimnasio y ves una enorme piscina en el centro.");
            System.out.println("Al fondo se encuentra Nereo, especialista en Pokemon de tipo Agua.");
            System.out.println(ColoresANSI.AZUL + ColoresANSI.NEGRITA + "Nereo:" + ColoresANSI.RESET + " Bienvenido. ¡Prepara a tus Pokemon porque vas a necesitar suerte!");

            equipoRival[0] = 2;
            equipoRival[1] = 5;

            nivelRival[0] = 1;
            nivelRival[1] = 1;

            cantidadRival[0] = 2;

            for (int i = 0; i < cantidadRival[0]; i++) {
                vidaActualRival[i] = estadisticas[equipoRival[i]][0];
            }

            if (cantidadCombate[0] == 0) {
                System.out.println();
                System.out.println(ColoresANSI.ROJO + "No tienes ningun Pokemon preparado para combatir." + ColoresANSI.RESET);
                System.out.println(ColoresANSI.CIAN + "Vuelve al menu y prepara tu equipo." + ColoresANSI.RESET);
            } else {
                boolean combateGanado = realizarCombate("Nereo", false, teclado, nombres, tipos, nombresAtaques, potenciaAtaques, ataquesPokemon, estadisticas, equipo, vidaActual, bonusAtaque, bonusDefensa, equipoCombate, cantidadCombate, equipoRival, nivelRival, vidaActualRival, cantidadRival);

                if (combateGanado) {

                    System.out.println(ColoresANSI.NEGRITA + ColoresANSI.VERDE + "¡HAS GANADO EL COMBATE!" + ColoresANSI.RESET);
                    System.out.println(ColoresANSI.AZUL + ColoresANSI.NEGRITA + "Nereo:" + ColoresANSI.RESET + " No puede ser... Has ganado.");
                    System.out.println(ColoresANSI.AZUL + ColoresANSI.NEGRITA + "Nereo:" + ColoresANSI.RESET + " Has conseguido la primera medalla. Sigue hacia Ciudad Brasal.");

                    etapaHistoria[0] = 1;

                    System.out.println();
                    System.out.println(ColoresANSI.VERDE + "Tus Pokemon reciben 100 puntos de experiencia." + ColoresANSI.RESET);

                    repartirExperiencia(nombres, equipo, nivel, experiencia, vidaActual, vidaMaxima, bonusAtaque, bonusDefensa, equipoCombate, cantidadCombate);

                } else {
                    System.out.println(ColoresANSI.NEGRITA + ColoresANSI.ROJO + "HAS PERDIDO EL COMBATE..." + ColoresANSI.RESET);
                    System.out.println(ColoresANSI.AZUL + ColoresANSI.NEGRITA + "Nereo:" + ColoresANSI.RESET + " ¡Te falta mucho entrenamiento!");
                    System.out.println(ColoresANSI.CIAN + "Puedes curarte y volver a intentarlo." + ColoresANSI.RESET);
                }
            }
        }

    }

    private static void explorarCuevaEco(Scanner teclado, String[] nombres, int[][] estadisticas, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] cantidad, int[] caramelos, int[] monedas) {

        System.out.println();
        System.out.println(ColoresANSI.AMARILLO + "================================================" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.NEGRITA + ColoresANSI.AMARILLO + "                CUEVA DEL ECO" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.AMARILLO + "================================================" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.CIAN + "¿Quieres explorar la Cueva del Eco?" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.AMARILLO + "1." + ColoresANSI.RESET + " Entrar en la cueva");
        System.out.println(ColoresANSI.AMARILLO + "2." + ColoresANSI.RESET + " Continuar hacia Ciudad Brasal");
        System.out.print(ColoresANSI.AMARILLO + "Elige una opcion: " + ColoresANSI.RESET);

        int opcionCueva = LectorConsola.leerEntero(teclado, "");

        while (opcionCueva < 1 || opcionCueva > 2) {
            System.out.print(ColoresANSI.ROJO + "Opcion no valida. Elige 1 o 2: " + ColoresANSI.RESET);
            opcionCueva = LectorConsola.leerEntero(teclado, "");
        }

        if (opcionCueva == 1) {

            int hallazgo = (int) (Math.random() * 8) + 1;

            System.out.println();
            System.out.println("Te adentras en la cueva y encuentras algo entre las rocas...");

            switch (hallazgo) {

                case 1:
                monedas[0] = monedas[0] + 100;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 100 monedas." + ColoresANSI.RESET);
                break;

                case 2:
                monedas[0] = monedas[0] + 200;
                System.out.println(ColoresANSI.VERDE + "¡Un pequeño tesoro! Has encontrado 200 monedas." + ColoresANSI.RESET);
                break;

                case 3:
                caramelos[0] = caramelos[0] + 3;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 3 caramelos." + ColoresANSI.RESET);
                break;

                case 4:
                monedas[0] = monedas[0] + 50;
                caramelos[0] = caramelos[0] + 2;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 50 monedas y 2 caramelos." + ColoresANSI.RESET);
                break;

                case 5:
                System.out.println(ColoresANSI.ROJO + "Un ladron aparece y te exige 50 monedas." + ColoresANSI.RESET);

                if (monedas[0] >= 50) {
                    monedas[0] = monedas[0] - 50;
                    System.out.println(ColoresANSI.ROJO + "El ladron huye con tus 50 monedas." + ColoresANSI.RESET);
                } else {
                    System.out.println(ColoresANSI.ROJO + "No tienes 50 monedas. El ladron se marcha." + ColoresANSI.RESET);
                }
                break;

                case 6:

                capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                break;
                case 7:

                capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                break;
                case 8:

                capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                break;
            }

        } else {
            System.out.println(ColoresANSI.GRIS + "Decides no entrar y sigues tu camino." + ColoresANSI.RESET);
        }


    }

    private static void explorarLagoReflejos(Scanner teclado, String[] nombres, int[][] estadisticas, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] cantidad, int[] caramelos, int[] monedas) {

        System.out.println();
        System.out.println(ColoresANSI.AMARILLO + "================================================" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.NEGRITA + ColoresANSI.AMARILLO + "             EL LAGO DE LOS REFLEJOS" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.AMARILLO + "================================================" + ColoresANSI.RESET);
        System.out.println("Despues de dejar atras la cueva, continuas por un sendero");
        System.out.println("que desciende hasta un enorme lago.");
        System.out.println("El agua esta completamente tranquila y refleja las montañas.");
        System.out.println();
        System.out.println("De repente, algo brillante aparece flotando en medio del lago.");
        System.out.println("Parece una pequeña caja que se mueve lentamente con el agua.");
        System.out.println();
        System.out.println(ColoresANSI.CIAN + ColoresANSI.NEGRITA + "Hannibal:" + ColoresANSI.RESET + " ¿Que sera eso? Parece que podria contener algo...");

        char respuestaLago;

        do {
            System.out.println();
            System.out.println(ColoresANSI.CIAN + "¿Quieres acercarte para intentar coger el objeto?" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.VERDE + ColoresANSI.NEGRITA + "S" + ColoresANSI.RESET + " = Acercarme al objeto");
            System.out.println(ColoresANSI.ROJO + ColoresANSI.NEGRITA + "N" + ColoresANSI.RESET + " = Continuar mi camino");
            System.out.print(ColoresANSI.AMARILLO + "Tu respuesta: " + ColoresANSI.RESET);

            respuestaLago = teclado.next().charAt(0);

            if (respuestaLago != 'S' && respuestaLago != 's' && respuestaLago != 'N' && respuestaLago != 'n') {
                System.out.println(ColoresANSI.ROJO + "Respuesta no valida. Escribe S o N." + ColoresANSI.RESET);
            }

        } while (respuestaLago != 'S' && respuestaLago != 's' && respuestaLago != 'N' && respuestaLago != 'n');

        if (respuestaLago == 'S' || respuestaLago == 's') {

            System.out.println();
            System.out.println("Te acercas a la orilla y consigues recuperar la caja.");
            System.out.println("Al abrirla, descubres que contiene algo inesperado...");

            int hallazgoLago = (int) (Math.random() * 10) + 1;

            switch (hallazgoLago) {

                case 1:
                monedas[0] += 100;
                System.out.println(ColoresANSI.VERDE + "¡Has encontrado 100 monedas dentro de la caja!" + ColoresANSI.RESET);
                break;

                case 2:
                monedas[0] += 300;
                System.out.println(ColoresANSI.VERDE + "¡Increible! Has encontrado 300 monedas." + ColoresANSI.RESET);
                break;

                case 3:
                caramelos[0] += 5;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 5 caramelos." + ColoresANSI.RESET);
                break;

                case 4:
                monedas[0] += 50;
                caramelos[0] += 3;
                System.out.println(ColoresANSI.VERDE + "Has encontrado 50 monedas y 3 caramelos." + ColoresANSI.RESET);
                break;

                case 5:
                System.out.println(ColoresANSI.ROJO + "¡La caja estaba preparada como una trampa!" + ColoresANSI.RESET);
                System.out.println(ColoresANSI.ROJO + "Un ladron aparece desde unos arbustos y te exige 100 monedas." + ColoresANSI.RESET);

                if (monedas[0] >= 100) {
                    monedas[0] -= 100;
                    System.out.println(ColoresANSI.ROJO + "El ladron consigue escapar con tus 100 monedas." + ColoresANSI.RESET);
                } else {
                    System.out.println(ColoresANSI.ROJO + "No tienes suficientes monedas y el ladron se marcha." + ColoresANSI.RESET);
                }
                break;

                case 6:
                monedas[0] += 200;
                System.out.println(ColoresANSI.VERDE + "¡Has encontrado una bolsa escondida con 200 monedas!" + ColoresANSI.RESET);
                break;

                case 7:
                caramelos[0] += 8;
                System.out.println(ColoresANSI.VERDE + "¡Que suerte! Has encontrado 8 caramelos." + ColoresANSI.RESET);
                break;

                case 8:
                capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                break;
                case 9:
                capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                break;
                case 10:

                capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                break;
            }

        } else {
            System.out.println();
            System.out.println(ColoresANSI.CIAN + ColoresANSI.NEGRITA + "Hannibal:" + ColoresANSI.RESET + " No tengo tiempo para detenerme.");
            System.out.println(ColoresANSI.GRIS + "Decides dejar el objeto flotando y continuar tu camino." + ColoresANSI.RESET);
        }

        // ENCUENTRO CON DAMIAN
        System.out.println();
        System.out.println("Al abandonar el lago, escuchas una voz familiar.");
        System.out.println(ColoresANSI.MORADO + ColoresANSI.NEGRITA + "Damián:" + ColoresANSI.RESET + " Vaya, Hannibal. Veo que has conseguido una medalla.");
        System.out.println(ColoresANSI.CIAN + ColoresANSI.NEGRITA + "Hannibal:" + ColoresANSI.RESET + " Damián. ¿Desde cuando te dedicas a seguirme?");
        System.out.println(ColoresANSI.MORADO + ColoresANSI.NEGRITA + "Damián:" + ColoresANSI.RESET + " No te hagas ilusiones. Solo quiero asegurarme de que");
        System.out.println("no llegues a ser mejor entrenador que yo.");
        System.out.println(ColoresANSI.CIAN + ColoresANSI.NEGRITA + "Hannibal:" + ColoresANSI.RESET + " Si quieres demostrar algo, gana tus propias medallas.");
        System.out.println(ColoresANSI.MORADO + ColoresANSI.NEGRITA + "Damián:" + ColoresANSI.RESET + " Disfruta de tu pequeña victoria. En Ciudad Brasal");
        System.out.println("descubriras que todavia estas muy lejos de mi nivel.");
        System.out.println("Damián se marcha por un sendero distinto.");
        System.out.println();
        System.out.println("A lo lejos distingues las chimeneas de Ciudad Brasal.");
        System.out.println(ColoresANSI.NEGRITA + ColoresANSI.CIAN + "¡Has llegado al pueblo del segundo gimnasio!" + ColoresANSI.RESET);


    }

    private static void explorarCaminoCiudadBrasal(Scanner teclado, String[] nombres, int[][] estadisticas, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] cantidad, int[] caramelos, int[] monedas, boolean[] rutaSegundoGimnasioExplorada) {
        if (!rutaSegundoGimnasioExplorada[0]) {

            System.out.println();
            System.out.println(ColoresANSI.AMARILLO + "================================================" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.AMARILLO + "          EL CAMINO A CIUDAD BRASAL" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.AMARILLO + "================================================" + ColoresANSI.RESET);
            System.out.println("Tras conseguir la primera medalla, abandonas Pueblo de Roca.");
            System.out.println("Tu siguiente destino es Ciudad Brasal, donde se encuentra");
            System.out.println("el segundo gimnasio de la region de Valthera.");
            System.out.println();
            System.out.println(ColoresANSI.CIAN + ColoresANSI.NEGRITA + "Hannibal:" + ColoresANSI.RESET + " Nereo era fuerte, pero no pienso detenerme aqui.");
            System.out.println("Mientras avanzas, el camino se estrecha entre las montañas.");
            System.out.println("Una cueva oscura aparece junto al sendero.");
            System.out.println("En la entrada hay unas cajas abandonadas y varias huellas.");

            // EVENTO 1: CUEVA DEL ECO
            explorarCuevaEco(teclado, nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad, caramelos, monedas);

            // EVENTO 2: LAGO DE LOS REFLEJOS
            explorarLagoReflejos(teclado, nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad, caramelos, monedas);

            rutaSegundoGimnasioExplorada[0] = true;
        }
    }

    private static void gestionarServiciosCiudadBrasal(Scanner teclado, int PRECIO_CARAMELO, int[] vidaActual, int[] vidaMaxima, int[] cantidad, int[] caramelos, int[] monedas) {
        boolean enCiudadBrasal = true;

        while (enCiudadBrasal) {
            System.out.println();
            System.out.println(ColoresANSI.AMARILLO + "================================" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.AMARILLO + "          CIUDAD BRASAL" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.AMARILLO + "================================" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.AMARILLO + "1." + ColoresANSI.RESET + " Visitar el Centro Pokemon");
            System.out.println(ColoresANSI.AMARILLO + "2." + ColoresANSI.RESET + " Visitar la tienda");
            System.out.println(ColoresANSI.AMARILLO + "3." + ColoresANSI.RESET + " Ver inventario");
            System.out.println(ColoresANSI.AMARILLO + "4." + ColoresANSI.RESET + " Continuar hacia el segundo gimnasio");
            System.out.print(ColoresANSI.AMARILLO + "Elige una opcion: " + ColoresANSI.RESET);

            int opcionCiudad = LectorConsola.leerEntero(teclado, "");

            switch (opcionCiudad) {
                case 1:
                System.out.println();
                System.out.println(ColoresANSI.NEGRITA + ColoresANSI.CIAN + "=== CENTRO POKEMON ===" + ColoresANSI.RESET);
                curarEquipoCompleto(vidaActual, vidaMaxima, cantidad);
                System.out.println(ColoresANSI.VERDE + "¡Todos tus Pokemon han recuperado su vida!" + ColoresANSI.RESET);
                break;
                case 2:
                irTienda(teclado, PRECIO_CARAMELO, caramelos, monedas);
                break;
                case 3:
                verInventario(caramelos, monedas);
                break;
                case 4:
                enCiudadBrasal = false;
                break;
                default:
                System.out.println(ColoresANSI.ROJO + "Opcion no valida." + ColoresANSI.RESET);
                break;
            }
        }
    }


    private static void historiaCiudadBrasal(int etapaInicio, Scanner teclado, String[] nombres, String[] tipos, String[] nombresAtaques, int[] potenciaAtaques, int[][] ataquesPokemon, int[][] estadisticas, int PRECIO_CARAMELO, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] bonusAtaque, int[] bonusDefensa, int[] cantidad, int[] equipoCombate, int[] cantidadCombate, int[] equipoRival, int[] nivelRival, int[] vidaActualRival, int[] cantidadRival, int[] caramelos, int[] monedas, boolean[] rutaSegundoGimnasioExplorada, int[] etapaHistoria) {
        // =====================================
        // SEGUNDA PARTE: CAMINO A CIUDAD BRASAL
        // =====================================

        if (etapaInicio == 1 && etapaHistoria[0] == 1) {

            explorarCaminoCiudadBrasal(teclado, nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad, caramelos, monedas, rutaSegundoGimnasioExplorada);

            // =====================================
            // CIUDAD BRASAL: SERVICIOS
            // =====================================

            gestionarServiciosCiudadBrasal(teclado, PRECIO_CARAMELO, vidaActual, vidaMaxima, cantidad, caramelos, monedas);

            // =====================================
            // SEGUNDO GIMNASIO: VOLKAR
            // =====================================

            System.out.println();
            System.out.println(ColoresANSI.AMARILLO + "================================" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.AMARILLO + "          SEGUNDO GIMNASIO" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.AMARILLO + "================================" + ColoresANSI.RESET);
            System.out.println("Entras en un gimnasio rodeado de roca volcanica y rios de lava.");
            System.out.println(ColoresANSI.ROJO + ColoresANSI.NEGRITA + "Volkar:" + ColoresANSI.RESET + " Soy Volkar, lider de tipo Fuego de Ciudad Brasal.");
            System.out.println(ColoresANSI.ROJO + ColoresANSI.NEGRITA + "Volkar:" + ColoresANSI.RESET + " Nereo me ha hablado de ti, pero no creas que sera facil.");
            System.out.println(ColoresANSI.ROJO + ColoresANSI.NEGRITA + "Volkar:" + ColoresANSI.RESET + " ¡Mi equipo te hara arder! ¡QUE COMIENCE EL COMBATE!");

            equipoRival[0] = 0;
            equipoRival[1] = 3;
            equipoRival[2] = 10;

            nivelRival[0] = 3;
            nivelRival[1] = 4;
            nivelRival[2] = 4;

            cantidadRival[0] = 3;

            for (int i = 0; i < cantidadRival[0]; i++) {
                vidaActualRival[i] = estadisticas[equipoRival[i]][0];
            }

            if (cantidadCombate[0] == 0) {
                System.out.println();
                System.out.println(ColoresANSI.ROJO + "No tienes ningun Pokemon preparado para combatir." + ColoresANSI.RESET);
                System.out.println(ColoresANSI.CIAN + "Vuelve al menu y prepara tu equipo." + ColoresANSI.RESET);
            } else {

                boolean combateGanado = realizarCombate("Volkar", false, teclado, nombres, tipos, nombresAtaques, potenciaAtaques, ataquesPokemon, estadisticas, equipo, vidaActual, bonusAtaque, bonusDefensa, equipoCombate, cantidadCombate, equipoRival, nivelRival, vidaActualRival, cantidadRival);

                if (combateGanado) {

                    System.out.println(ColoresANSI.NEGRITA + ColoresANSI.VERDE + "¡HAS GANADO EL COMBATE!" + ColoresANSI.RESET);
                    System.out.println(ColoresANSI.ROJO + ColoresANSI.NEGRITA + "Volkar:" + ColoresANSI.RESET + " No puede ser... Has ganado.");
                    System.out.println(ColoresANSI.ROJO + ColoresANSI.NEGRITA + "Volkar:" + ColoresANSI.RESET + " Has conseguido la segunda medalla. Ahora te espera Damián.");

                    etapaHistoria[0] = 2;

                    System.out.println();
                    System.out.println(ColoresANSI.VERDE + "Tus Pokemon reciben 100 puntos de experiencia." + ColoresANSI.RESET);

                    repartirExperiencia(nombres, equipo, nivel, experiencia, vidaActual, vidaMaxima, bonusAtaque, bonusDefensa, equipoCombate, cantidadCombate);

                } else {
                    System.out.println(ColoresANSI.NEGRITA + ColoresANSI.ROJO + "HAS PERDIDO EL COMBATE..." + ColoresANSI.RESET);
                    System.out.println(ColoresANSI.ROJO + ColoresANSI.NEGRITA + "Volkar:" + ColoresANSI.RESET + " ¡Te falta mucho entrenamiento!");
                    System.out.println(ColoresANSI.CIAN + "Puedes curarte y volver a intentarlo." + ColoresANSI.RESET);
                }
            }
        }

    }

    private static void explorarCuevaFinal(Scanner teclado, String[] nombres, int[][] estadisticas, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] cantidad, int[] caramelos, int[] monedas, boolean[] cuevaFinalExplorada) {
        if (!cuevaFinalExplorada[0]) {

            System.out.println();
            System.out.println(ColoresANSI.AMARILLO + "================================================" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.AMARILLO + "          LA CUEVA DE LAS SOMBRAS" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.AMARILLO + "================================================" + ColoresANSI.RESET);
            System.out.println("Tras derrotar a Volkar, sigues el camino hacia el Santuario de Valthera.");
            System.out.println("Antes de llegar, descubres una cueva llena de minerales y cofres.");
            System.out.println(ColoresANSI.CIAN + "¿Quieres explorarla?" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.AMARILLO + "1." + ColoresANSI.RESET + " Explorar la cueva");
            System.out.println(ColoresANSI.AMARILLO + "2." + ColoresANSI.RESET + " Pasar de largo");
            System.out.print(ColoresANSI.AMARILLO + "Elige una opcion: " + ColoresANSI.RESET);

            int opcionCuevaFinal = LectorConsola.leerEntero(teclado, "");

            while (opcionCuevaFinal < 1 || opcionCuevaFinal > 2) {
                System.out.print(ColoresANSI.ROJO + "Opcion no valida. Elige 1 o 2: " + ColoresANSI.RESET);
                opcionCuevaFinal = LectorConsola.leerEntero(teclado, "");
            }

            if (opcionCuevaFinal == 1) {

                int hallazgoFinal = (int) (Math.random() * 10) + 1;

                switch (hallazgoFinal) {

                    case 1:
                    case 2:
                    monedas[0] += 100;
                    System.out.println(ColoresANSI.VERDE + "Has encontrado 100 monedas." + ColoresANSI.RESET);
                    break;

                    case 3:
                    monedas[0] += 250;
                    System.out.println(ColoresANSI.VERDE + "¡Has encontrado 250 monedas!" + ColoresANSI.RESET);
                    break;

                    case 4:
                    caramelos[0] += 5;
                    System.out.println(ColoresANSI.VERDE + "Has encontrado 5 caramelos." + ColoresANSI.RESET);
                    break;

                    case 5:
                    monedas[0] += 100;
                    caramelos[0] += 3;
                    System.out.println(ColoresANSI.VERDE + "Has encontrado 100 monedas y 3 caramelos." + ColoresANSI.RESET);
                    break;

                    case 6:
                    System.out.println(ColoresANSI.ROJO + "Un ladron intenta robarte 100 monedas." + ColoresANSI.RESET);

                    if (monedas[0] >= 100) {
                        monedas[0] -= 100;
                        System.out.println(ColoresANSI.ROJO + "El ladron consigue escapar con 100 monedas." + ColoresANSI.RESET);
                    } else {
                        System.out.println(ColoresANSI.ROJO + "No llevas suficientes monedas y el ladron se marcha." + ColoresANSI.RESET);
                    }
                    break;

                    case 7:
                    capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                    break;

                    case 8:
                    capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                    break;
                    case 9:
                    capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                    break;
                    case 10:

                    capturarPokemonAleatorio(nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad);
                    break;
                }

            } else {
                System.out.println(ColoresANSI.GRIS + "Decides reservar tus fuerzas y continuar." + ColoresANSI.RESET);
            }

            cuevaFinalExplorada[0] = true;
        }
    }

    private static void historiaSantuario(int etapaInicio, Scanner teclado, String[] nombres, String[] tipos, String[] nombresAtaques, int[] potenciaAtaques, int[][] ataquesPokemon, int[][] estadisticas, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] bonusAtaque, int[] bonusDefensa, int[] cantidad, int[] equipoCombate, int[] cantidadCombate, int[] equipoRival, int[] nivelRival, int[] vidaActualRival, int[] cantidadRival, int[] caramelos, int[] monedas, boolean[] juegoActivo, boolean[] cuevaFinalExplorada, int[] etapaHistoria) {
        // =====================================
        // TERCERA PARTE: CAMINO AL SANTUARIO
        // =====================================

        if (etapaInicio == 2 && etapaHistoria[0] == 2) {

            // EXPLORACION DE LA CUEVA FINAL
            explorarCuevaFinal(teclado, nombres, estadisticas, equipo, nivel, experiencia, vidaActual, vidaMaxima, cantidad, caramelos, monedas, cuevaFinalExplorada);

            // CURACION ANTES DEL COMBATE FINAL
            System.out.println();
            System.out.println("Antes de entrar en el santuario, encuentras un pequeño refugio.");
            System.out.println("Un cuidador se ofrece a curar a todo tu equipo.");
            System.out.println(ColoresANSI.CIAN + "¿Quieres que cure a tus Pokemon antes del combate contra Damián?" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.AMARILLO + "1." + ColoresANSI.RESET + " Si, curar a todo el equipo");
            System.out.println(ColoresANSI.AMARILLO + "2." + ColoresANSI.RESET + " No, continuar sin curarlos");
            System.out.print(ColoresANSI.AMARILLO + "Elige una opcion: " + ColoresANSI.RESET);

            int opcionCuracion = LectorConsola.leerEntero(teclado, "");

            while (opcionCuracion < 1 || opcionCuracion > 2) {
                System.out.print(ColoresANSI.ROJO + "Opcion no valida. Elige 1 o 2: " + ColoresANSI.RESET);
                opcionCuracion = LectorConsola.leerEntero(teclado, "");
            }

            if (opcionCuracion == 1) {

                curarEquipoCompleto(vidaActual, vidaMaxima, cantidad);

                System.out.println(ColoresANSI.VERDE + "¡Todo tu equipo esta completamente curado!" + ColoresANSI.RESET);

            } else {
                System.out.println(ColoresANSI.GRIS + "Decides guardar tus fuerzas y entrar tal como estas." + ColoresANSI.RESET);
            }

            // ENCUENTRO FINAL CON DAMIAN
            System.out.println();
            System.out.println(ColoresANSI.AMARILLO + "================================================" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.NEGRITA + ColoresANSI.AMARILLO + "          EL CAMINO HACIA EL FINAL" + ColoresANSI.RESET);
            System.out.println(ColoresANSI.AMARILLO + "================================================" + ColoresANSI.RESET);
            System.out.println("Tras derrotar a Volkar, abandonas Ciudad Brasal.");
            System.out.println("El segundo gimnasio ha quedado atras. Solo queda una cosa:");
            System.out.println("resolver de una vez por todas tu rivalidad con Damián.");
            System.out.println();
            System.out.println(ColoresANSI.CIAN + ColoresANSI.NEGRITA + "Hannibal:" + ColoresANSI.RESET + " No voy a dejar que Damián decida hasta donde puedo llegar.");
            System.out.println("Al llegar al Puente de Ceniza, una figura te espera al otro lado.");
            System.out.println();
            System.out.println(ColoresANSI.MORADO + ColoresANSI.NEGRITA + "Damián:" + ColoresANSI.RESET + " Sabia que acabarias llegando hasta aqui.");
            System.out.println(ColoresANSI.CIAN + ColoresANSI.NEGRITA + "Hannibal:" + ColoresANSI.RESET + " Damián... ¿Que haces aqui?");
            System.out.println(ColoresANSI.MORADO + ColoresANSI.NEGRITA + "Damián:" + ColoresANSI.RESET + " Esperarte. No pienso permitir que me superes.");
            System.out.println(ColoresANSI.MORADO + ColoresANSI.NEGRITA + "Damián:" + ColoresANSI.RESET + " Antes eramos amigos, pero eso se acabo.");
            System.out.println(ColoresANSI.MORADO + ColoresANSI.NEGRITA + "Damián:" + ColoresANSI.RESET + " Hoy voy a demostrar quien es el mejor entrenador de Valthera.");
            System.out.println();
            System.out.println("Damián señala el antiguo Santuario de Valthera.");
            System.out.println(ColoresANSI.MORADO + ColoresANSI.NEGRITA + "Damián:" + ColoresANSI.RESET + " Entra. Aqui termina todo, Hannibal.");
            System.out.println("Cruzas las puertas del santuario y comienza el enfrentamiento definitivo.");
            System.out.println();

            // EQUIPO DEFINITIVO DE DAMIAN
            equipoRival[0] = 3;
            equipoRival[1] = 13;
            equipoRival[2] = 14;
            equipoRival[3] = 10;

            nivelRival[0] = 8;
            nivelRival[1] = 9;
            nivelRival[2] = 10;
            nivelRival[3] = 11;

            cantidadRival[0] = 4;

            for (int i = 0; i < cantidadRival[0]; i++) {
                vidaActualRival[i] = estadisticas[equipoRival[i]][0];
            }

            if (cantidadCombate[0] == 0) {

                System.out.println();
                System.out.println(ColoresANSI.ROJO + "No tienes ningun Pokemon preparado para combatir." + ColoresANSI.RESET);
                System.out.println(ColoresANSI.CIAN + "Vuelve al menu y prepara tu equipo antes de enfrentarte a Damián." + ColoresANSI.RESET);

            } else {

                boolean combateGanado = realizarCombate("Damián", true, teclado, nombres, tipos, nombresAtaques, potenciaAtaques, ataquesPokemon, estadisticas, equipo, vidaActual, bonusAtaque, bonusDefensa, equipoCombate, cantidadCombate, equipoRival, nivelRival, vidaActualRival, cantidadRival);

                if (combateGanado) {

                    System.out.println(ColoresANSI.NEGRITA + ColoresANSI.VERDE + "¡HAS DERROTADO A DAMIÁN!" + ColoresANSI.RESET);
                    System.out.println();
                    System.out.println(ColoresANSI.MORADO + ColoresANSI.NEGRITA + "Damián:" + ColoresANSI.RESET + " No... No puede ser... ¿Como has podido vencerme?");
                    System.out.println(ColoresANSI.CIAN + ColoresANSI.NEGRITA + "Hannibal:" + ColoresANSI.RESET + " Esto termina aqui, Damián. No tenias que convertirte en mi enemigo.");
                    System.out.println(ColoresANSI.MORADO + ColoresANSI.NEGRITA + "Damián:" + ColoresANSI.RESET + " No necesito tu compasion. Esta derrota no cambia nada.");
                    System.out.println();
                    System.out.println("Damián se marcha del santuario sin mirar atras.");
                    System.out.println("Has completado tu aventura por Valthera.");
                    System.out.println(ColoresANSI.NEGRITA + ColoresANSI.VERDE + "¡ENHORABUENA, HAS TERMINADO ACADEMIA DE CRIATURAS!" + ColoresANSI.RESET);

                    juegoActivo[0] = false;

                } else {

                    System.out.println(ColoresANSI.NEGRITA + ColoresANSI.ROJO + "HAS PERDIDO EL COMBATE FINAL..." + ColoresANSI.RESET);
                    System.out.println(ColoresANSI.MORADO + ColoresANSI.NEGRITA + "Damián:" + ColoresANSI.RESET + " Te lo dije. No estabas preparado para derrotarme.");
                    System.out.println("Retiras a tus Pokemon y decides recuperarte antes de volver a intentarlo.");

                    curarEquipoCompleto(vidaActual, vidaMaxima, cantidad);

                    System.out.println(ColoresANSI.VERDE + "Tus Pokemon han recuperado toda su vida." + ColoresANSI.RESET);
                    System.out.println(ColoresANSI.CIAN + "Puedes cambiar tu equipo y volver a enfrentarte a Damián." + ColoresANSI.RESET);
                }
            }
        }

    }

    // Parte 3: Gestion de criaturas, tienda e inventario
    private static void mostrarCriaturas(String[] nombres, String[] tipos, String[] nombresAtaques, int[] potenciaAtaques, int[][] ataquesPokemon, int[][] estadisticas, int[] equipo, int[] nivel, int[] experiencia, int[] vidaActual, int[] vidaMaxima, int[] bonusAtaque, int[] bonusDefensa, int[] cantidad) {
        System.out.println();
        System.out.println(ColoresANSI.NEGRITA + ColoresANSI.CIAN + "=== MIS CRIATURAS ===" + ColoresANSI.RESET);

        if (cantidad[0] == 0) {
            System.out.println(ColoresANSI.ROJO + "Todavia no tienes Pokemon." + ColoresANSI.RESET);
        } else {

            for (int i = 0; i < cantidad[0]; i++) {

                int indicePokemon = equipo[i];

                System.out.println();
                System.out.println(ColoresANSI.NEGRITA + colorDeTipo(tipos[indicePokemon]) + nombres[indicePokemon] + ColoresANSI.RESET);
                System.out.println(ColoresANSI.AMARILLO + "Tipo: " + colorDeTipo(tipos[indicePokemon]) + tipos[indicePokemon] + ColoresANSI.RESET);
                System.out.println(ColoresANSI.AMARILLO + "Nivel: " + nivel[i] + ColoresANSI.RESET);
                System.out.println(ColoresANSI.AMARILLO + "Experiencia: " + experiencia[i] + "/100" + ColoresANSI.RESET);
                System.out.println(ColoresANSI.AMARILLO + "Vida: " + vidaActual[i] + "/" + vidaMaxima[i] + ColoresANSI.RESET);
                System.out.println(ColoresANSI.AMARILLO + "Ataque: " + (estadisticas[indicePokemon][1] + bonusAtaque[i]) + ColoresANSI.RESET);
                System.out.println(ColoresANSI.AMARILLO + "Defensa: " + (estadisticas[indicePokemon][2] + bonusDefensa[i]) + ColoresANSI.RESET);
                System.out.println(ColoresANSI.AMARILLO + "Ataques:" + ColoresANSI.RESET);

                for (int j = 0; j < 3; j++) {
                    int indiceAtaque = ataquesPokemon[indicePokemon][j];

                    System.out.println(ColoresANSI.AMARILLO + (j + 1) + "." + ColoresANSI.RESET + " " + nombresAtaques[indiceAtaque] + " (Potencia: " + ColoresANSI.ROJO + potenciaAtaques[indiceAtaque] + ColoresANSI.RESET + ")");
                }
            }
        }



        // =========================================
        // TIENDA
        // =========================================

    }

    // Parte 3: Gestion de criaturas, tienda e inventario
    private static void irTienda(Scanner teclado, int PRECIO_CARAMELO, int[] caramelos, int[] monedas) {
        System.out.println();
        System.out.println(ColoresANSI.NEGRITA + ColoresANSI.CIAN + "======= BIENVENIDO A LA TIENDA ========" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.AMARILLO + "Tienes " + monedas[0] + " monedas." + ColoresANSI.RESET);
        System.out.println();
        System.out.println("1. Un caramelo (" + PRECIO_CARAMELO + " monedas)");
        System.out.println(ColoresANSI.AMARILLO + "2." + ColoresANSI.RESET + " Pack de 10 caramelos (80 monedas)");
        System.out.println(ColoresANSI.AMARILLO + "3." + ColoresANSI.RESET + " Salir de la tienda");
        System.out.print(ColoresANSI.AMARILLO + "¿Que quieres comprar?: " + ColoresANSI.RESET);

        int opcionTienda = LectorConsola.leerEntero(teclado, "");

        if (opcionTienda == 1) {

            if (monedas[0] >= PRECIO_CARAMELO) {
                caramelos[0] = caramelos[0] + 1;
                monedas[0] = monedas[0] - PRECIO_CARAMELO;
                System.out.println(ColoresANSI.VERDE + "Has comprado 1 caramelo." + ColoresANSI.RESET);
                System.out.println(ColoresANSI.AMARILLO + "Ahora tienes " + caramelos[0] + " caramelos y " + monedas[0] + " monedas." + ColoresANSI.RESET);
            } else {
                System.out.println(ColoresANSI.ROJO + "No tienes monedas suficientes." + ColoresANSI.RESET);
            }

        } else if (opcionTienda == 2) {

            if (monedas[0] >= 80) {
                caramelos[0] = caramelos[0] + 10;
                monedas[0] = monedas[0] - 80;
                System.out.println(ColoresANSI.VERDE + "Has comprado 10 caramelos." + ColoresANSI.RESET);
                System.out.println(ColoresANSI.AMARILLO + "Ahora tienes " + caramelos[0] + " caramelos y " + monedas[0] + " monedas." + ColoresANSI.RESET);
            } else {
                System.out.println(ColoresANSI.ROJO + "No tienes monedas suficientes." + ColoresANSI.RESET);
            }

        } else if (opcionTienda == 3) {
            System.out.println(ColoresANSI.GRIS + "Sales de la tienda." + ColoresANSI.RESET);
        } else {
            System.out.println(ColoresANSI.ROJO + "Opcion no valida." + ColoresANSI.RESET);
        }



        // =========================================
        // INVENTARIO
        // =========================================

    }

    // Parte 3: Gestion de criaturas, tienda e inventario
    private static void verInventario(int[] caramelos, int[] monedas) {
        System.out.println();
        System.out.println(ColoresANSI.NEGRITA + ColoresANSI.CIAN + "=== INVENTARIO ===" + ColoresANSI.RESET);
        System.out.println(ColoresANSI.AMARILLO + "Caramelos: " + caramelos[0] + ColoresANSI.RESET);
        System.out.println(ColoresANSI.AMARILLO + "Monedas: " + monedas[0] + ColoresANSI.RESET);



        // =========================================
        // PREPARAR EQUIPO DE COMBATE
        // =========================================

    }

    // Parte 3: Gestion de criaturas, tienda e inventario
    private static void prepararEquipoCombate(Scanner teclado, String[] nombres, int[] equipo, int[] cantidad, int[] equipoCombate, int[] cantidadCombate) {
        System.out.println();
        System.out.println(ColoresANSI.NEGRITA + ColoresANSI.CIAN + "=== EQUIPO DE COMBATE ===" + ColoresANSI.RESET);

        if (cantidad[0] == 0) {
            System.out.println(ColoresANSI.ROJO + "Todavia no tienes ningun Pokemon." + ColoresANSI.RESET);
            return;
        }

        cantidadCombate[0] = 0;

        System.out.println(ColoresANSI.CIAN + "Estos son tus Pokemon:" + ColoresANSI.RESET);

        for (int i = 0; i < cantidad[0]; i++) {
            System.out.println(ColoresANSI.AMARILLO + (i + 1) + "." + ColoresANSI.RESET + " " + nombres[equipo[i]]);
        }

        System.out.println(ColoresANSI.CIAN + "Puedes elegir hasta 3 Pokemon para combatir." + ColoresANSI.RESET);

        while (cantidadCombate[0] < 3 && cantidadCombate[0] < cantidad[0]) {

            int numero = 0;
            boolean repetido;

            do {
                repetido = false;

                System.out.println(ColoresANSI.CIAN + "Elige un Pokemon (introduce su numero):" + ColoresANSI.RESET);
                numero = LectorConsola.leerEntero(teclado, "");

                if (numero < 1 || numero > cantidad[0]) {
                    System.out.println(ColoresANSI.ROJO + "Numero no valido, prueba otra vez." + ColoresANSI.RESET);
                } else {

                    for (int j = 0; j < cantidadCombate[0]; j++) {
                        if (numero - 1 == equipoCombate[j]) {
                            repetido = true;
                            System.out.println(ColoresANSI.ROJO + "Ese Pokemon ya ha sido elegido." + ColoresANSI.RESET);
                        }
                    }
                }

            } while (numero < 1 || numero > cantidad[0] || repetido);

            equipoCombate[cantidadCombate[0]] = numero - 1;
            cantidadCombate[0]++;

            System.out.println(ColoresANSI.VERDE + "Pokemon añadido al equipo." + ColoresANSI.RESET);

            if (cantidadCombate[0] < 3 && cantidadCombate[0] < cantidad[0]) {

                int opcionEquipo;

                do {
                    System.out.println(ColoresANSI.CIAN + "¿Quieres añadir otro Pokemon?" + ColoresANSI.RESET);
                    System.out.println(ColoresANSI.AMARILLO + "1." + ColoresANSI.RESET + " Si");
                    System.out.println(ColoresANSI.AMARILLO + "2." + ColoresANSI.RESET + " No");

                    opcionEquipo = LectorConsola.leerEntero(teclado, "");

                    if (opcionEquipo != 1 && opcionEquipo != 2) {
                        System.out.println(ColoresANSI.ROJO + "Opcion no valida. Elige 1 o 2." + ColoresANSI.RESET);
                    }

                } while (opcionEquipo != 1 && opcionEquipo != 2);

                if (opcionEquipo == 2) {
                    break;
                }
            }
        }

        System.out.println();
        System.out.println(ColoresANSI.NEGRITA + ColoresANSI.CIAN + "=== TU EQUIPO DE COMBATE ===" + ColoresANSI.RESET);

        for (int i = 0; i < cantidadCombate[0]; i++) {
            System.out.println(ColoresANSI.AMARILLO + (i + 1) + "." + ColoresANSI.RESET + " " + nombres[equipo[equipoCombate[i]]]);
        }



    }

    // Parte 3: Gestion de criaturas, tienda e inventario
    private static void usarCaramelo(Scanner teclado, String[] nombres, int[] equipo, int[] nivel, int[] vidaActual, int[] vidaMaxima, int[] bonusAtaque, int[] bonusDefensa, int[] cantidad, int[] caramelos) {
        System.out.println();
        System.out.println(ColoresANSI.NEGRITA + ColoresANSI.CIAN + "=== USAR CARAMELO ===" + ColoresANSI.RESET);

        if (caramelos[0] == 0) {
            System.out.println(ColoresANSI.ROJO + "No tienes caramelos." + ColoresANSI.RESET);
        } else {
            for (int i = 0; i < cantidad[0]; i++) {
                System.out.println(ColoresANSI.AMARILLO + (i + 1) + "." + ColoresANSI.RESET + " " + nombres[equipo[i]] + " (Nivel " + nivel[i] + ")");
            }
            System.out.print(ColoresANSI.AMARILLO + "¿A cual das el caramelo? (0 para cancelar): " + ColoresANSI.RESET);
            int elegido = LectorConsola.leerEntero(teclado, "");

            while (elegido < 0 || elegido > cantidad[0]) {
                System.out.print(ColoresANSI.ROJO + "Opcion no valida. Elige de nuevo: " + ColoresANSI.RESET);
                elegido = LectorConsola.leerEntero(teclado, "");
            }

            if (elegido == 0) {
                System.out.println(ColoresANSI.GRIS + "Has cancelado el uso del caramelo." + ColoresANSI.RESET);
            } else if (nivel[elegido - 1] < 100) {
                int p = elegido - 1;

                nivel[p]++;
                caramelos[0]--;

                vidaMaxima[p] += 3;
                vidaActual[p] += 3;
                bonusAtaque[p] += 3;
                bonusDefensa[p] += 3;

                System.out.println(ColoresANSI.VERDE + nombres[equipo[p]] + " sube al nivel " + nivel[p] + ": Vida, Ataque y Defensa +3" + ColoresANSI.RESET);
            } else {
                System.out.println(ColoresANSI.ROJO + "El Pokemon elegido ya esta a nivel maximo." + ColoresANSI.RESET);
            }

        }



        // =========================================
        // SALIR DEL JUEGO
        // =========================================

    }

}
