# SecureAuth DevSecOps Gateway 🛡️☕

**SecureAuth DevSecOps Gateway** es una API REST de infraestructura desarrollada en Java 21 y Spring Boot 3.x diseñada bajo patrones de seguridad defensiva. Actúa como un microservicio centralizado de autenticación, autorización basada en roles (RBAC) y auditoría inmutable de solicitudes web para ecosistemas distribuidos, aplicaciones desacopladas o dispositivos IoT.

El sistema mitiga los riesgos comunes de la guía OWASP mediante el uso de hashes criptográficos unidireccionales y la emisión de tokens **JWT (JSON Web Tokens)** firmados para delegar accesos de forma segura sin mantener sesiones pesadas en el servidor (Stateless).

---

## 🎯 Problema que Resuelve
En arquitecturas modernas, duplicar la lógica de seguridad en múltiples microservicios o aplicaciones cliente rompe el principio DRY (*Don't Repeat Yourself*) y multiplica la superficie de ataque. 

Este componente centraliza la verificación de identidad, garantizando que:
1. Ninguna solicitud no autorizada llegue a la lógica de negocio interna.
2. Cada evento, método HTTP y código de estado (`200 OK`, `401 Unauthorized`, `403 Forbidden`) quede registrado en un historial histórico auditable y resistente a la manipulación.

---

## 🛠️ Arquitectura del Sistema y Flujo de Peticiones

El Gateway divide las responsabilidades en capas desacopladas mediante la canalización interna de Spring Framework:

1. **Filtro de Interceptación Criptográfica (`security/JwtAuthenticationFilter`):** Hereda de `OncePerRequestFilter`. Valida la presencia de la cabecera `Authorization: Bearer <token>`, descifra los claims y carga las autoridades en el contexto de seguridad antes de la ejecución del hilo principal.
2. **Filtro de Seguridad Fluido (`config/SecurityConfig`):** Define políticas estrictas de control de acceso (*Role-Based Access Control*) desacopladas del uso de utilidades obsoletas, gestionando rutas protegidas y liberando endpoints críticos mediante cadenas estáticas directas.
3. **Capa de Auditoría Inmutable (`config/AuditInterceptor`):** Implementa un `HandlerInterceptor` de Spring MVC que evalúa de forma transparente el resultado de cada transacción web en su fase `afterCompletion`, persistiendo el rastro de manera asíncrona sin afectar el tiempo de respuesta del cliente.

---

## 🚀 Tecnologías y Herramientas Utilizadas

* **Java 21 & Spring Boot 3.x:** Entorno robusto de grado empresarial para el core del backend.
* **Spring Security:** Motor principal de cifrado, filtros perimetrales y control de acceso basado en roles.
* **JJWT (Java JWT - io.jsonwebtoken):** Librería criptográfica avanzada para firmas HMAC-SHA de 256 bits mediante claves dinámicas seguras.
* **Spring Data JPA & Hibernate:** Capa de abstracción de datos y mapeo objeto-relacional (ORM) automático de esquemas SQL.
* **Lombok:** Optimización de código limpio mediante inyección dinámica de constructores y mutadores en tiempo de compilación.
* **H2 Database:** Base de datos relacional SQL en memoria ideal para testing rápido, desarrollo ágil y auditoría visual de esquemas.

---

## 📊 Entidades del Modelo Relacional (Consola H2)

Al iniciar el servidor, el ORM de Hibernate autogenera y actualiza las siguientes estructuras seguras en memoria:

* **`users`:** Almacena las credenciales únicas de acceso con contraseñas encriptadas mediante el algoritmo de hashing robusto `BCryptPasswordEncoder`.
* **`user_roles`:** Tabla relacional puente para el manejo y escalabilidad de múltiples permisos de usuario (`ROLE_USER`, `ROLE_ADMIN`, `ROLE_DEVICE`).
* **`audit_logs`:** Registro inmutable indexado por marcas de tiempo exactas (`LocalDateTime`) que documenta el comportamiento de la API (Usuario ejecutor, Método HTTP, URL destino y Código de Estado).

---

## 💻 Instalación y Ejecución Local

### 1. Clonar el repositorio
```bash
git clone [https://github.com/tu-usuario/secure-auth-gateway.git](https://github.com/tu-usuario/secure-auth-gateway.git)
cd secure-auth-gateway

2. Compilar y resolver dependencias del POM con Maven
Bash

mvn clean install -DskipTests

3. Levantar el servidor en tu entorno local (Fedora/Linux)
Bash

mvn spring-boot:run

El Gateway estará escuchando peticiones en http://localhost:8080/.
