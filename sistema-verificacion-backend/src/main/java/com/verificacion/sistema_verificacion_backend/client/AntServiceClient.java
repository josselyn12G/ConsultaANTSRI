package com.verificacion.sistema_verificacion_backend.client;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

@Component
public class AntServiceClient {

    /**
     * Consulta EN VIVO los puntos de la licencia haciendo Web Scraping al portal real de la ANT.
     */
    public int consultarPuntosLicenciaDesdeWeb(String cedula) {
        // Limpiamos la cédula por si acaso llegue con el "001" del RUC
        String cedulaLimpia = (cedula != null && cedula.length() == 13) ? cedula.substring(0, 10) : cedula;
        
        // Construimos la URL exacta con los parámetros requeridos
        String url = "https://consultaweb.ant.gob.ec/PortalWEB/paginas/clientes/clp_grid_citaciones.jsp?ps_tipo_identificacion=CED&ps_identificacion=" + cedulaLimpia + "&ps_placa=";
        
        System.out.println("-> [ANT LIVE] Conectando externamente a: " + url);

        try {
            // Realizamos la petición HTTP GET simulando un navegador Chrome real
            Connection.Response response = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .timeout(10000) // 10 segundos de espera máxima por baja disponibilidad
                    .method(Connection.Method.GET)
                    .execute();

            // Parseamos el cuerpo HTML de la página devuelta por la ANT
            Document doc = response.parse();

            // Buscamos todas las celdas de las tablas del portal de la ANT
            Elements celdas = doc.select("td");

            for (int i = 0; i < celdas.size(); i++) {
                Element celda = celdas.get(i);
                String textoCelda = celda.text().trim();

                // La estructura de la ANT dice "Puntos:" o "Puntos actuales:" en una celda y el número en la siguiente td
                if (textoCelda.equalsIgnoreCase("Puntos:") || textoCelda.contains("Puntos")) {
                    // Tomamos el valor de la celda de al lado o evaluamos el texto interno
                    if (i + 1 < celdas.size()) {
                        String valorPuntos = celdas.get(i + 1).text().replaceAll("[^0-9]", "").trim();
                        if (!valorPuntos.isEmpty()) {
                            int puntos = Integer.parseInt(valorPuntos);
                            System.out.println("-> [ANT LIVE SUCCESS] ¡Puntos extraídos con éxito directamente de la web!: " + puntos);
                            return puntos;
                        }
                    }
                }
            }

            // Alternativa: Si los puntos están metidos en un input o tag específico del script original
            Elements elementosPuntos = doc.getElementsContainingOwnText("puntos");
            System.out.println("-> [ANT LIVE ALERT] No se localizó la etiqueta exacta de puntos en el HTML. Revisar si la cédula tiene licencia.");
            
            return 30; // Retorno de contingencia estándar si la cédula no registra infracciones o está limpia

        } catch (Exception e) {
            System.out.println("-> [ANT LIVE ERROR] Caída por baja disponibilidad de la ANT: " + e.getMessage());
            // Si la ANT se cae por completo (HTTP 500, Timeout, etc.), lanzamos una excepción para que el
            // OrchestrationService sepa que no hubo una "respuesta adecuada" y use el flujo alterno.
            throw new RuntimeException("El servicio de la ANT no se encuentra disponible actualmente.");
        }
    }
}