Pasos para ejecutar la rest API de forma local:
1.Abre el directorio del proyecto en algún editor de codigo o dirigete a la ruta a través de la terminal.
si es la primera vez que abres el proyecto se tiene que descargar las dependencias correspondientes.
2.para esto ejecuta el comando ./gradlew build en la terminal cuando te encuentres en la ruta del directorio del proyecto.
3.Si aparece un error es probable que el archivo build no tenga los permisos correspondientes asi que debes ejecutar, chmod +x gradlew y luego volver a ejecutar el paso a. para descargar las dependencias.
4.luego debes ejecutar el comando ./gradlew build -x test ya que una dependencia se descarga activando la funcion test
5.finalmente para ejecutar ./gradlew bootrun, cuando se este ejecutando se mostrará un mensaje de ejecución con el tiempo de ejecución en un conteo.

consejos extra:
1.por ahora se esta usando la base de datos local debido a que no se encuentran todas las entidades creadas o no estas completas.
    nombre de la base de datos proyecto_asistencia
    contrasena 0000

http://localhost:8081/swagger-ui/index.html

para actualizar las dependencias se puede hacer una de las siguiente operaciones
1= ./gradlew build
o si no funciona
2= ./gradlew clean build --refresh-dependencies

//////////////////////IMPORTANTE
-para ya no rastrear se borro el archivo application.properties de la ruta "src/main/resources/application.properties"
si se borra el archivo en el proximo pull solo se debe copiar el archivo y borrar el "-example" al archivo "application-example.properties" 
al final debes tener una copia con el nombre "application.properties"