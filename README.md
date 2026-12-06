# Videojuego

Juego de esquivar enemigos hecho en Java Swing. Controlas una nave y tienes
que sobrevivir a dos drones que rebotan en los bordes del escenario.

## Cómo jugar

Mueve la nave con las flechas del teclado o los botones de dirección.
Empiezas con tres vidas. Cada choque cuesta una vida y los drones implicados
reaparecen en una zona libre. Ganas diez puntos cada cinco segundos y la
partida termina al alcanzar 200 puntos o al perder las tres vidas.

## Cómo ejecutarlo

Necesitas un JDK 17 o posterior. Abre en NetBeans la carpeta con el
`pom.xml` como proyecto Maven y ejecuta la clase
`ns.dam.videojuego.Videojuego`.

## Javadoc

Abre [el índice de la documentación](javadoc/index.html) en un navegador.
Para regenerarla con Maven, ejecuta `mvn clean package` y copia la carpeta
`target/apidocs` a la raíz del proyecto con el nombre `javadoc`.