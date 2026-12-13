# Pruebas unitarias

Documento de referencia para instalar las herramientas y ejecutar las pruebas del backend y frontend.

## Requisitos

- Linux Mint
- Java 21
- Maven
- Docker opcional

## 1. Instalar Java y Maven en Linux Mint

Desde una terminal:

```bash
sudo apt update
sudo apt install openjdk-21-jdk maven
```

Verificar la instalación:

```bash
java -version
mvn -version
```

## 2. Entrar al proyecto

```bash
cd ~/Desktop/catastro-equipos
cd backend
```

Si la ubicación del proyecto es distinta, reemplaza `~/Desktop/catastro-equipos` por la ruta real.

## 3. Ejecutar todas las pruebas

```bash
mvn test
```

Este comando:

1. Compila el código principal.
2. Compila las pruebas.
3. Ejecuta todas las pruebas encontradas bajo `src/test/java`.

## 4. Limpiar el proyecto y ejecutar todas las pruebas

```bash
mvn clean test
```

`clean` elimina archivos generados anteriormente de `target` y vuelve a ejecutar las pruebas desde cero.

## 5. Ejecutar una clase de pruebas

```bash
mvn -Dtest=OrdenTrabajoServiceTest test
```

## 6. Ejecutar varios métodos de una clase

```bash
mvn -Dtest=OrdenTrabajoServiceTest#crearOrden_CorrectivaConTecnico_Exito+crearOrden_PreventivaSinTecnico_Exito test
```

## 7. Ejecutar un método específico

```bash
mvn -Dtest=OrdenTrabajoServiceTest#actualizarEstado_PendienteAEnProceso_Exito test
```

## 8. Ejecutar pruebas de un paquete

Ejemplo para todas las pruebas ubicadas bajo el paquete `cl.mantenimiento.catastro.service`:

```bash
mvn -Dtest='cl.mantenimiento.catastro.service.*Test' test
```

## 9. Ver resultados

Los archivos con los resultados se generan en:

```text
backend/target/surefire-reports/
```

Listar los informes:

```bash
ls target/surefire-reports
```

Leer el resultado de una clase:

```bash
cat target/surefire-reports/cl.mantenimiento.catastro.service.OrdenTrabajoServiceTest.txt
```

## 10. Compilar sin ejecutar pruebas

```bash
mvn -DskipTests compile
```

Para crear el paquete sin ejecutar pruebas:

```bash
mvn -DskipTests package
```

## 11. Ejecutar con Docker

Desde la raíz del proyecto:

```bash
cd ~/Desktop/catastro-equipos
docker run --rm -v "$PWD/backend":/app -w /app maven:3.9-eclipse-temurin-21 mvn test
```

Para limpiar y ejecutar desde cero:

```bash
cd ~/Desktop/catastro-equipos
docker run --rm -v "$PWD/backend":/app -w /app maven:3.9-eclipse-temurin-21 mvn clean test
```

## Pruebas del frontend

### Entrar al frontend

```bash
cd ~/Desktop/catastro-equipos/frontend
```

### Ejecutar todas las pruebas frontend

```bash
npm test
```

### Ejecutar las pruebas en modo observación

```bash
npm run test:watch
```

Vitest vuelve a ejecutar las pruebas automáticamente cuando se modifica un archivo.

### Generar reporte de cobertura

```bash
npm run test:coverage
```

El reporte HTML se genera en:

```text
frontend/coverage/
```

Puedes abrirlo desde una terminal:

```bash
xdg-open coverage/index.html
```

### Ejecutar un archivo específico

Ejemplo para las pruebas de la página de login:

```bash
npm test -- src/login/LoginPage.test.tsx
```

Ejemplo para las pruebas de permisos:

```bash
npm test -- src/auth/auth.test.ts
```

Ejemplo para las pruebas de la API:

```bash
npm test -- src/api.test.ts
```

### Ubicación de las pruebas frontend

Las pruebas pueden colocarse junto al código probado:

```text
frontend/src/login/LoginPage.test.tsx
frontend/src/auth/auth.test.ts
frontend/src/api.test.ts
frontend/src/test/setup.ts
```

Los archivos de pruebas utilizan los sufijos:

```text
.test.ts
.test.tsx
.spec.ts
.spec.tsx
```

### Herramientas utilizadas

- Vitest: ejecutor y framework de pruebas.
- jsdom: entorno DOM para simular el navegador.
- React Testing Library: renderizado e interacción con componentes React.
- jest-dom: comprobaciones adicionales como `toBeInTheDocument`.
- User Event: simulación de escritura y clics.

## Solución rápida de errores

Si Maven no está disponible:

```bash
sudo apt update
sudo apt install maven
```

Si Java no está disponible o no usa Java 21:

```bash
sudo apt install openjdk-21-jdk
sudo update-alternatives --config java
java -version
```

Para limpiar una compilación anterior:

```bash
mvn clean test
```
