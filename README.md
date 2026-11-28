# Fitness App · Pesas, Bici y Comida

App de Android para llevar en el móvil el entreno de fuerza en casa, la bici, la comida y el sueño.

- **Hoy:** resumen del día y de la semana (sueño, fuerza, bici, comida, pasos, creatina y peso).
- **Fuerza:** un ejercicio cada vez, estiramientos antes de empezar, hora de inicio y fin, descanso entre series, progresión según tu material y valoración de las zonas que trabajas.
- **Cardio:** salidas en bici (también leyendo la captura de Strava o Huawei Salud) y pasos diarios.
- **Comidas:** despensa, platos, previsualizar antes de apuntar, alimentos por unidades, objetivos de calorías y nutrientes con su explicación, y lectura de etiquetas con la cámara.
- **Sueño:** noches, fases, qué te afecta (detectado a partir de lo que comes y entrenas) y recomendaciones.

Todo se guarda en el móvil. La lectura de etiquetas y capturas la hace el lector de texto de Google que va dentro de la app: funciona sin internet y las fotos no salen del teléfono.

## Actualizaciones

Cada versión nueva aparece en **Releases** con su lista de cambios (también en [CHANGELOG.md](CHANGELOG.md)). La app avisa cuando hay una versión nueva y se instala encima conservando los datos.

## Estructura

- `src/app.html`: la app (HTML, CSS y JavaScript en un solo archivo).
- `scripts/build-web.py`: genera `www/` a partir de `src/` (versión, historial y fuentes).
- `scripts/make-icon.py`: genera el icono y la pantalla de inicio.
- `android/`: proyecto Android (Capacitor), con el lector de texto (`TextReaderPlugin`) y el actualizador (`UpdatePlugin`).
- `.github/workflows/build-apk.yml`: compila y firma el APK en cada cambio y lo publica en Releases.

## Licencia

© 2026 avillar25. **Todos los derechos reservados.** El código está a la vista, pero no se permite copiarlo, redistribuirlo, publicarlo en tiendas ni venderlo sin permiso. Ver [LICENSE](LICENSE).
