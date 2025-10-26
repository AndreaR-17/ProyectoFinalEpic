 Descripción del Proyecto

Mi proyecto es una aplicación móvil de retos diarios donde el usuario puede registrar y marcar actividades que ayudan a mejorar sus hábitos, como beber agua, caminar o escribir cosas positivas.
Cada vez que el usuario completa un reto, la app actualiza su progreso y muestra su racha de días consecutivos.
La idea principal es motivar al usuario con tareas simples y visuales, usando una interfaz amigable y colorida.

 Instrucciones de Instalación

Abrir el proyecto en Android Studio.

Verificar que esté configurado el SDK de Android y el emulador o un dispositivo físico para pruebas.

Ejecutar el proyecto presionando Run 

Para conectar la app con n8n, ingresar la URL del webhook en el código donde se envían los datos (por ejemplo: https://mi-servidor-n8n.com/webhook/retos).

Probar el flujo marcando un reto como completado y verificando que la información se guarde correctamente en n8n.

 Explicación de la Integración con n8n

La integración con n8n se usa para simplificar la lógica del proyecto.
En lugar de guardar la información directamente en una base de datos desde Android, la app envía los datos a un flujo de n8n mediante un Webhook.
Dentro de n8n, los datos se procesan y se guardan automáticamente en una hoja de cálculo o base de datos, y también se pueden enviar notificaciones o correos electrónicos al usuario.
De esta forma, la app solo se encarga de la parte visual, mientras que n8n maneja el almacenamiento y las automatizaciones.

 Requisitos y Dependencias

Android Studio (versión actual recomendada).

Conexión a Internet para enviar y recibir datos del flujo n8n.

Cuenta o instancia de n8n (puede ser local o en la nube).

Capturas

<img width="806" height="674" alt="image" src="https://github.com/user-attachments/assets/917e4f3b-2395-46b6-ba55-2da8aa32eb20" />
<img width="1365" height="562" alt="image" src="https://github.com/user-attachments/assets/aa7cd0d1-fea6-41dc-a062-5b1b599ba559" />
<img width="357" height="742" alt="image" src="https://github.com/user-attachments/assets/139fdaac-5eea-450d-ba0a-3381955815e4" />
<img width="348" height="768" alt="image" src="https://github.com/user-attachments/assets/1061bba4-eb36-4481-8cc6-8d74c7a32507" />



Google Sheets o base de datos conectada a n8n (opcional).

Librerías básicas de Android para peticiones HTTP (por ejemplo, Volley o Retrofit).
