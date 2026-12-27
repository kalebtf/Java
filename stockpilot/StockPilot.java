import java.nio.file.*;
import java.util.*;

public class StockPilot {
    // Paso 1. Tenemos piezas en almacén y otras que ya vienen en camino.
    record Producto(String sku, int stock, int enCamino, int minimo, int objetivo) {
        Producto {
            if (sku.isBlank() || stock < 0 || enCamino < 0 || minimo < 0 || objetivo < minimo)
                throw new IllegalArgumentException("Datos inválidos para " + sku);
        }

        // El mínimo activa la compra. El objetivo determina la cantidad.
        int sugerir() {
            if (stock >= minimo) return 0;
            return Math.max(0, objetivo - stock - enCamino);
        }

        String explicar() {
            if (stock >= minimo) return "stock suficiente";
            if (sugerir() == 0) return "pedido en camino cubre el objetivo";
            return objetivo + " - " + stock + " - " + enCamino + " = " + sugerir();
        }
    }

    // Formato didáctico, sin comillas ni comas internas. No es un lector CSV general.
    static List<Producto> leer(List<String> lineas) {
        var lista = new ArrayList<Producto>();
        var vistos = new HashSet<String>();
        if (lineas.isEmpty() || !lineas.get(0).equals("sku,stock,enCamino,minimo,objetivo"))
            throw new IllegalArgumentException("Encabezado incorrecto");
        for (int i=1; i<lineas.size(); i++) {
            String[] c = lineas.get(i).split(",", -1);
            if (c.length != 5) throw new IllegalArgumentException("Fila " + (i+1));
            String sku = c[0].strip().toUpperCase(Locale.ROOT);
            if (!vistos.add(sku)) throw new IllegalArgumentException("SKU duplicado " + sku);
            lista.add(new Producto(sku,Integer.parseInt(c[1]),Integer.parseInt(c[2]),
                    Integer.parseInt(c[3]),Integer.parseInt(c[4])));
        }
        return lista;
    }
    static void prueba(String nombre, Object real, Object esperado) {
        if (!Objects.equals(real, esperado)) throw new AssertionError(nombre + " esperado " + esperado + " obtenido " + real);
        System.out.println("OK " + nombre);
    }
    static void rechazar(String caso, Runnable accion) {
        try { accion.run(); } catch (IllegalArgumentException e) {
            System.out.println("OK " + caso);
            return;
        }
        throw new AssertionError(caso);
    }
    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("--test")) {
            prueba("gel",new Producto("G",8,2,10,30).sugerir(),20);
            prueba("limite",new Producto("G",10,0,10,30).sugerir(),0);
            prueba("suficiente",new Producto("G",12,0,10,30).sugerir(),0);
            prueba("transito",new Producto("C",6,24,10,30).sugerir(),0);
            prueba("exceso",new Producto("C",6,27,10,30).sugerir(),0);
            rechazar("negativo",()->new Producto("G",-1,2,10,30));
            rechazar("objetivo",()->new Producto("G",1,2,10,9));
            var h="sku,stock,enCamino,minimo,objetivo";
            rechazar("duplicado",()->leer(List.of(h,"G,1,2,10,30"," g ,8,1,10,30")));
            rechazar("mal formato",()->leer(List.of(h,"G,1")));
            prueba("lectura",leer(List.of(h,"G,8,2,10,30")).size(),1);
            prueba("sin stock", new Producto("G",0,0,10,30).sugerir(),30);
            rechazar("sku vacio", () -> leer(List.of(h,"  ,1,2,10,30")));
            prueba("detalle gel", new Producto("G",8,2,10,30).explicar(),"30 - 8 - 2 = 20");
            prueba("detalle limite", new Producto("J",10,0,10,30).explicar(),"stock suficiente");
            prueba("detalle transito", new Producto("C",6,24,10,30).explicar(),"pedido en camino cubre el objetivo");
            return;
        }
        boolean detalle = args.length > 0 && args[0].equals("--explicar");
        int pos = detalle ? 1 : 0;
        if (args.length > pos + 1)
            throw new IllegalArgumentException("Uso: java StockPilot.java [--explicar] [archivo.csv]");
        Path archivo = Path.of(args.length > pos ? args[pos] : "productos.csv");
        for (var p : leer(Files.readAllLines(archivo))) {
            String motivo = detalle ? " | " + p.explicar() : "";
            System.out.printf("%s -> %d%s%n", p.sku(), p.sugerir(), motivo);
        }
    }
}
