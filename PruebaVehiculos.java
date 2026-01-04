package servicios;

import java.util.concurrent.Semaphore;

public class PruebaVehiculos {

    // Semáforo con 4 permisos, uno por cada coche
    private static final Semaphore semaforo = new Semaphore(4, true);

    // Vehículos disponibles
    private static final boolean[] vehiculos = { true, true, true, true };

    //Creamos el array de nombres de clientes
    public static void main(String[] args) {
    	String[] nombres = {
            "Ana", "Carlos", "María", "Juan", "Lucía",
            "Pedro", "Sofía", "Miguel", "Valentina"
        };

    	//Arrancamos un hilo por cada nombre del array
        for (String nombre : nombres) {
            new Thread(new Cliente(nombre)).start();
        }
    }

    // Definición de la clase cliente
    static class Cliente implements Runnable {

        private String nombre;

        public Cliente(String nombre) {
            this.nombre = nombre;
        }

        //Solicita acceso mediante el semáforo
        @Override
        public void run() {
            int numeroVehiculo = -1;

            try {
                semaforo.acquire();
                
            //Asigna un vehículo disponible
                synchronized (vehiculos) {
                    for (int i = 0; i < vehiculos.length; i++) {
                        if (vehiculos[i]) {
                            vehiculos[i] = false;
                            numeroVehiculo = i + 1;
                            break;
                        }
                    }
                }

                //Imprime por consola nombre y número de vehículo de cada prueba en curso
                System.out.println(
                    nombre + " probando vehículo " + numeroVehiculo
                );

                // Simula la prueba del vehículo
                Thread.sleep(3000);

                //Imprime por consola nombre y número de vehículo de cada prueba terminada
                System.out.println(
                    nombre + " terminó de probar el vehículo " + numeroVehiculo
                );

                //Maneja la interrupción del hilo y la restablece
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();

                //Devuelve el vehículo
            } finally {
                if (numeroVehiculo != -1) {
                    synchronized (vehiculos) {
                        vehiculos[numeroVehiculo - 1] = true;
                    }
                    semaforo.release();
                }
            }
        }
    }
}
