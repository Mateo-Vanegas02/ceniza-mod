# Ceniza

Mod de Minecraft para **Fabric 1.21.1** (Java 21).

Apocalipsis zombi: el Moho Ceniza ha infectado a los muertos. El mod añade armas por piezas, munición, mesas de armero y zombis nuevos.

## Requisitos

- Minecraft Java Edition 1.21.1
- [Fabric Loader](https://fabricmc.net/use/) 0.20.1 o superior
- [Fabric API](https://modrinth.com/mod/fabric-api) para 1.21.1
- Java 21 (JDK 21 para compilar)

## Compilar

```bash
./gradlew build        # Linux / macOS
gradlew.bat build      # Windows
```

El `.jar` del mod queda en `build/libs/`. Cópialo a la carpeta `mods` de tu instalación de Minecraft con Fabric.

## Probar en desarrollo

```bash
gradlew.bat runClient
```

Abre Minecraft con el mod cargado, usando la carpeta `run/` como instalación de pruebas.

## Estructura

- `src/main/` – lógica común (bloques, objetos, entidades, datos).
- `src/client/` – código solo de cliente (renderizado, modelos).
- `tools/` – scripts de Python que generan modelos, sonidos y textos.

## Licencia

CC0 1.0 Universal. Mira el archivo [LICENSE](LICENSE).
