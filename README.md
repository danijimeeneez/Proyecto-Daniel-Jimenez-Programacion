# Academia de Criaturas

**Versión: 2.0**

## 1. ¿En qué consiste?

**Academia de Criaturas** es un videojuego de aventuras por consola desarrollado en Java e inspirado en los juegos de Pokémon.

El jugador comienza eligiendo una criatura inicial y se embarca en una aventura por la región de Valthera. Durante el recorrido podrá explorar diferentes lugares, encontrar y capturar nuevas criaturas, conseguir objetos, mejorar su equipo y enfrentarse a distintos entrenadores.

El objetivo principal es conseguir las dos medallas de gimnasio y derrotar a Damián, el rival del protagonista, en el combate final para completar la aventura.

## 2. Objetivo del juego

El objetivo es avanzar por la historia, conseguir criaturas cada vez más fuertes y preparar un equipo adecuado para superar los diferentes combates.

Para completar el juego será necesario:

- Elegir una criatura inicial.
- Explorar las diferentes zonas de la región.
- Encontrar y capturar nuevas criaturas.
- Entrenar al equipo mediante combates y experiencia.
- Conseguir las dos medallas de gimnasio.
- Derrotar a Damián en el combate final.

## 3. Reglas del juego

- El jugador debe elegir una de las tres criaturas iniciales: Charmander, Squirtle o Bulbasaur.
- Durante la aventura se pueden encontrar y capturar nuevas criaturas.
- Cada criatura tiene sus propias estadísticas, tipo y ataques.
- Los tipos elementales influyen en la eficacia de los ataques durante los combates.
- Las criaturas pueden ganar experiencia y subir de nivel.
- Al subir de nivel, las criaturas mejoran sus estadísticas y pueden desbloquear nuevos ataques.
- El equipo de combate permite preparar las criaturas que participarán en los enfrentamientos.
- Los objetos se pueden consultar en el inventario y algunos se pueden comprar en la tienda.
- Es necesario conseguir las dos medallas de gimnasio para avanzar hasta el final de la aventura.
- Para completar el juego hay que derrotar a Damián en el combate final.

## 4. Características principales

- **Elección inicial:** posibilidad de elegir entre Charmander, Squirtle y Bulbasaur.
- **Exploración:** diferentes lugares para visitar, como bosques, ruinas y cuevas.
- **Encuentros y capturas:** posibilidad de encontrar y conseguir nuevas criaturas durante la aventura.
- **Combates:** enfrentamientos contra entrenadores, líderes de gimnasio y rivales.
- **Tipos y ataques:** las criaturas tienen diferentes tipos, estadísticas y ataques. Los tipos pueden influir en el daño realizado durante los combates.
- **Experiencia y niveles:** las criaturas pueden ganar experiencia y subir de nivel para mejorar sus estadísticas y desbloquear nuevos ataques.
- **Tienda:** permite comprar caramelos utilizando las monedas conseguidas durante la aventura.
- **Inventario:** permite consultar los objetos disponibles.
- **Centro Pokémon:** permite recuperar la vida de las criaturas.
- **Equipo de combate:** permite preparar las criaturas que participarán en los enfrentamientos.
- **Historia:** el jugador avanza por diferentes etapas hasta llegar al enfrentamiento final.

## 5. Cómo jugar

El juego funciona mediante un sistema de menús y opciones en la consola. El jugador tendrá que introducir números o responder a diferentes preguntas para tomar decisiones y avanzar en la historia.

Para jugar, hay que abrir el proyecto en un entorno compatible con Java, como Visual Studio Code, y ejecutar la clase principal `Juego`.

### Requisitos

- Tener instalado el JDK de Java.
- Disponer de una terminal o un entorno de desarrollo compatible con Java.

### Compilación y ejecución

Desde la carpeta principal del proyecto, se puede compilar y ejecutar mediante los siguientes comandos:

```bash
javac -d bin src/Juego.java src/util/*.java
java -cp bin Juego
```

El archivo principal del videojuego es `Juego.java`, situado dentro de la carpeta `src`.

## 6. Tecnologías utilizadas

- **Java:** lenguaje utilizado para desarrollar el videojuego.
- **Visual Studio Code:** entorno de desarrollo utilizado para escribir y ejecutar el código.
- **Git:** sistema de control de versiones utilizado para gestionar los cambios del proyecto.
- **GitHub:** plataforma utilizada para almacenar y compartir el proyecto.

## 7. Organización del proyecto

El proyecto está organizado en diferentes carpetas y archivos para separar el código fuente de otros documentos:

```text
AcademiaDeCriaturas/
│
├── src/
│   ├── Juego.java
│   └── util/
│       ├── ColoresANSI.java
│       └── LectorConsola.java
│
├── docs/
├── .gitignore
├── README.md
└── commits.txt
```

- `src/`: contiene el código fuente del videojuego.
- `Juego.java`: contiene la lógica principal del juego.
- `util/`: contiene las clases auxiliares utilizadas por el programa.
- `ColoresANSI.java`: permite utilizar colores en la consola.
- `LectorConsola.java`: facilita la lectura y validación de los datos introducidos por el jugador.
- `docs/`: contiene la documentación del proyecto.
- `.gitignore`: indica los archivos y carpetas que no deben subirse al repositorio.
- `README.md`: contiene la información y explicación del proyecto.
- `commits.txt`: contiene el historial de cambios realizados en el repositorio.

## 8. Cambios respecto a la versión 1.0

Respecto a la primera versión del proyecto, se han realizado diferentes mejoras y se han incorporado nuevas funcionalidades:

- **Modularización del código:** organización del programa mediante métodos para separar las diferentes funcionalidades.
- **Clases auxiliares:** incorporación de `ColoresANSI` y `LectorConsola` para mejorar la presentación y la lectura de datos.
- **Validación de datos:** mejora del control de las entradas introducidas por el jugador.
- **Sistema de combates:** ampliación y mejora de la lógica de los enfrentamientos.
- **Experiencia y niveles:** incorporación de un sistema de experiencia para que las criaturas puedan subir de nivel.
- **Ataques:** incorporación de nuevos ataques que se desbloquean al alcanzar determinados niveles.
- **Menús:** mejora de la organización y navegación por las diferentes opciones del juego.
- **Historia:** desarrollo de nuevas zonas y enfrentamientos para avanzar hasta el combate final.

## 9. Autor

**Daniel Jiménez**

Curso: 1.º DAW