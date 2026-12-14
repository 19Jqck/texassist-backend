package pe.textil.texassist.nlp;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import pe.textil.texassist.config.AppProperties;

import java.util.List;

/**
 * Cliente del servicio Python. Solo el backend lo llama (Angular nunca lo toca)
 * y cada llamada lleva una clave interna en el header X-Internal-Key.
 */
@Component
public class NlpClient {

    private final RestClient client;

    public NlpClient(AppProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(props.nlp().timeoutMs());
        factory.setReadTimeout(props.nlp().timeoutMs());
        this.client = RestClient.builder()
                .baseUrl(props.nlp().url())
                .requestFactory(factory)
                .defaultHeader("X-Internal-Key", props.nlp().apiKey())
                .build();
    }

    public NlpModels.Analisis analizar(NlpModels.AnalisisRequest req) {
        return client.post().uri("/v1/analizar").contentType(MediaType.APPLICATION_JSON)
                .body(req).retrieve().body(NlpModels.Analisis.class);
    }

    public List<NlpModels.RiesgoResultado> riesgo(NlpModels.RiesgoRequest req) {
        return client.post().uri("/v1/riesgo").contentType(MediaType.APPLICATION_JSON)
                .body(req).retrieve().body(new ParameterizedTypeReference<>() {});
    }

    public boolean disponible() {
        try {
            client.get().uri("/health").retrieve().toBodilessEntity();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
