# 🧵 Condiciones de Carrera y Sincronización en Java

## 📘 Introducción al Problema

Una **condición de carrera** ocurre cuando varios hilos acceden al mismo recurso compartido (como variables, objetos o buffers) de manera simultánea y **al menos uno de ellos lo modifica**.  
El resultado final depende del orden de ejecución, que suele ser impredecible, y puede generar **inconsistencias o errores difíciles de detectar**.

### Ejemplo:

Si varios usuarios intentan acceder a una sala de estudio con dos lugares disponibles, sin control de concurrencia:

- Hilo A verifica que hay espacio y ocupa un lugar.
- Hilo B hace lo mismo simultáneamente.

Si no hay sincronización, ambos hilos podrían “ocupar” el mismo lugar, lo que sería incorrecto y produciría un comportamiento inesperado.

> Este tipo de problema puede ocurrir con cualquier recurso compartido: **bases de datos, variables compartidas, archivos**, etc.

La **exclusión mutua** es una técnica usada para proteger estas secciones críticas, asegurando que **solo un hilo acceda a la vez**, y así evitar interferencias que dañen la integridad de los datos.

---

## ⚙️ Explicación de Semáforos y Monitores

### 🔐 Semáforos

Los **semáforos** son contadores que regulan el acceso a recursos limitados mediante operaciones atómicas:

- `acquire()` o `wait()` → el hilo toma un permiso; si no hay, se bloquea.
- `release()` o `signal()` → libera un permiso, permitiendo que otro hilo continúe.


#### Tipos:

- **Semáforo binario (Mutex):** acceso exclusivo para un solo hilo.
- **Semáforo de conteo:** permite acceso concurrente limitado.

---

### 📦 Monitores

Los **monitores** son abstracciones de alto nivel que encapsulan datos y sincronización. Solo un hilo puede ejecutar dentro del monitor a la vez.

En Java, se implementan con:

- `synchronized` → define secciones críticas.
- `wait()` → libera el cerrojo y espera.
- `notify()` / `notifyAll()` → reactivan hilos en espera.

> Los **semáforos** requieren control manual.  
> Los **monitores** encapsulan la sincronización, reduciendo errores.

---

## Capturas Monitor Y Semaforo


![Captura Monitor](Monitor.jpg)

![Captura Semaforo](Semaforo.jpg)



## ✅ Conclusiones

La **exclusión mutua** es esencial para mantener la integridad de los datos en sistemas multihilo.  
Mediante el uso de mecanismos como **semáforos** y **monitores**, se pueden evitar condiciones de carrera y asegurar que los recursos compartidos sean accedidos de forma segura y controlada.

### 🔍 Comparación:

- 🔒 **Semáforos:**  
  Permiten limitar la cantidad de hilos que acceden simultáneamente a un recurso. El control es más manual, pero flexible. Son útiles cuando se necesita restringir el acceso a un número específico de hilos (como limitar a 2 usuarios en una sala).

- 📦 **Monitores:**  
  Encapsulan tanto los datos como la sincronización. Facilitan la coordinación entre hilos, reducen errores al abstraer el control de acceso y permiten una programación más segura y estructurada.

### 🧩 Conclusión General

Ambos mecanismos muestran cómo **Java maneja la concurrencia de forma segura y eficiente**, evitando errores difíciles de detectar, como los provocados por condiciones de carrera, y garantizando resultados coherentes y estables en aplicaciones que involucran múltiples hilos de ejecución.

---
## 💻 Código Fuente

### 🧪 Semáforo – `Semaforo.java`

```java
import java.util.concurrent.Semaphore;

class SalaEstudio {
    private final Semaphore sem = new Semaphore(2);

    public void entrar(int id) throws InterruptedException {
        System.out.println("Usuario " + id + " intenta entrar...");
        sem.acquire();
        try {
            System.out.println(">>> Usuario " + id + " está dentro. Slots libres: " + sem.availablePermits());
            Thread.sleep(1800);
        } finally {
            System.out.println("<<< Usuario " + id + " salió.");
            sem.release();
        }
    }
}

class Usuario implements Runnable {
    private final int id;
    private final SalaEstudio sala;

    public Usuario(int id, SalaEstudio sala) {
        this.id = id;
        this.sala = sala;
    }

    @Override
    public void run() {
        try {
            sala.entrar(id);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

public class Semaforo {
    public static void main(String[] args) {
        SalaEstudio sala = new SalaEstudio();
        for (int i = 1; i <= 6; i++) {
            new Thread(new Usuario(i, sala)).start();
        }
    }
}



