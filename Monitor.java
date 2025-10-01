import java.util.LinkedList;
import java.util.Queue;

class BufferMonitor {
    private final Queue<Integer> buffer = new LinkedList<>();
    private final int capacidad;

    public BufferMonitor(int capacidad) {
        this.capacidad = capacidad;
    }

    public synchronized void agregar(int item) throws InterruptedException {
        while (buffer.size() == capacidad) {
            System.out.println("Buffer lleno. Productor esperando...");
            wait();
        }
        buffer.add(item);
        System.out.println("Producto agregado: " + item + " [Tamaño buffer: " + buffer.size() + "]");
        notifyAll();
    }

    public synchronized int eliminar() throws InterruptedException {
        while (buffer.isEmpty()) {
            System.out.println("Buffer vacío. Consumidor esperando...");
            wait();
        }
        int item = buffer.poll();
        System.out.println("Producto consumido: " + item + " [Tamaño buffer: " + buffer.size() + "]");
        notifyAll();
        return item;
    }
}

class Productor implements Runnable {
    private final BufferMonitor buffer;
    public Productor(BufferMonitor buffer) { this.buffer = buffer; }

    @Override
    public void run() {
        try {
            for (int i = 0; i < 12; i++) { // produce 12 elementos
                buffer.agregar(i);
                Thread.sleep(150);
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}

class Consumidor implements Runnable {
    private final BufferMonitor buffer;
    public Consumidor(BufferMonitor buffer) { this.buffer = buffer; }

    @Override
    public void run() {
        try {
            for (int i = 0; i < 12; i++) { // consume 12 elementos
                buffer.eliminar();
                Thread.sleep(200);
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}

public class Monitor {
    public static void main(String[] args) {
        BufferMonitor buffer = new BufferMonitor(4); // buffer de tamaño 4
        new Thread(new Productor(buffer)).start();
        new Thread(new Consumidor(buffer)).start();
    }
}
