package pe.apteka.servicio;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;

@Component
public class CatalogoInicializador implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    public CatalogoInicializador(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    @Transactional
    public void run(ApplicationArguments argumentos) throws Exception {
        var importadas = new HashSet<>(jdbc.queryForList(
                "SELECT ficha_web FROM producto WHERE ficha_web IS NOT NULL", String.class));
        var indice = new ClassPathResource("catalogo/productos.tsv");
        try (var lector = new BufferedReader(new InputStreamReader(indice.getInputStream(), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                String[] ficha = linea.split("\\t");
                if (importadas.contains(ficha[4])) continue;
                String codigo = "APW-" + ficha[0];
                while (Boolean.TRUE.equals(jdbc.queryForObject(
                        "SELECT EXISTS (SELECT 1 FROM producto WHERE upper(codigo) = ?)", Boolean.class, codigo))) {
                    codigo += "W";
                }
                try (var foto = new ClassPathResource("catalogo/" + ficha[3]).getInputStream()) {
                    jdbc.update("""
                            INSERT INTO producto(codigo, categoria, nombre, imagen, tipo_imagen, ficha_web)
                            VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT (ficha_web) DO NOTHING
                            """, codigo, ficha[1], ficha[2], foto.readAllBytes(),
                            ficha[3].endsWith(".png") ? "image/png" : "image/jpeg", ficha[4]);
                }
            }
        }
    }
}
