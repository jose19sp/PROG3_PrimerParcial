import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Scanner;


public class SistemaHotel {
    private static final ArrayList<Huesped> listaHuespedes = new ArrayList<>();
    private static final String ARCHIVO = "datos_hotel.txt";

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            cargarDatosTxt(); 
            int opcion = 0;

            do {
                System.out.println("\n  Menu Hotel");
                System.out.println("1. Registrar Huésped");
                System.out.println("2. Buscar Huéspedes");
                System.out.println("3. Buscar Huésped por ID");
                System.out.println("4. Registrar Habitación");
                

                try {
                    opcion = sc.nextInt();
                    sc.nextLine(); // Limpiar enter

                    switch (opcion) {
                        case 1 -> {
                            System.out.print("ID: "); String id = sc.nextLine();
                            System.out.print("Nombre: "); String nom = sc.nextLine();
                            
                           
                            for (Huesped h : listaHuespedes) {
                                if (h.getId().equals(id)) throw new HotelException("El ID ya existe.");
                            }
                            listaHuespedes.add(new Huesped(id, nom));
                            System.out.println("Huésped registrado.");
                        }

                        case 2 -> {
                            for (Huesped h : listaHuespedes) System.out.println(h);
                        }

                        case 3 -> {
                            System.out.print("ID a buscar: "); String idB = sc.nextLine();
                            Huesped encontrado = buscarHuesped(idB);
                            System.out.println(encontrado);
                        }

                        case 4 -> {
                            System.out.print("Número: "); 
                            System.out.print("Precio por noche: "); double pre = sc.nextDouble();
                            
                            
                            if (pre < 0) throw new HotelException("El precio no puede ser negativo.");
                          
                            System.out.println("Habitación registrada.");
                        }

                    }
                } catch (HotelException e) {
                    System.out.println("Error: " + e.getMessage());
                } catch (Exception e) {
                    System.out.println("Error de entrada de datos.");
                    sc.nextLine(); 
                }
            } while (opcion != 8);
            sc.close();
        }
    }


    public static String getArchivo() {
        return ARCHIVO;
    }


    private static Huesped buscarHuesped(String id) throws HotelException {
        for (Huesped h : listaHuespedes) {
            if (h.getId().equals(id)) return h;
        }
        throw new HotelException("Huésped no encontrado.");
    }


    private static void cargarDatosTxt() {
        File f = new File(ARCHIVO);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linea;
            String seccion = "";
            while ((linea = br.readLine()) != null) {
                if (linea.startsWith("---")) {
                    seccion = linea;
                    continue;
                }
                String[] datos = linea.split(",");
                if (seccion.equals("---HUESPEDES---")) {
                    listaHuespedes.add(new Huesped(datos[0], datos[1]));
                } else if (seccion.equals("---HABITACIONES---")) {
                    Habitacion h = new Habitacion(Integer.parseInt(datos[0]), Double.parseDouble(datos[1]));
                    h.setDisponible(Boolean.parseBoolean(datos[2]));
                
                }
            }
        } catch (Exception e) {
            System.out.println("Iniciando sin datos previos.");
        }
    }


    @Override
    public String toString() {
        return "SistemaHotel []";
    }
}


class HotelException extends Exception {
    public HotelException(String mensaje) {
        super(mensaje);
    }
}

class Huesped {
    private final String id;
    private final String nombre;

    public Huesped(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }
    public String getId() { return id; }
    public String getNombre() { return nombre; }
    
    @Override
    public String toString() { return "ID: " + id + " | Nombre: " + nombre; }
}

class Habitacion {
    private final int numero;
    private final double precio;
    private boolean disponible;

    public Habitacion(int numero, double precio) {
        this.numero = numero;
        this.precio = precio;
        this.disponible = true;
    }
    public int getNumero() { return numero; }
    public double getPrecio() { return precio; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    
    @Override
    public String toString() { 
        return "Habitación #" + numero + " | Precio: $" + precio + " | " + (disponible ? "Disponible" : "Ocupada"); 
    }
}

class Reserva {
    private final Huesped huesped;
    private final Habitacion habitacion;
    private final int noches;

    public Reserva(Huesped huesped, Habitacion habitacion, int noches) {
        this.huesped = huesped;
        this.habitacion = habitacion;
        this.noches = noches;
        this.habitacion.setDisponible(false); 
    }
    public Huesped getHuesped() { return huesped; }
    public double getCostoTotal() { return habitacion.getPrecio() * noches; }

    @Override
    public String toString() {
        return "Cliente: " + huesped.getNombre() + " | Habitación #" + habitacion.getNumero() + " | Noches: " + noches + " | Total: $" + getCostoTotal();
    }
}
    