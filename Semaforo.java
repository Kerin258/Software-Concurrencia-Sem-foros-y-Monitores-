import java.util.concurrent.Semaphore;

class ImpresoraCompartida {
    private final Semaphore sem = new Semaphore(2); // 2 usuarios a la vez

    public void imprimir(int usuarioId) throws InterruptedException {
        System.out.println("Usuario " + usuarioId + " intenta usar la impresora...");
        sem.acquire();
        try {
            System.out.println(">>> Usuario " + usuarioId + " está imprimiendo. Slots libres: " + sem.availablePermits());
            Thread.sleep(1800); // simulamos impresión
        } finally {
            System.out.println("<<< Usuario " + usuarioId + " terminó de imprimir.");
            sem.release();
        }
    }
}

class UsuarioImpresora implements Runnable {
    private final int id;
    private final ImpresoraCompartida impresora;

    public UsuarioImpresora(int id, ImpresoraCompartida impresora) {
        this.id = id;
        this.impresora = impresora;
    }

    @Override
    public void run() {
        try {
            impresora.imprimir(id);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

public class Semaforo {
    public static void main(String[] args) {
        ImpresoraCompartida impresora = new ImpresoraCompartida();
        
        for (int i = 1; i <= 6; i++) { // 6 usuarios
            new Thread(new UsuarioImpresora(i, impresora)).start();
        }
    }
}
