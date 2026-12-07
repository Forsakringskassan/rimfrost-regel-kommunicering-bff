package se.fk.github.kommuniceringbff;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import se.fk.github.kommuniceringbff.integration.InformationsaccessPublisher;
import se.fk.github.kommuniceringbff.integration.KommuniceringClient;
import se.fk.github.kommuniceringbff.model.BackendGetResponse;
import se.fk.rimfrost.framework.bff.logging.LogContext;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.KommuniceringBffControllerApi;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.GetTaskResponse;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.GetUppgiftsbeskrivningResponse;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.PatchKommuniceringsutfallRequest;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.PatchTaskRequest;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.PatchUppgiftskommentarRequest;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class KommuniceringBffController implements KommuniceringBffControllerApi
{
   private static final Logger LOGGER = LoggerFactory.getLogger(KommuniceringBffController.class);

   @RestClient
   KommuniceringClient backendClient;

   @Inject
   InformationsaccessPublisher informationsaccessPublisher;

   @Inject
   KommuniceringBffMapper mapper;

   @GET
   @Path("/health")
   public Response health()
   {
      return Response.ok(Map.of("status", "ok", "timestamp", Instant.now().toString())).build();
   }

   @GET
   @Path("/task/{handlaggningId}")
   public GetTaskResponse getTask(
         @PathParam("handlaggningId") UUID handlaggningId)
   {
      LOGGER.debug("GET /api/task/{}", handlaggningId);
      return withLogContext(handlaggningId.toString(), () -> {
         BackendGetResponse backendResponse = backendClient.getData(handlaggningId);

         if (backendResponse == null)
         {
            throw new WebApplicationException("Backend returned invalid response", 502);
         }

         var response = mapper.toGetTaskResponse(backendResponse.data());
         informationsaccessPublisher.publish(handlaggningId.toString(), backendResponse);
         return response;
      });
   }

   @PATCH
   @Path("/task/{handlaggningId}")
   public void patchTask(
         @PathParam("handlaggningId") UUID handlaggningId,
         @Valid @NotNull PatchTaskRequest body)
   {
      LOGGER.debug("PATCH /api/task/{}", handlaggningId);
      withLogContext(handlaggningId.toString(),
            () -> backendClient.patchErsattningar(handlaggningId, mapper.toPatchErsattningRequest(body)));
   }

   @PATCH
   @Path("/task/{handlaggningId}/kommuniceringsutfall")
   public void patchKommuniceringsutfall(
         @PathParam("handlaggningId") UUID handlaggningId,
         @Valid @NotNull PatchKommuniceringsutfallRequest body)
   {
      LOGGER.debug("PATCH /api/task/{}/kommuniceringsutfall", handlaggningId);
      withLogContext(handlaggningId.toString(),
            () -> backendClient.patchKommuniceringsutfall(handlaggningId, mapper.toPatchKommuniceringsutfallRequest(body)));
   }

   @PATCH
   @Path("/task/{handlaggningId}/uppgiftskommentar")
   public void patchUppgiftskommentar(
         @PathParam("handlaggningId") UUID handlaggningId,
         @Valid @NotNull PatchUppgiftskommentarRequest body)
   {
      LOGGER.debug("PATCH /api/task/{}/uppgiftskommentar", handlaggningId);
      withLogContext(handlaggningId.toString(),
            () -> backendClient.patchUppgiftskommentar(handlaggningId, mapper.toPatchUppgiftskommentarRequest(body)));
   }

   @POST
   @Path("/task/{handlaggningId}/done")
   // No body, so a client sends no Content-Type; the class-level JSON @Consumes would answer 415
   @Consumes(MediaType.WILDCARD)
   public void taskDone(
         @PathParam("handlaggningId") UUID handlaggningId)
   {
      LOGGER.debug("POST /api/task/{}/done", handlaggningId);
      withLogContext(handlaggningId.toString(), () -> backendClient.done(handlaggningId));
   }

   @GET
   @Path("/uppgiftsbeskrivning")
   public GetUppgiftsbeskrivningResponse getUppgiftsbeskrivning()
   {
      LOGGER.debug("GET /api/uppgiftsbeskrivning");
      return mapper.toGetUppgiftsbeskrivningResponse(backendClient.getUppgiftsbeskrivning());
   }

   // Exceptions are left to propagate to the framework's GlobalExceptionMapper; this only
   // scopes the handlaggningId MDC key for the duration of the call.
   private <T> T withLogContext(String handlaggningId, Supplier<T> action)
   {
      try (LogContext ignored = LogContext.put("handlaggningId", handlaggningId))
      {
         return action.get();
      }
   }

   private void withLogContext(String handlaggningId, Runnable action)
   {
      try (LogContext ignored = LogContext.put("handlaggningId", handlaggningId))
      {
         action.run();
      }
   }
}
