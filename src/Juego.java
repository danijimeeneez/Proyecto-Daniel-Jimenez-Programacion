import java.util.Scanner;

public class Juego {

    private static final Scanner teclado = new Scanner(System.in);

    // Datos de los Pokemon
    private static final String[] nombres = {
        "Charmander", "Bulbasaur", "Squirtle", "Ninetales",
        "Tangela", "Vaporeon", "Reshiram", "Shaymin", "Kyogre",
        "Greninja", "Arcanine", "Chikorita", "Ho-Oh",
        "Gyarados", "Sceptile"
    };
    // Tipos de cada pokemon
    private static final String[] tipos = {
        "Fuego", "Planta", "Agua", "Fuego",
        "Planta", "Agua", "Fuego", "Planta", "Agua",
        "Agua", "Fuego", "Planta", "Fuego",
        "Agua", "Planta"
    };
    // Nombres de ataques
    private static final String[] nombresAtaques = {
        "Ascuas", "Rueda Fuego", "Lanzallamas",
        "Pistola Agua", "Burbuja", "Hidrobomba",
        "Latigo Cepa", "Hoja Afilada", "Energibola",
        "Placaje", "Ataque Rapido", "Golpe Cuerpo"
    };
    // La potencia de cada ataque
    private static final int[] potenciaAtaques = {
        20, 35, 50,
        20, 35, 50,
        20, 35, 50,
        15, 25, 40
    };
    // Id de los ataques
    private static final int[][] ataquesPokemon = {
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
    private static final int[][] estadisticas = {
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

    private static final int PRECIO_CARAMELO = 10;

    // Equipo del jugador
    private static final int[] equipo = new int[30];
    private static final int[] nivel = new int[30];
    private static final int[] experiencia = new int[30];
    private static final int[] vidaActual = new int[30];
    private static final int[] vidaMaxima = new int[30];
    private static final int[] bonusAtaque = new int[30];
    private static final int[] bonusDefensa = new int[30];
    private static int cantidad = 0;

    // Equipo de combate
    private static final int[] equipoCombate = new int[3];
    private static int cantidadCombate = 0;

    // Equipo del rival
    private static final int[] equipoRival = new int[4];
    private static final int[] nivelRival = new int[4];
    private static final int[] vidaActualRival = new int[4];
    private static int cantidadRival = 0;

    // Inventario
    private static int caramelos = 0;
    private static int monedas = 0;


    private static boolean juegoActivo = true;
    private static boolean puebloAlcanzado = false;
    private static boolean rutaSegundoGimnasioExplorada = false;
    private static boolean cuevaFinalExplorada = false;

    // 0 = Nereo, 1 = Volkar, 2 = Damian
    private static int etapaHistoria = 0;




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
    private static int obtenerTipoPokemon(int indicePokemon) {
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
    int indiceRival, int posicionEquipo) {
        int tipoAtaque = obtenerTipoAtaque(indiceAtaque);
        int tipoDefensor = obtenerTipoPokemon(indiceRival);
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
    int indiceJugador, int posicionEquipo) {
        int tipoAtaque = obtenerTipoAtaque(indiceAtaque);
        int tipoDefensor = obtenerTipoPokemon(indiceJugador);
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
    private static void aplicarDanioJugador(int posicionEquipo, int dano) {
        vidaActual[posicionEquipo] -= dano;
        if (vidaActual[posicionEquipo] < 0) {
            vidaActual[posicionEquipo] = 0;
        }
    }

    /** Resta vida al Pokemon rival sin permitir valores negativos. */
    private static void aplicarDanioRival(int posicionRival, int dano) {
        vidaActualRival[posicionRival] -= dano;
        if (vidaActualRival[posicionRival] < 0) {
            vidaActualRival[posicionRival] = 0;
        }
    }

    /** Cura a todas las criaturas del equipo hasta su vida maxima. */
    private static void curarEquipoCompleto() {
        for (int i = 0; i < cantidad; i++) {
            vidaActual[i] = vidaMaxima[i];
        }
    }

    /** Muestra los tres ataques disponibles de una criatura. */
    private static void mostrarAtaques(int indicePokemon) {
        for (int i = 0; i < 3; i++) {
            int indiceAtaque = ataquesPokemon[indicePokemon][i];
            System.out.println((i + 1) + ". " + nombresAtaques[indiceAtaque]
            + " - Potencia: " + potenciaAtaques[indiceAtaque]);
        }
    }

    /** Solicita y valida el ataque elegido por el jugador. */
    private static int leerAtaque() {
        int opcionAtaque;
        do {
            System.out.print("Introduce el numero del ataque: ");
            opcionAtaque = teclado.nextInt();
            if (opcionAtaque < 1 || opcionAtaque > 3) {
                System.out.println("Ataque no valido.");
            }
        } while (opcionAtaque < 1 || opcionAtaque > 3);
        return opcionAtaque - 1;
    }

    public static void main(String[] args) {
        while (juegoActivo) {
            int opcionPrincipal = mostrarMenuPrincipal();

            switch (opcionPrincipal) {
                case 1:
                iniciarPartida();
                break;
                case 2:
                System.out.println("Saliendo del juego...");
                juegoActivo = false;
                break;
                default:
                System.out.println("Opcion no valida.");
                break;
            }
        }

        teclado.close();
    }

    private static int mostrarMenuPrincipal() {
        System.out.println();
        System.out.println("================================");
        System.out.println("   ACADEMIA DE CRIATURAS");
        System.out.println("================================");
        System.out.println("1. Empezar partida");
        System.out.println("2. Salir");
        System.out.print("Elige una opcion: ");
        return teclado.nextInt();
    }

    private static void iniciarPartida() {
        elegirPokemonInicial();
        System.out.println();
        System.out.println("¡Bienvenido a tu aventura!");
        System.out.println("Tu primer Pokemon es " + nombres[equipo[0]] + ".");

        while (juegoActivo) {
            int opcionAventura = mostrarMenuAventura();
            gestionarOpcionAventura(opcionAventura);
        }
    }

    private static void elegirPokemonInicial() {
        int opcionInicial;

        System.out.println();
        System.out.println("Elige tu Pokemon inicial:");
        System.out.println("1. Charmander");
        System.out.println("2. Squirtle");
        System.out.println("3. Bulbasaur");
        System.out.print("Elige tu Pokemon: ");
        opcionInicial = teclado.nextInt();

        while (opcionInicial < 1 || opcionInicial > 3) {
            System.out.println("Opcion no valida.");
            System.out.print("Elige 1, 2 o 3: ");
            opcionInicial = teclado.nextInt();
        }

        if (opcionInicial == 1) {
            equipo[cantidad] = 0;
        } else if (opcionInicial == 2) {
            equipo[cantidad] = 2;
        } else {
            equipo[cantidad] = 1;
        }

        nivel[cantidad] = 1;
        vidaActual[cantidad] = estadisticas[equipo[cantidad]][0];
        vidaMaxima[cantidad] = estadisticas[equipo[cantidad]][0];
        cantidad++;
    }

    private static int mostrarMenuAventura() {
        System.out.println();
        System.out.println("================================");
        System.out.println("       MENU DE AVENTURA");
        System.out.println("================================");
        System.out.println("1. Seguir jugando");
        System.out.println("2. Ver mis criaturas");
        System.out.println("3. Ir a la tienda");
        System.out.println("4. Ver inventario");
        System.out.println("5. Preparar el equipo del combate");
        System.out.println("6. Usar caramelo");
        System.out.println("7. Salir del juego");
        System.out.print("Elige una opcion: ");
        return teclado.nextInt();
    }

    private static void gestionarOpcionAventura(int opcion) {
        switch (opcion) {
            case 1:
            seguirHistoria();
            break;
            case 2:
            mostrarCriaturas();
            break;
            case 3:
            irTienda();
            break;
            case 4:
            verInventario();
            break;
            case 5:
            prepararEquipoCombate();
            break;
            case 6:
            usarCaramelo();
            break;
            case 7:
            System.out.println();
            System.out.println("Saliendo del juego...");
            juegoActivo = false;
            break;
            default:
            System.out.println("Opcion no valida.");
            break;
        }
    }



    /**
    * Ejecuta un combate usando el equipo que el jugador ya ha preparado.
    * @param nombreRival nombre del entrenador al que nos enfrentamos
    * @param combateFinal indica si se trata del combate contra Damian
    * @return true si se derrota a todo el equipo rival
    */
    private static boolean realizarCombate(String nombreRival, boolean combateFinal) {
        int pokemonJugadorActual = 0;
        int pokemonRivalActual = 0;

        System.out.println();
        if (combateFinal) {
            System.out.println("========== COMBATE FINAL ==========");
        } else {
            System.out.println("=== EQUIPO DE " + nombreRival.toUpperCase() + " ===");
        }

        for (int i = 0; i < cantidadRival; i++) {
            System.out.println((i + 1) + ". " + nombres[equipoRival[i]]);
            System.out.println("Nivel: " + nivelRival[i]);
            System.out.println("Vida: " + vidaActualRival[i]);
        }

        System.out.println();
        if (!combateFinal) {
            System.out.println("¡COMIENZA EL COMBATE!");
        }

        while (pokemonJugadorActual < cantidadCombate && pokemonRivalActual < cantidadRival) {
            int posicionJugador = equipoCombate[pokemonJugadorActual];
            int indicePokemonJugador = equipo[posicionJugador];
            int indicePokemonRival = equipoRival[pokemonRivalActual];

            System.out.println();
            System.out.println(combateFinal ? "----------------------------------------" : "--------------------------------");
            System.out.println("TU TURNO");
            System.out.println(nombres[indicePokemonJugador] + " - Vida: " + vidaActual[posicionJugador]);

            if (combateFinal) {
                System.out.println(nombres[indicePokemonRival] + " de " + nombreRival + " - Vida: " + vidaActualRival[pokemonRivalActual]);
            } else {
                System.out.println(nombres[indicePokemonRival] + " - Vida: " + vidaActualRival[pokemonRivalActual]);
            }

            System.out.println();
            System.out.println("Elige un ataque:");
            mostrarAtaques(indicePokemonJugador);

            int indiceAtaqueJugador = ataquesPokemon[indicePokemonJugador][leerAtaque()];
            double multiplicadorJugador = calcularMultiplicador(
            obtenerTipoAtaque(indiceAtaqueJugador), obtenerTipoPokemon(indicePokemonRival));
            int danoJugador = calcularDanioJugador(indiceAtaqueJugador,
            indicePokemonJugador, indicePokemonRival, posicionJugador);

            System.out.println();
            System.out.println(nombres[indicePokemonJugador] + " utiliza " + nombresAtaques[indiceAtaqueJugador] + "!");
            mostrarEfectividad(multiplicadorJugador);
            System.out.println("Ha causado " + danoJugador + " puntos de daño.");
            aplicarDanioRival(pokemonRivalActual, danoJugador);

            if (vidaActualRival[pokemonRivalActual] == 0) {
                if (combateFinal) {
                    System.out.println(nombres[indicePokemonRival] + " de " + nombreRival + " ha sido debilitado.");
                } else {
                    System.out.println(nombres[indicePokemonRival] + " ha sido debilitado.");
                }

                pokemonRivalActual++;
                if (pokemonRivalActual >= cantidadRival) {
                    break;
                }

                System.out.println(nombreRival + ": ¡Adelante, "
                + nombres[equipoRival[pokemonRivalActual]] + "!");
                continue;
            }

            System.out.println();
            System.out.println("TURNO DE " + nombreRival.toUpperCase());

            int posicionAtaqueRival = (int) (Math.random() * 3);
            int indiceAtaqueRival = ataquesPokemon[indicePokemonRival][posicionAtaqueRival];
            double multiplicadorRival = calcularMultiplicador(
            obtenerTipoAtaque(indiceAtaqueRival), obtenerTipoPokemon(indicePokemonJugador));
            int danoRival = calcularDanioRival(indiceAtaqueRival,
            indicePokemonRival, indicePokemonJugador, posicionJugador);

            System.out.println(nombres[indicePokemonRival] + " utiliza " + nombresAtaques[indiceAtaqueRival] + "!");
            mostrarEfectividad(multiplicadorRival);
            System.out.println("Ha causado " + danoRival + " puntos de daño.");
            aplicarDanioJugador(posicionJugador, danoRival);

            if (vidaActual[posicionJugador] == 0) {
                System.out.println(nombres[indicePokemonJugador] + " ha sido debilitado.");
                pokemonJugadorActual++;

                if (pokemonJugadorActual >= cantidadCombate) {
                    System.out.println("¡Te has quedado sin Pokemon!");
                    break;
                }

                int siguientePokemon = equipo[equipoCombate[pokemonJugadorActual]];
                System.out.println("¡Adelante, " + nombres[siguientePokemon] + "!");
            }
        }

        System.out.println();
        if (combateFinal) {
            System.out.println("========== FIN DEL COMBATE FINAL ==========");
        } else {
            System.out.println("========== FIN DEL COMBATE ==========");
        }

        return pokemonRivalActual >= cantidadRival;
    }

    /** Muestra el mensaje de efectividad cuando el ataque tiene ventaja o desventaja. */
    private static void mostrarEfectividad(double multiplicador) {
        if (multiplicador > 1.0) {
            System.out.println("¡Es muy eficaz!");
        } else if (multiplicador < 1.0) {
            System.out.println("No es muy eficaz...");
        }
    }

    // Parte 2: Historia principal. Cada metodo representa una etapa de la aventura.
    /** Encuentra una criatura aleatoria y la añade al equipo si hay espacio. */
    private static void capturarPokemonAleatorio() {
        int indicePokemon = (int) (Math.random() * nombres.length);
        System.out.println("¡Has encontrado a " + nombres[indicePokemon] + "!");

        if (cantidad < equipo.length) {
            equipo[cantidad] = indicePokemon;
            nivel[cantidad] = 1;
            experiencia[cantidad] = 0;
            vidaActual[cantidad] = estadisticas[indicePokemon][0];
            vidaMaxima[cantidad] = estadisticas[indicePokemon][0];
            cantidad++;
            System.out.println(nombres[indicePokemon] + " se ha unido a tu equipo.");
        } else {
            System.out.println("Tu equipo esta lleno.");
        }
    }

    /** Reparte 100 puntos de experiencia a cada criatura del equipo de combate. */
    private static void repartirExperiencia() {
        for (int i = 0; i < cantidadCombate; i++) {
            int posicionEquipo = equipoCombate[i];

            if (nivel[posicionEquipo] < 100) {
                experiencia[posicionEquipo] += 100;

                if (experiencia[posicionEquipo] >= 100) {
                    experiencia[posicionEquipo] -= 100;
                    nivel[posicionEquipo]++;
                    System.out.println(nombres[equipo[posicionEquipo]]
                    + " ha subido al nivel " + nivel[posicionEquipo] + "!");

                    vidaMaxima[posicionEquipo] += 3;
                    vidaActual[posicionEquipo] += 3;
                    bonusAtaque[posicionEquipo] += 3;
                    bonusDefensa[posicionEquipo] += 3;
                    System.out.println("¡Sus estadisticas han aumentado en 3 puntos!");
                }
            } else {
                System.out.println(nombres[equipo[posicionEquipo]]
                + " ya ha alcanzado el nivel maximo.");
            }

            System.out.println("Experiencia: " + experiencia[posicionEquipo] + "/100");
        }
    }

    private static void seguirHistoria() {
        int etapaInicio = etapaHistoria;
        historiaPuebloRoca();
        historiaCiudadBrasal(etapaInicio);
        historiaSantuario(etapaInicio);
    }

    private static void explorarArbusto() {


        System.out.println();
        System.out.println("Sigues avanzando en tu aventura...");
        System.out.println("Llegas a un bosque y encuentras");
        System.out.println("un arbusto que parece esconder algo.");

        char respuesta;

        do {
            System.out.println();
            System.out.println("¿Quieres mirar en el arbusto?");
            System.out.println("S = Mirar");
            System.out.println("N = Pasar de largo");
            System.out.print("Tu respuesta: ");

            respuesta = teclado.next().charAt(0);

            if (respuesta != 'S' && respuesta != 's' && respuesta != 'N' && respuesta != 'n') {
                System.out.println("Respuesta no valida. Escribe S o N.");
            }

        } while (respuesta != 'S' && respuesta != 's' && respuesta != 'N' && respuesta != 'n');

        if (respuesta == 'S' || respuesta == 's') {

            int evento = (int) (Math.random() * 12) + 1;

            switch (evento) {

                case 1:
                monedas = monedas + 10;
                System.out.println("Has encontrado 10 monedas.");
                break;

                case 2:
                monedas = monedas + 50;
                System.out.println("Has encontrado 50 monedas.");
                break;

                case 3:
                monedas = monedas + 100;
                System.out.println("Has encontrado 100 monedas.");
                break;

                case 4:
                monedas = monedas + 500;
                System.out.println("¡GUAU! Has encontrado 500 monedas.");
                break;

                case 5:
                caramelos = caramelos + 1;
                System.out.println("Has encontrado un caramelo.");
                break;

                case 6:
                caramelos = caramelos + 3;
                System.out.println("Has encontrado 3 caramelos.");
                break;

                case 7:
                caramelos = caramelos + 5;
                System.out.println("Has encontrado 5 caramelos.");
                break;

                case 8:
                caramelos = caramelos + 12;
                System.out.println("¡Has encontrado 12 caramelos!");
                break;

                case 9:
                System.out.println("Ladron: ¡Dame 50 monedas!");
                if (monedas >= 50) {
                    monedas = monedas - 50;
                    System.out.println("Te he quitado 50 monedas JAJAJA.");
                } else {
                    System.out.println("No tienes tantas monedas. Esta vez te has salvado.");
                }
                break;

                case 10:
                capturarPokemonAleatorio();
                break;


                case 11:
                capturarPokemonAleatorio();
                break;

                case 12:
                capturarPokemonAleatorio();
                break;
            }

        } else {
            System.out.println("Pasas de largo y continuas tu aventura.");
        }


    }

    private static void explorarRuinas() {

        System.out.println();
        System.out.println("Sigues avanzando en tu aventura...");
        System.out.println("Llegas a unas ruinas abandonadas.");
        System.out.println("Entras y encuentras un cofre lleno de polvo.");

        char respuesta2;

        do {
            System.out.println();
            System.out.println("¿Quieres abrir el cofre?");
            System.out.println("S = Abrir");
            System.out.println("N = Dejarlo ahi");
            System.out.print("Tu respuesta: ");

            respuesta2 = teclado.next().charAt(0);

            if (respuesta2 != 'S' && respuesta2 != 's' && respuesta2 != 'N' && respuesta2 != 'n') {
                System.out.println("Respuesta no valida. Escribe S o N.");
            }

        } while (respuesta2 != 'S' && respuesta2 != 's' && respuesta2 != 'N' && respuesta2 != 'n');

        if (respuesta2 == 'S' || respuesta2 == 's') {

            int eventoRuinas = (int) (Math.random() * 12) + 1;

            switch (eventoRuinas) {

                case 1:
                monedas = monedas + 50;
                System.out.println("Has encontrado 50 monedas.");
                break;

                case 2:
                monedas = monedas + 100;
                System.out.println("Has encontrado 100 monedas.");
                break;

                case 3:
                monedas = monedas + 500;
                System.out.println("¡Has encontrado 500 monedas!");
                break;

                case 4:
                caramelos = caramelos + 3;
                System.out.println("Has encontrado 3 caramelos.");
                break;

                case 5:
                caramelos = caramelos + 5;
                System.out.println("Has encontrado 5 caramelos.");
                break;

                case 6:
                caramelos = caramelos + 12;
                System.out.println("Has encontrado 12 caramelos.");
                break;

                case 7:
                System.out.println("Ladron: ¡Dame 50 monedas!");
                if (monedas >= 50) {
                    monedas = monedas - 50;
                    System.out.println("Te he quitado 50 monedas.");
                } else {
                    System.out.println("No tienes suficientes monedas.");
                }
                break;

                case 8:
                System.out.println("Ladron: ¡Dame 80 monedas!");
                if (monedas >= 80) {
                    monedas = monedas - 80;
                    System.out.println("Te he quitado 80 monedas.");
                } else {
                    System.out.println("No tienes suficientes monedas.");
                }
                break;

                case 9:

                capturarPokemonAleatorio();
                break;

                case 10:
                capturarPokemonAleatorio();
                break;

                case 11:
                capturarPokemonAleatorio();
                break;

                case 12:

                capturarPokemonAleatorio();
                break;
            }

        } else {
            System.out.println("Dejas el cofre donde esta y continuas tu camino.");
        }


    }

    private static void explorarBosqueYRuinas() {
        if (!puebloAlcanzado) {
            explorarArbusto();

            // SEGUNDO EVENTO: RUINAS
            explorarRuinas();

            System.out.println();
            System.out.println("Despues de explorar las ruinas, sigues tu camino...");
            System.out.println("A lo lejos ves un pueblo.");
            System.out.println("¡Has llegado a Pueblo de Roca!");
            System.out.println("Aqui se encuentra el primer gimnasio.");
            puebloAlcanzado = true;
        }
    }

    private static void gestionarServiciosPuebloRoca() {
        boolean enPueblo = true;

        while (enPueblo) {
            System.out.println();
            System.out.println("================================");
            System.out.println("          PUEBLO DE ROCA");
            System.out.println("================================");
            System.out.println("1. Visitar el Centro Pokemon");
            System.out.println("2. Visitar la tienda");
            System.out.println("3. Ver inventario");
            System.out.println("4. Continuar hacia el primer gimnasio");
            System.out.print("Elige una opcion: ");

            int opcionPueblo = teclado.nextInt();

            switch (opcionPueblo) {
                case 1:
                System.out.println();
                System.out.println("=== CENTRO POKEMON ===");
                curarEquipoCompleto();
                System.out.println("¡Todos tus Pokemon han recuperado su vida!");
                break;
                case 2:
                irTienda();
                break;
                case 3:
                verInventario();
                break;
                case 4:
                enPueblo = false;
                break;
                default:
                System.out.println("Opcion no valida.");
                break;
            }
        }
    }


    private static void historiaPuebloRoca() {
        // =====================================
        // PRIMERA PARTE: BOSQUE Y RUINAS
        // =====================================

        explorarBosqueYRuinas();

        // =====================================
        // PUEBLO DE ROCA: SERVICIOS
        // =====================================

        if (etapaHistoria == 0) {

            gestionarServiciosPuebloRoca();

            // =====================================
            // PRIMER GIMNASIO: NEREO
            // =====================================

            System.out.println();
            System.out.println("================================");
            System.out.println("          PRIMER GIMNASIO");
            System.out.println("================================");
            System.out.println("Entras al gimnasio y ves una enorme piscina en el centro.");
            System.out.println("Al fondo se encuentra Nereo, especialista en Pokemon de tipo Agua.");
            System.out.println("Nereo: Bienvenido. ¡Prepara a tus Pokemon porque vas a necesitar suerte!");

            equipoRival[0] = 2;
            equipoRival[1] = 5;

            nivelRival[0] = 1;
            nivelRival[1] = 1;

            cantidadRival = 2;

            for (int i = 0; i < cantidadRival; i++) {
                vidaActualRival[i] = estadisticas[equipoRival[i]][0];
            }

            if (cantidadCombate == 0) {
                System.out.println();
                System.out.println("No tienes ningun Pokemon preparado para combatir.");
                System.out.println("Vuelve al menu y prepara tu equipo.");
            } else {
                boolean combateGanado = realizarCombate("Nereo", false);

                if (combateGanado) {

                    System.out.println("¡HAS GANADO EL COMBATE!");
                    System.out.println("Nereo: No puede ser... Has ganado.");
                    System.out.println("Nereo: Has conseguido la primera medalla. Sigue hacia Ciudad Brasal.");

                    etapaHistoria = 1;

                    System.out.println();
                    System.out.println("Tus Pokemon reciben 100 puntos de experiencia.");

                    repartirExperiencia();

                } else {
                    System.out.println("HAS PERDIDO EL COMBATE...");
                    System.out.println("Nereo: ¡Te falta mucho entrenamiento!");
                    System.out.println("Puedes curarte y volver a intentarlo.");
                }
            }
        }

    }

    private static void explorarCuevaEco() {

        System.out.println();
        System.out.println("================================================");
        System.out.println("                CUEVA DEL ECO");
        System.out.println("================================================");
        System.out.println("¿Quieres explorar la Cueva del Eco?");
        System.out.println("1. Entrar en la cueva");
        System.out.println("2. Continuar hacia Ciudad Brasal");
        System.out.print("Elige una opcion: ");

        int opcionCueva = teclado.nextInt();

        while (opcionCueva < 1 || opcionCueva > 2) {
            System.out.print("Opcion no valida. Elige 1 o 2: ");
            opcionCueva = teclado.nextInt();
        }

        if (opcionCueva == 1) {

            int hallazgo = (int) (Math.random() * 8) + 1;

            System.out.println();
            System.out.println("Te adentras en la cueva y encuentras algo entre las rocas...");

            switch (hallazgo) {

                case 1:
                monedas = monedas + 100;
                System.out.println("Has encontrado 100 monedas.");
                break;

                case 2:
                monedas = monedas + 200;
                System.out.println("¡Un pequeño tesoro! Has encontrado 200 monedas.");
                break;

                case 3:
                caramelos = caramelos + 3;
                System.out.println("Has encontrado 3 caramelos.");
                break;

                case 4:
                monedas = monedas + 50;
                caramelos = caramelos + 2;
                System.out.println("Has encontrado 50 monedas y 2 caramelos.");
                break;

                case 5:
                System.out.println("Un ladron aparece y te exige 50 monedas.");

                if (monedas >= 50) {
                    monedas = monedas + 50;
                    System.out.println("El ladron huye con tus 50 monedas.");
                } else {
                    System.out.println("No tienes 50 monedas. El ladron se marcha.");
                }
                break;

                case 6:

                capturarPokemonAleatorio();
                break;
                case 7:

                capturarPokemonAleatorio();
                break;
                case 8:

                capturarPokemonAleatorio();
                break;
            }

        } else {
            System.out.println("Decides no entrar y sigues tu camino.");
        }


    }

    private static void explorarLagoReflejos() {

        System.out.println();
        System.out.println("================================================");
        System.out.println("             EL LAGO DE LOS REFLEJOS");
        System.out.println("================================================");
        System.out.println("Despues de dejar atras la cueva, continuas por un sendero");
        System.out.println("que desciende hasta un enorme lago.");
        System.out.println("El agua esta completamente tranquila y refleja las montañas.");
        System.out.println();
        System.out.println("De repente, algo brillante aparece flotando en medio del lago.");
        System.out.println("Parece una pequeña caja que se mueve lentamente con el agua.");
        System.out.println();
        System.out.println("Hannibal: ¿Que sera eso? Parece que podria contener algo...");

        char respuestaLago;

        do {
            System.out.println();
            System.out.println("¿Quieres acercarte para intentar coger el objeto?");
            System.out.println("S = Acercarme al objeto");
            System.out.println("N = Continuar mi camino");
            System.out.print("Tu respuesta: ");

            respuestaLago = teclado.next().charAt(0);

            if (respuestaLago != 'S' && respuestaLago != 's' && respuestaLago != 'N' && respuestaLago != 'n') {
                System.out.println("Respuesta no valida. Escribe S o N.");
            }

        } while (respuestaLago != 'S' && respuestaLago != 's' && respuestaLago != 'N' && respuestaLago != 'n');

        if (respuestaLago == 'S' || respuestaLago == 's') {

            System.out.println();
            System.out.println("Te acercas a la orilla y consigues recuperar la caja.");
            System.out.println("Al abrirla, descubres que contiene algo inesperado...");

            int hallazgoLago = (int) (Math.random() * 10) + 1;

            switch (hallazgoLago) {

                case 1:
                monedas += 100;
                System.out.println("¡Has encontrado 100 monedas dentro de la caja!");
                break;

                case 2:
                monedas += 300;
                System.out.println("¡Increible! Has encontrado 300 monedas.");
                break;

                case 3:
                caramelos += 5;
                System.out.println("Has encontrado 5 caramelos.");
                break;

                case 4:
                monedas += 50;
                caramelos += 3;
                System.out.println("Has encontrado 50 monedas y 3 caramelos.");
                break;

                case 5:
                System.out.println("¡La caja estaba preparada como una trampa!");
                System.out.println("Un ladron aparece desde unos arbustos y te exige 100 monedas.");

                if (monedas >= 100) {
                    monedas -= 100;
                    System.out.println("El ladron consigue escapar con tus 100 monedas.");
                } else {
                    System.out.println("No tienes suficientes monedas y el ladron se marcha.");
                }
                break;

                case 6:
                monedas += 200;
                System.out.println("¡Has encontrado una bolsa escondida con 200 monedas!");
                break;

                case 7:
                caramelos += 8;
                System.out.println("¡Que suerte! Has encontrado 8 caramelos.");
                break;

                case 8:
                capturarPokemonAleatorio();
                break;
                case 9:
                capturarPokemonAleatorio();
                break;
                case 10:

                capturarPokemonAleatorio();
                break;
            }

        } else {
            System.out.println();
            System.out.println("Hannibal: No tengo tiempo para detenerme.");
            System.out.println("Decides dejar el objeto flotando y continuar tu camino.");
        }

        // ENCUENTRO CON DAMIAN
        System.out.println();
        System.out.println("Al abandonar el lago, escuchas una voz familiar.");
        System.out.println("Damián: Vaya, Hannibal. Veo que has conseguido una medalla.");
        System.out.println("Hannibal: Damián. ¿Desde cuando te dedicas a seguirme?");
        System.out.println("Damián: No te hagas ilusiones. Solo quiero asegurarme de que");
        System.out.println("no llegues a ser mejor entrenador que yo.");
        System.out.println("Hannibal: Si quieres demostrar algo, gana tus propias medallas.");
        System.out.println("Damián: Disfruta de tu pequeña victoria. En Ciudad Brasal");
        System.out.println("descubriras que todavia estas muy lejos de mi nivel.");
        System.out.println("Damián se marcha por un sendero distinto.");
        System.out.println();
        System.out.println("A lo lejos distingues las chimeneas de Ciudad Brasal.");
        System.out.println("¡Has llegado al pueblo del segundo gimnasio!");


    }

    private static void explorarCaminoCiudadBrasal() {
        if (!rutaSegundoGimnasioExplorada) {

            System.out.println();
            System.out.println("================================================");
            System.out.println("          EL CAMINO A CIUDAD BRASAL");
            System.out.println("================================================");
            System.out.println("Tras conseguir la primera medalla, abandonas Pueblo de Roca.");
            System.out.println("Tu siguiente destino es Ciudad Brasal, donde se encuentra");
            System.out.println("el segundo gimnasio de la region de Valthera.");
            System.out.println();
            System.out.println("Hannibal: Nereo era fuerte, pero no pienso detenerme aqui.");
            System.out.println("Mientras avanzas, el camino se estrecha entre las montañas.");
            System.out.println("Una cueva oscura aparece junto al sendero.");
            System.out.println("En la entrada hay unas cajas abandonadas y varias huellas.");

            // EVENTO 1: CUEVA DEL ECO
            explorarCuevaEco();

            // EVENTO 2: LAGO DE LOS REFLEJOS
            explorarLagoReflejos();

            rutaSegundoGimnasioExplorada = true;
        }
    }

    private static void gestionarServiciosCiudadBrasal() {
        boolean enCiudadBrasal = true;

        while (enCiudadBrasal) {
            System.out.println();
            System.out.println("================================");
            System.out.println("          CIUDAD BRASAL");
            System.out.println("================================");
            System.out.println("1. Visitar el Centro Pokemon");
            System.out.println("2. Visitar la tienda");
            System.out.println("3. Ver inventario");
            System.out.println("4. Continuar hacia el segundo gimnasio");
            System.out.print("Elige una opcion: ");

            int opcionCiudad = teclado.nextInt();

            switch (opcionCiudad) {
                case 1:
                System.out.println();
                System.out.println("=== CENTRO POKEMON ===");
                curarEquipoCompleto();
                System.out.println("¡Todos tus Pokemon han recuperado su vida!");
                break;
                case 2:
                irTienda();
                break;
                case 3:
                verInventario();
                break;
                case 4:
                enCiudadBrasal = false;
                break;
                default:
                System.out.println("Opcion no valida.");
                break;
            }
        }
    }


    private static void historiaCiudadBrasal(int etapaInicio) {
        // =====================================
        // SEGUNDA PARTE: CAMINO A CIUDAD BRASAL
        // =====================================

        if (etapaInicio == 1 && etapaHistoria == 1) {

            explorarCaminoCiudadBrasal();

            // =====================================
            // CIUDAD BRASAL: SERVICIOS
            // =====================================

            gestionarServiciosCiudadBrasal();

            // =====================================
            // SEGUNDO GIMNASIO: VOLKAR
            // =====================================

            System.out.println();
            System.out.println("================================");
            System.out.println("          SEGUNDO GIMNASIO");
            System.out.println("================================");
            System.out.println("Entras en un gimnasio rodeado de roca volcanica y rios de lava.");
            System.out.println("Volkar: Soy Volkar, lider de tipo Fuego de Ciudad Brasal.");
            System.out.println("Volkar: Nereo me ha hablado de ti, pero no creas que sera facil.");
            System.out.println("Volkar: ¡Mi equipo te hara arder! ¡QUE COMIENCE EL COMBATE!");

            equipoRival[0] = 0;
            equipoRival[1] = 3;
            equipoRival[2] = 10;

            nivelRival[0] = 3;
            nivelRival[1] = 4;
            nivelRival[2] = 4;

            cantidadRival = 3;

            for (int i = 0; i < cantidadRival; i++) {
                vidaActualRival[i] = estadisticas[equipoRival[i]][0];
            }

            if (cantidadCombate == 0) {
                System.out.println();
                System.out.println("No tienes ningun Pokemon preparado para combatir.");
                System.out.println("Vuelve al menu y prepara tu equipo.");
            } else {

                boolean combateGanado = realizarCombate("Volkar", false);

                if (combateGanado) {

                    System.out.println("¡HAS GANADO EL COMBATE!");
                    System.out.println("Volkar: No puede ser... Has ganado.");
                    System.out.println("Volkar: Has conseguido la segunda medalla. Ahora te espera Damián.");

                    etapaHistoria = 2;

                    System.out.println();
                    System.out.println("Tus Pokemon reciben 100 puntos de experiencia.");

                    repartirExperiencia();

                } else {
                    System.out.println("HAS PERDIDO EL COMBATE...");
                    System.out.println("Volkar: ¡Te falta mucho entrenamiento!");
                    System.out.println("Puedes curarte y volver a intentarlo.");
                }
            }
        }

    }

    private static void explorarCuevaFinal() {
        if (!cuevaFinalExplorada) {

            System.out.println();
            System.out.println("================================================");
            System.out.println("          LA CUEVA DE LAS SOMBRAS");
            System.out.println("================================================");
            System.out.println("Tras derrotar a Volkar, sigues el camino hacia el Santuario de Valthera.");
            System.out.println("Antes de llegar, descubres una cueva llena de minerales y cofres.");
            System.out.println("¿Quieres explorarla?");
            System.out.println("1. Explorar la cueva");
            System.out.println("2. Pasar de largo");
            System.out.print("Elige una opcion: ");

            int opcionCuevaFinal = teclado.nextInt();

            while (opcionCuevaFinal < 1 || opcionCuevaFinal > 2) {
                System.out.print("Opcion no valida. Elige 1 o 2: ");
                opcionCuevaFinal = teclado.nextInt();
            }

            if (opcionCuevaFinal == 1) {

                int hallazgoFinal = (int) (Math.random() * 10) + 1;

                switch (hallazgoFinal) {

                    case 1:
                    case 2:
                    monedas += 100;
                    System.out.println("Has encontrado 100 monedas.");
                    break;

                    case 3:
                    monedas += 250;
                    System.out.println("¡Has encontrado 250 monedas!");
                    break;

                    case 4:
                    caramelos += 5;
                    System.out.println("Has encontrado 5 caramelos.");
                    break;

                    case 5:
                    monedas += 100;
                    caramelos += 3;
                    System.out.println("Has encontrado 100 monedas y 3 caramelos.");
                    break;

                    case 6:
                    System.out.println("Un ladron intenta robarte 100 monedas.");

                    if (monedas >= 100) {
                        monedas -= 100;
                        System.out.println("El ladron consigue escapar con 100 monedas.");
                    } else {
                        System.out.println("No llevas suficientes monedas y el ladron se marcha.");
                    }
                    break;

                    case 7:
                    capturarPokemonAleatorio();
                    break;

                    case 8:
                    capturarPokemonAleatorio();
                    break;
                    case 9:
                    capturarPokemonAleatorio();
                    break;
                    case 10:

                    capturarPokemonAleatorio();
                    break;
                }

            } else {
                System.out.println("Decides reservar tus fuerzas y continuar.");
            }

            cuevaFinalExplorada = true;
        }
    }

    private static void historiaSantuario(int etapaInicio) {
        // =====================================
        // TERCERA PARTE: CAMINO AL SANTUARIO
        // =====================================

        if (etapaInicio == 2 && etapaHistoria == 2) {

            // EXPLORACION DE LA CUEVA FINAL
            explorarCuevaFinal();

            // CURACION ANTES DEL COMBATE FINAL
            System.out.println();
            System.out.println("Antes de entrar en el santuario, encuentras un pequeño refugio.");
            System.out.println("Un cuidador se ofrece a curar a todo tu equipo.");
            System.out.println("¿Quieres que cure a tus Pokemon antes del combate contra Damián?");
            System.out.println("1. Si, curar a todo el equipo");
            System.out.println("2. No, continuar sin curarlos");
            System.out.print("Elige una opcion: ");

            int opcionCuracion = teclado.nextInt();

            while (opcionCuracion < 1 || opcionCuracion > 2) {
                System.out.print("Opcion no valida. Elige 1 o 2: ");
                opcionCuracion = teclado.nextInt();
            }

            if (opcionCuracion == 1) {

                curarEquipoCompleto();

                System.out.println("¡Todo tu equipo esta completamente curado!");

            } else {
                System.out.println("Decides guardar tus fuerzas y entrar tal como estas.");
            }

            // ENCUENTRO FINAL CON DAMIAN
            System.out.println();
            System.out.println("================================================");
            System.out.println("          EL CAMINO HACIA EL FINAL");
            System.out.println("================================================");
            System.out.println("Tras derrotar a Volkar, abandonas Ciudad Brasal.");
            System.out.println("El segundo gimnasio ha quedado atras. Solo queda una cosa:");
            System.out.println("resolver de una vez por todas tu rivalidad con Damián.");
            System.out.println();
            System.out.println("Hannibal: No voy a dejar que Damián decida hasta donde puedo llegar.");
            System.out.println("Al llegar al Puente de Ceniza, una figura te espera al otro lado.");
            System.out.println();
            System.out.println("Damián: Sabia que acabarias llegando hasta aqui.");
            System.out.println("Hannibal: Damián... ¿Que haces aqui?");
            System.out.println("Damián: Esperarte. No pienso permitir que me superes.");
            System.out.println("Damián: Antes eramos amigos, pero eso se acabo.");
            System.out.println("Damián: Hoy voy a demostrar quien es el mejor entrenador de Valthera.");
            System.out.println();
            System.out.println("Damián señala el antiguo Santuario de Valthera.");
            System.out.println("Damián: Entra. Aqui termina todo, Hannibal.");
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

            cantidadRival = 4;

            for (int i = 0; i < cantidadRival; i++) {
                vidaActualRival[i] = estadisticas[equipoRival[i]][0];
            }

            if (cantidadCombate == 0) {

                System.out.println();
                System.out.println("No tienes ningun Pokemon preparado para combatir.");
                System.out.println("Vuelve al menu y prepara tu equipo antes de enfrentarte a Damián.");

            } else {

                boolean combateGanado = realizarCombate("Damián", true);

                if (combateGanado) {

                    System.out.println("¡HAS DERROTADO A DAMIÁN!");
                    System.out.println();
                    System.out.println("Damián: No... No puede ser... ¿Como has podido vencerme?");
                    System.out.println("Hannibal: Esto termina aqui, Damián. No tenias que convertirte en mi enemigo.");
                    System.out.println("Damián: No necesito tu compasion. Esta derrota no cambia nada.");
                    System.out.println();
                    System.out.println("Damián se marcha del santuario sin mirar atras.");
                    System.out.println("Has completado tu aventura por Valthera.");
                    System.out.println("¡ENHORABUENA, HAS TERMINADO ACADEMIA DE CRIATURAS!");

                    juegoActivo = false;

                } else {

                    System.out.println("HAS PERDIDO EL COMBATE FINAL...");
                    System.out.println("Damián: Te lo dije. No estabas preparado para derrotarme.");
                    System.out.println("Retiras a tus Pokemon y decides recuperarte antes de volver a intentarlo.");

                    curarEquipoCompleto();

                    System.out.println("Tus Pokemon han recuperado toda su vida.");
                    System.out.println("Puedes cambiar tu equipo y volver a enfrentarte a Damián.");
                }
            }
        }

    }

    // Parte 3: Gestion de criaturas, tienda e inventario
    private static void mostrarCriaturas() {
        System.out.println();
        System.out.println("=== MIS CRIATURAS ===");

        if (cantidad == 0) {
            System.out.println("Todavia no tienes Pokemon.");
        } else {

            for (int i = 0; i < cantidad; i++) {

                int indicePokemon = equipo[i];

                System.out.println();
                System.out.println(nombres[indicePokemon]);
                System.out.println("Tipo: " + tipos[indicePokemon]);
                System.out.println("Nivel: " + nivel[i]);
                System.out.println("Experiencia: " + experiencia[i] + "/100");
                System.out.println("Vida: " + vidaActual[i] + "/" + vidaMaxima[i]);
                System.out.println("Ataque: " + (estadisticas[indicePokemon][1] + bonusAtaque[i]));
                System.out.println("Defensa: " + (estadisticas[indicePokemon][2] + bonusDefensa[i]));
                System.out.println("Ataques:");

                for (int j = 0; j < 3; j++) {
                    int indiceAtaque = ataquesPokemon[indicePokemon][j];

                    System.out.println((j + 1) + ". " + nombresAtaques[indiceAtaque] + " (Potencia: " + potenciaAtaques[indiceAtaque] + ")");
                }
            }
        }



        // =========================================
        // TIENDA
        // =========================================

    }

    // Parte 3: Gestion de criaturas, tienda e inventario
    private static void irTienda() {
        System.out.println();
        System.out.println("======= BIENVENIDO A LA TIENDA ========");
        System.out.println("Tienes " + monedas + " monedas.");
        System.out.println();
        System.out.println("1. Un caramelo (" + PRECIO_CARAMELO + " monedas)");
        System.out.println("2. Pack de 10 caramelos (80 monedas)");
        System.out.println("3. Salir de la tienda");
        System.out.print("¿Que quieres comprar?: ");

        int opcionTienda = teclado.nextInt();

        if (opcionTienda == 1) {

            if (monedas >= PRECIO_CARAMELO) {
                caramelos = caramelos + 1;
                monedas = monedas - PRECIO_CARAMELO;
                System.out.println("Has comprado 1 caramelo.");
                System.out.println("Ahora tienes " + caramelos + " caramelos y " + monedas + " monedas.");
            } else {
                System.out.println("No tienes monedas suficientes.");
            }

        } else if (opcionTienda == 2) {

            if (monedas >= 80) {
                caramelos = caramelos + 10;
                monedas = monedas - 80;
                System.out.println("Has comprado 10 caramelos.");
                System.out.println("Ahora tienes " + caramelos + " caramelos y " + monedas + " monedas.");
            } else {
                System.out.println("No tienes monedas suficientes.");
            }

        } else if (opcionTienda == 3) {
            System.out.println("Sales de la tienda.");
        } else {
            System.out.println("Opcion no valida.");
        }



        // =========================================
        // INVENTARIO
        // =========================================

    }

    // Parte 3: Gestion de criaturas, tienda e inventario
    private static void verInventario() {
        System.out.println();
        System.out.println("=== INVENTARIO ===");
        System.out.println("Caramelos: " + caramelos);
        System.out.println("Monedas: " + monedas);



        // =========================================
        // PREPARAR EQUIPO DE COMBATE
        // =========================================

    }

    // Parte 3: Gestion de criaturas, tienda e inventario
    private static void prepararEquipoCombate() {
        System.out.println();
        System.out.println("=== EQUIPO DE COMBATE ===");

        if (cantidad == 0) {
            System.out.println("Todavia no tienes ningun Pokemon.");
            return;
        }

        cantidadCombate = 0;

        System.out.println("Estos son tus Pokemon:");

        for (int i = 0; i < cantidad; i++) {
            System.out.println((i + 1) + ". " + nombres[equipo[i]]);
        }

        System.out.println("Puedes elegir hasta 3 Pokemon para combatir.");

        while (cantidadCombate < 3 && cantidadCombate < cantidad) {

            int numero = 0;
            boolean repetido;

            do {
                repetido = false;

                System.out.println("Elige un Pokemon (introduce su numero):");
                numero = teclado.nextInt();

                if (numero < 1 || numero > cantidad) {
                    System.out.println("Numero no valido, prueba otra vez.");
                } else {

                    for (int j = 0; j < cantidadCombate; j++) {
                        if (numero - 1 == equipoCombate[j]) {
                            repetido = true;
                            System.out.println("Ese Pokemon ya ha sido elegido.");
                        }
                    }
                }

            } while (numero < 1 || numero > cantidad || repetido);

            equipoCombate[cantidadCombate] = numero - 1;
            cantidadCombate++;

            System.out.println("Pokemon añadido al equipo.");

            if (cantidadCombate < 3 && cantidadCombate < cantidad) {

                int opcionEquipo;

                do {
                    System.out.println("¿Quieres añadir otro Pokemon?");
                    System.out.println("1. Si");
                    System.out.println("2. No");

                    opcionEquipo = teclado.nextInt();

                    if (opcionEquipo != 1 && opcionEquipo != 2) {
                        System.out.println("Opcion no valida. Elige 1 o 2.");
                    }

                } while (opcionEquipo != 1 && opcionEquipo != 2);

                if (opcionEquipo == 2) {
                    break;
                }
            }
        }

        System.out.println();
        System.out.println("=== TU EQUIPO DE COMBATE ===");

        for (int i = 0; i < cantidadCombate; i++) {
            System.out.println((i + 1) + ". " + nombres[equipo[equipoCombate[i]]]);
        }



    }

    // Parte 3: Gestion de criaturas, tienda e inventario
    private static void usarCaramelo() {
        System.out.println();
        System.out.println("=== USAR CARAMELO ===");

        if (caramelos == 0) {
            System.out.println("No tienes caramelos.");
        } else {
            for (int i = 0; i < cantidad; i++) {
                System.out.println((i + 1) + ". " + nombres[equipo[i]] + " (Nivel " + nivel[i] + ")");
            }
            System.out.print("¿A cual das el caramelo? (0 para cancelar): ");
            int elegido = teclado.nextInt();

            while (elegido < 0 || elegido > cantidad) {
                System.out.print("Opcion no valida. Elige de nuevo: ");
                elegido = teclado.nextInt();
            }

            if (elegido > 0 && nivel[elegido - 1] < 100) {
                int p = elegido - 1;

                nivel[p]++;
                caramelos--;

                vidaMaxima[p] += 3;
                vidaActual[p] += 3;
                bonusAtaque[p] += 3;
                bonusDefensa[p] += 3;

                System.out.println(nombres[equipo[p]] + " sube al nivel " + nivel[p] + ": Vida, Ataque y Defensa +3");
            }else{
                System.out.println("El Pokemon elegido ya está a nivel máximo");
            }

        }



        // =========================================
        // SALIR DEL JUEGO
        // =========================================

    }

}
