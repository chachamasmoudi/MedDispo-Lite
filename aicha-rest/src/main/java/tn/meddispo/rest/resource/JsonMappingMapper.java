package tn.meddispo.rest.resource;

import com.fasterxml.jackson.databind.JsonMappingException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;
import jakarta.annotation.Priority;

/** Transforme un JSON valide mais incompatible avec l'objet attendu en réponse 400 JSON. */
@Provider
@Priority(1)
public class JsonMappingMapper implements ExceptionMapper<JsonMappingException> {
    @Override
    public Response toResponse(JsonMappingException e) {
        String champ = "";
        if (!e.getPath().isEmpty() && e.getPath().get(0).getFieldName() != null) {
            champ = " (champ : " + e.getPath().get(0).getFieldName() + ")";
        }
        return Response.status(400)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("status", 400,
                        "message", "Corps JSON invalide : champ inconnu ou valeur d'un type incorrect" + champ))
                .build();
    }
}