# Club Náutico - Sistema de Gestión Web

## 📋 Descripción del Proyecto

Aplicación web para la gestión integral de un club náutico, desarrollada siguiendo el patrón Modelo-Vista-Controlador (MVC). El sistema facilita la administración de socios, embarcaciones, alquileres y reservas mediante una interfaz intuitiva y una base de datos relacional robusta.

## 👥 Equipo de Desarrollo - Equipo 9

- **Álvaro Cabeza Arjona** (GM2) - [alvaroca05]
- **Lucía Alba Rueda** (GM1) - [@i32alrul]
- **David Ángel Aramyan** (GM2) - [davidparapw]
- **Francisco Javier Camacho Marín** (GM2) - [francamacho06]

**Repositorio:** [https://github.com/i32alrul/Practicas-PW-equipo-10.git](https://github.com/i32alrul/Practicas-PW-equipo-10.git)

## 🛠️ Tecnologías Utilizadas

- **Backend:** Java con Spring Boot
- **Persistencia:** JPA (Java Persistence API) 
- **Base de Datos:** MySQL
- **Frontend:** Thymeleaf, HTML, CSS
- **Control de Versiones:** Git + GitHub

## 📦 Estructura del Proyecto

```
club-nautico/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── model/          # Entidades del dominio
│   │   │   ├── repository/     # Acceso a datos (JPA)
│   │   │   └── controller/     # Controladores HTTP
│   │   └── resources/
│   │       ├── templates/      # Vistas Thymeleaf
│   │       ├── static/         # CSS y recursos estáticos
│   │       └── application.properties
│   └── test/
├── database/
│   └── schema.sql
└── README.md
```

## ⚙️ Funcionalidades Implementadas

### A. Gestión de Socios ✅
- **Inscripción de socios:** Registro con validación de DNI duplicado, información personal y título de patrón
- **Ampliación de inscripción:** Conversión de individual a familiar con actualización automática de cuota
- **Listado de socios:** Visualización completa con fecha de alta, tipo de inscripción y titulación
- **Listado de inscripciones:** Consulta de titular, miembros asociados y cuota actual

**Tipos de inscripción:**
- **Individual:** 300€/año (solo titular mayor de edad)
- **Familiar:** Titular (300€) + segundo adulto (250€) + hijos (100€ c/u)

### B. Gestión de Embarcaciones y Patrones ✅
- **Alta de embarcaciones:** Registro con validación de unicidad de matrícula y nombre
- **Alta de patrones:** Registro con comprobación de DNI duplicado
- **Asignación de patrones:** Vinculación patrón-embarcación con validación de disponibilidad y confirmación de reemplazos
- **Consulta por tipo:** Búsqueda filtrada mostrando si tienen patrón asignado

**Tipos de embarcación:** VELERO, MOTO, YATE

### C. Alquiler de Embarcaciones ✅
- **Búsqueda de disponibilidad:** Consulta de embarcaciones libres por rango de fechas
- **Gestión de alquileres:** Validación de disponibilidad, capacidad y titulación del socio
- **Cálculo automático:** Precio basado en días y número de personas (20€/persona/día)
- **Listado de alquileres:** Visualización de reservas futuras con datos completos
- **Asignación automática:** Obtención del titular a partir del DNI del socio

**Restricciones:**
- Solo socios con título de patrón
- Validación de solapamientos de fechas

### D. Reservas de Actividades ✅
- **Reserva con patrón:** Selección de embarcaciones con patrón disponible para eventos de un día
- **Validación completa:** Capacidad, disponibilidad y propósito de la actividad
- **Cálculo de precio:** 40€/persona (patrón incluido ocupa plaza)
- **Registro detallado:** Almacenamiento del motivo y datos de la reserva

### E. Funcionalidades Adicionales
- ✅ **Validación de disponibilidad:** Sistema que evita solapamientos de fechas
- ✅ **Mensajes de confirmación:** Feedback claro de éxito/error en cada operación
- ✅ **Interfaz intuitiva:** Formularios validados, menús organizados y navegación sencilla
- ✅ **Historial de precios:** Almacenamiento del precio final para mantener estabilidad ante cambios futuros

## 🗄️ Modelo de Datos

### Entidades Principales

El sistema está compuesto por 6 entidades relacionadas:

#### SOCIO
- `dni` (PK): Identificador único
- `nombre`, `apellidos`, `direccion`
- `fechaNacimiento`, `fechaInscripcion`
- `idInscripcion` (FK): Referencia a inscripción
- `tipo_patron_embarcacion`: Titulación

#### INSCRIPCION
- `id` (PK): Identificador autoincremental
- `dni`: DNI del titular
- `tipo`: INDIVIDUAL, FAMILIAR, NONE
- `cuota`: Importe calculado según miembros

#### PATRON
- `dni` (PK): Identificador único
- `nombre`, `apellidos`
- `fechanacimiento`
- `expiracionTituloPatron`: Fecha de caducidad

#### EMBARCACION
- `matricula` (PK): Identificador único
- `nombre`, `tipo` (VELERO, MOTO, YATE)
- `dimensiones`, `num_plazas`
- `patron` (FK): Patrón asignado (opcional)

#### ALQUILER
- `id` (PK): Identificador autoincremental
- `titular`: Socio responsable
- `dniSocio` (FK): Referencia al socio
- `matriculaEmbarcacion` (FK): Embarcación alquilada
- `fechaInicio`, `fechaFin`: Rango de alquiler
- `numPersonas`: Plazas solicitadas
- `precioTotal`: Importe calculado

#### RESERVA
- `id` (PK): Identificador autoincremental
- `fechaReserva`: Fecha del evento
- `plazas`: Número de plazas
- `proposito`: Descripción de la actividad
- `patron` (FK): Patrón que conduce
- `precioTotal`: Importe calculado

### Relaciones Principales

- **Socio ↔ Inscripción (1:N):** Un socio tiene una inscripción; una inscripción puede tener varios socios (familiar)
- **Socio ↔ Alquiler (1:N):** Un socio puede realizar varios alquileres
- **Embarcación ↔ Patrón (0:1 - 0:1):** Relación opcional bidireccional
- **Embarcación ↔ Alquiler (1:N):** Una embarcación puede ser alquilada múltiples veces
- **Embarcación ↔ Reserva (1:N):** Una embarcación puede tener varias reservas
- **Patrón ↔ Reserva (1:N):** Un patrón puede participar en varias reservas

## 🎯 Decisiones de Diseño

### Base de Datos
- **Separación Socio-Inscripción:** Evita duplicación de datos en inscripciones familiares y facilita gestión de cuotas
- **DNI como clave primaria:** En Socio y Patrón para validación de duplicados según requisitos
- **IDs autoincrementales:** Para entidades internas (Inscripción, Alquiler, Reserva)
- **Entidades separadas:** Alquiler y Reserva diferenciadas por sus reglas de negocio distintas
- **FK opcional en Embarcación:** Permite embarcaciones sin patrón asignado (0:1)
- **Almacenamiento de precios:** Conserva historial estable ante cambios futuros de tarifas

### Arquitectura MVC
- **Model:** Entidades del dominio con anotaciones JPA
- **Repository:** Operaciones de persistencia mediante Spring Data JPA
- **Controller:** Gestión de peticiones HTTP y lógica de negocio
- **View:** Templates Thymeleaf con validación de formularios

## 🔧 Problemas Resueltos

### 1. Conexión con Base de Datos
**Problema:** Errores de conexión inicial  
**Solución:** Revisión de dependencias en `pom.xml` y corrección de parámetros en `application.properties`

### 2. Gestión de Identificadores
**Problema:** Conflictos por asignación manual de IDs  
**Solución:** Implementación de `AUTO_INCREMENT` en MySQL para generación automática

### 3. Ampliación de Inscripciones Familiares
**Problema:** Validación compleja de tipos de miembros  
**Solución:** Lógica adaptada para permitir cualquier familiar mayor de edad con validación flexible

