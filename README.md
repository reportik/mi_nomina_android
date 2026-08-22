# Mi Nómina Android

Aplicación Android nativa para gestión de nómina, permisos y notificaciones para empleados.

## 📋 Información General

- **Lenguaje**: Kotlin 1.7.21
- **SDK Mínimo**: 26 (Android 8.0)
- **SDK Objetivo**: 34 (Android 14)
- **Versión Actual**: 2.0.2 (versionCode 7)
- **Package ID**: com.iteknia.minomina.v2

## 🏗️ Arquitectura del Proyecto

### Estructura de Paquetes

```
com.iteknia.minomina/
├── api/              # Clientes API (Retrofit, manejo de errores)
├── custom/           # Componentes personalizados (BaseActivity, adapters)
├── generatepassword/ # Cambio de contraseña
├── leaveOfAbsence/   # Gestión de permisos y ausencias
├── login/            # Pantalla de login
├── menu/             # Menú principal
├── models/           # Modelos de datos (EmployeeProfile, Payroll, etc.)
├── notifications/    # Gestión de notificaciones
├── payroll/          # Consulta de nóminas y recibos
├── profile/          # Perfil de empleado
└── utils/            # Utilidades y constantes
```

### Pantallas Principales

- **SplashActivity**: Pantalla de carga inicial
- **LoginActivity**: Autenticación de usuarios
- **MainMenuActivity**: Menú principal de la aplicación
- **PayrollActivity**: Consulta de nóminas y recibos PDF
- **LeaveOfAbsenceListActivity**: Lista de permisos y ausencias
- **NotificationsActivity**: Historial de notificaciones
- **ProfileActivity**: Perfil del empleado
- **ChangePasswordActivity**: Cambio de contraseña

## 🔧 Tecnologías y Dependencias

### Core Android
- AndroidX AppCompat 1.6.1
- Material Design Components 1.9.0
- ConstraintLayout 2.0.4
- CoordinatorLayout 1.2.0
- CardView 1.0.0

### Red y API
- Retrofit 2.9.0 (cliente HTTP)
- Converter Gson 2.9.0 (serialización JSON)
- OkHttp Logging Interceptor 4.9.0
- RxJava 2.2.19 (programación reactiva)
- RxAndroid 2.1.1

### Utilidades
- Joda-Time 2.10.8 (manejo de fechas)
- Android PDF Viewer 3.2.0-beta.3 (visualización de PDFs)
- PRDownloader 1.0.2 (descarga de archivos)

### Servicios
- Firebase BOM 31.3.0
- Firebase Messaging KTX (notificaciones push)

## 🔐 Configuración de Entornos

La aplicación soporta tres entornos configurables en `MiNomina.kt`:

- **DEV**: Desarrollo (emulador: 10.0.2.2)
- **QA**: Pruebas
- **PROD**: Producción (configuración actual)

Para cambiar de entorno, modificar la variable `CURRENT_ENV` en la clase `MiNomina`.

### URLs de API

- **API Principal**: Gestión de nómina y permisos
  - DEV/QA: `http://10.0.2.2:8080/`
  - PROD: `http://192.168.0.141:8080/`

- **API Invtek**: Autenticación y login
  - DEV/QA: `http://iteknia.ddnsgeek.com:8088/`
  - PROD: `http://iteknia.ddnsgeek.com:8087/`

## 📦 Build y Firma

### Configuración de Keystore

El proyecto usa `keystore.properties` para la configuración de firma en release. Copiar `keystore.properties.example` y completar con los valores reales.

### Comandos de Build

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Instalar en dispositivo conectado
./gradlew installDebug
```

## 🚀 Migración a iOS - Recomendación

### Análisis de Opciones

#### ✅ RECOMENDADO: Kotlin Multiplatform (KMP)

**Ventajas:**
- **Máxima reutilización de código**: Compartir lógica de negocio (models, API, utils) ~70-80% del código
- **Mismo lenguaje**: El equipo ya conoce Kotlin, curva de aprendizaje mínima
- **Mantenimiento unificado**: Un solo código base para lógica de negocio
- **Compose Multiplatform**: UI declarativa similar a Jetpack Compose (si ya lo usas o planeas usarlo)
- **Ecosistema Kotlin**: Acceso a librerías Kotlin existentes

**Desventajas:**
- Curva de aprendizaje para Compose Multiplatform (si no conoces Compose)
- Ecosistema más joven que Flutter o nativo
- Algunas librerías específicas de Android necesitan alternativas

**Esfuerzo estimado**: 3-4 meses (reutilizando 70-80% del código)

---

#### ⚠️ Opción 2: Flutter

**Ventajas:**
- UI unificada para ambas plataformas
- Ecosistema maduro y gran comunidad
- Hot reload para desarrollo rápido

**Desventajas:**
- **Reescribir TODO en Dart**: 100% del código necesita migración
- Curva de aprendizaje alta (nuevo lenguaje y framework)
- Pérdida de inversión en Kotlin existente
- Dificultad para integrar con código nativo específico

**Esfuerzo estimado**: 6-8 meses (reescribiendo todo)

---

#### ❌ NO RECOMENDADO: SwiftUI Nativo

**Ventajas:**
- Mejor performance y experiencia nativa iOS
- Acceso completo a APIs de iOS

**Desventajas:**
- **Reescribir TODO en Swift**: 100% del código
- **Doble mantenimiento**: Lógica de negocio duplicada en Kotlin y Swift
- Curva de aprendizaje alta (nuevo lenguaje)
- Mayor esfuerzo a largo plazo

**Esfuerzo estimado**: 8-10 meses (reescribiendo todo + mantenimiento duplicado)

---

### 🎯 Estrategia de Migración Recomendada (KMP)

#### Fase 1: Preparación (2-3 semanas)
1. Actualizar Kotlin a versión compatible con KMP (1.9+)
2. Migrar dependencias a versiones KMP-compatible
3. Separar código en módulos: `shared` (común) y `androidApp` (específico Android)

#### Fase 2: Módulo Shared (4-6 semanas)
1. Mover models, API clients, utils al módulo shared
2. Reemplazar librerías Android-specific con alternativas KMP:
   - Retrofit → Ktor
   - Joda-Time → kotlinx-datetime
   - RxJava → Kotlin Coroutines/Flow
3. Implementar lógica de negocio en shared

#### Fase 3: App iOS (6-8 semanas)
1. Crear proyecto iOS con KMP
2. Implementar UI con SwiftUI o Compose Multiplatform
3. Integrar módulo shared
4. Migrar Firebase Messaging a iOS (APNs)

#### Fase 4: Testing y Refinamiento (2-4 semanas)
1. Testing en ambos platforms
2. Ajustes de UI específicos por plataforma
3. Optimización de performance

### 📊 Comparación de Esfuerzo

| Opción | Reutilización Código | Tiempo Estimado | Curva Aprendizaje | Mantenimiento |
|--------|---------------------|-----------------|-------------------|---------------|
| **KMP** | 70-80% | 3-4 meses | Baja-Media | Bajo |
| Flutter | 0% | 6-8 meses | Alta | Medio |
| SwiftUI | 0% | 8-10 meses | Alta | Alto |

## 📝 Notas Adicionales

- La app usa Firebase Cloud Messaging para notificaciones push
- Requiere permisos de Internet y almacenamiento externo
- Soporta visualización de PDFs de nóminas
- Orientación fija en portrait
- Usa cleartext traffic (HTTP) - considerar HTTPS para producción

## 👥 Desarrollo

Desarrollado por ITEKNIA - Sistema de gestión de nómina
