package tn.meddispo.rest.resource;

import com.fasterxml.jackson.core.JsonParseException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;
import jakarta.annotation.Priority;

@Priority(1)
/** Transforme un JSON mal formé en réponse 400 au format JSON habituel. */
@Provider
public class JsonSyntaxeMapper implements ExceptionMapper<JsonParseException> {
    @Override
    public Response toResponse(JsonParseException e) {
        return Response.status(400)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("status", 400,
                        "message", "Corps JSON invalide : syntaxe incorrecte"))
                .build();
    }
}