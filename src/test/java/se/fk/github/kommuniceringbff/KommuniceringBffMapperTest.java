package se.fk.github.kommuniceringbff;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import se.fk.rimfrost.framework.regel.oul.jaxrsspec.controllers.generatedsource.model.GetUtokadUppgiftsbeskrivningResponse;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.Beslutsutfall;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.Kommuniceringsutfall;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.Kon;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.PatchKommuniceringsutfallRequest;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.PatchTaskRequest;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.PatchUppgiftskommentarRequest;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.UpdateErsattning;
import se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.GetDataResponse;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class KommuniceringBffMapperTest
{
   private static final UUID HANDLAGGNING_ID = UUID.fromString("3f2b8c1e-6d4a-4b7e-9a0c-1e2d3f4a5b6c");
   private static final UUID ERSATTNING_ID = UUID.fromString("9a8b7c6d-5e4f-4a3b-8c2d-1e0f9a8b7c6d");
   private static final LocalDate FROM = LocalDate.of(2026, 2, 1);
   private static final LocalDate TOM = LocalDate.of(2026, 2, 28);

   private final KommuniceringBffMapper mapper = new KommuniceringBffMapper();

   @Test
   @DisplayName("toGetTaskResponse mappar alla värden från GetDataResponse")
   void toGetTaskResponse_mapsAllValues()
   {
      var response = mapper.toGetTaskResponse(backendData(backendKund(), backendErsattning()));

      var kund = response.getKund();
      var ersattning = response.getErsattningar().getFirst();
      assertAll(
            () -> assertEquals(HANDLAGGNING_ID, response.getHandlaggningId()),
            () -> assertEquals("Anna", kund.getFornamn()),
            () -> assertEquals("Andersson", kund.getEfternamn()),
            () -> assertEquals(Kon.KVINNA, kund.getKon()),
            () -> assertEquals(1, response.getErsattningar().size()),
            () -> assertEquals(ERSATTNING_ID, ersattning.getErsattningId()),
            () -> assertEquals("VAB", ersattning.getErsattningstyp()),
            () -> assertEquals(75, ersattning.getOmfattningProcent()),
            () -> assertEquals(500, ersattning.getBelopp()),
            () -> assertEquals(2000, ersattning.getBerakningsgrund()),
            () -> assertEquals(Beslutsutfall.NEJ, ersattning.getBeslutsutfall()),
            () -> assertEquals("Ej uppfyllt", ersattning.getAvslagsanledning()),
            () -> assertEquals(FROM, ersattning.getFrom()),
            () -> assertEquals(TOM, ersattning.getTom()));
   }

   @ParameterizedTest
   @CsvSource(
   {
         "MAN, MAN", "KVINNA, KVINNA"
   })
   @DisplayName("toGetTaskResponse mappar varje kön")
   void toGetTaskResponse_mapsKon(
         se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Kund.KonEnum backendKon,
         Kon expected)
   {
      var kund = backendKund();
      kund.setKon(backendKon);

      var response = mapper.toGetTaskResponse(backendData(kund, backendErsattning()));

      assertEquals(expected, response.getKund().getKon());
   }

   @ParameterizedTest
   @CsvSource(
   {
         "JA, JA", "NEJ, NEJ", "FU, FU"
   })
   @DisplayName("toGetTaskResponse mappar varje beslutsutfall")
   void toGetTaskResponse_mapsBeslutsutfall(
         se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Beslutsutfall backendBeslutsutfall,
         Beslutsutfall expected)
   {
      var ersattning = backendErsattning();
      ersattning.setBeslutsutfall(backendBeslutsutfall);

      var response = mapper.toGetTaskResponse(backendData(backendKund(), ersattning));

      assertEquals(expected, response.getErsattningar().getFirst().getBeslutsutfall());
   }

   @Test
   @DisplayName("toGetTaskResponse lämnar valfria värden tomma när backend saknar dem")
   void toGetTaskResponse_keepsOptionalValuesNull()
   {
      var kund = backendKund();
      kund.setKon(null);
      var ersattning = backendErsattning();
      ersattning.setBeslutsutfall(null);
      ersattning.setAvslagsanledning(null);

      var response = mapper.toGetTaskResponse(backendData(kund, ersattning));

      assertAll(
            () -> assertNull(response.getKund().getKon()),
            () -> assertNull(response.getErsattningar().getFirst().getBeslutsutfall()),
            () -> assertNull(response.getErsattningar().getFirst().getAvslagsanledning()));
   }

   @Test
   @DisplayName("toGetTaskResponse ger 502 när backend inte skickar data")
   void toGetTaskResponse_throws502_whenDataIsNull()
   {
      var thrown = assertThrows(WebApplicationException.class, () -> mapper.toGetTaskResponse(null));
      assertEquals(502, thrown.getResponse().getStatus());
   }

   @Test
   @DisplayName("toGetTaskResponse ger 502 när backend skickar kund som null")
   void toGetTaskResponse_throws502_whenKundIsNull()
   {
      var data = backendData(null, backendErsattning());

      var thrown = assertThrows(WebApplicationException.class, () -> mapper.toGetTaskResponse(data));
      assertEquals(502, thrown.getResponse().getStatus());
   }

   @Test
   @DisplayName("toGetTaskResponse ger 502 när backend skickar ersättningar som null")
   void toGetTaskResponse_throws502_whenErsattningarIsNull()
   {
      var data = backendData(backendKund(), backendErsattning());
      data.setErsattningar(null);

      var thrown = assertThrows(WebApplicationException.class, () -> mapper.toGetTaskResponse(data));
      assertEquals(502, thrown.getResponse().getStatus());
   }

   @Test
   @DisplayName("toGetTaskResponse ger 502 när backend skickar en ersättning som null")
   void toGetTaskResponse_throws502_whenErsattningIsNull()
   {
      var data = backendData(backendKund(), null);

      var thrown = assertThrows(WebApplicationException.class, () -> mapper.toGetTaskResponse(data));
      assertEquals(502, thrown.getResponse().getStatus());
   }

   @Test
   @DisplayName("toPatchErsattningRequest mappar alla värden från PatchTaskRequest")
   void toPatchErsattningRequest_mapsAllValues()
   {
      var request = mapper.toPatchErsattningRequest(patchTaskRequest(updateErsattning()));

      var ersattning = request.getErsattningar().getFirst();
      assertAll(
            () -> assertEquals("Kunden har kommunicerats", request.getMotivering()),
            () -> assertEquals(1, request.getErsattningar().size()),
            () -> assertEquals(ERSATTNING_ID, ersattning.getErsattningId()),
            () -> assertEquals(50, ersattning.getOmfattningProcent()),
            () -> assertEquals(250, ersattning.getBelopp()),
            () -> assertEquals(2000, ersattning.getBerakningsgrund()),
            () -> assertEquals(
                  se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Beslutsutfall.NEJ,
                  ersattning.getBeslutsutfall()),
            () -> assertEquals("Ej uppfyllt", ersattning.getAvslagsanledning()),
            () -> assertEquals(FROM, ersattning.getFrom()),
            () -> assertEquals(TOM, ersattning.getTom()));
   }

   @ParameterizedTest
   @CsvSource(
   {
         "JA, JA", "NEJ, NEJ", "FU, FU"
   })
   @DisplayName("toPatchErsattningRequest mappar varje beslutsutfall")
   void toPatchErsattningRequest_mapsBeslutsutfall(
         Beslutsutfall beslutsutfall,
         se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Beslutsutfall expected)
   {
      var ersattning = updateErsattning();
      ersattning.setBeslutsutfall(beslutsutfall);

      var request = mapper.toPatchErsattningRequest(patchTaskRequest(ersattning));

      assertEquals(expected, request.getErsattningar().getFirst().getBeslutsutfall());
   }

   @Test
   @DisplayName("toPatchErsattningRequest lämnar valfria värden tomma när frontenden saknar dem")
   void toPatchErsattningRequest_keepsOptionalValuesNull()
   {
      var ersattning = updateErsattning();
      ersattning.setBeslutsutfall(null);
      ersattning.setAvslagsanledning(null);

      var request = mapper.toPatchErsattningRequest(patchTaskRequest(ersattning));

      assertAll(
            () -> assertNull(request.getErsattningar().getFirst().getBeslutsutfall()),
            () -> assertNull(request.getErsattningar().getFirst().getAvslagsanledning()));
   }

   @Test
   @DisplayName("toPatchErsattningRequest ger 400 när frontenden skickar en ersättning som null")
   void toPatchErsattningRequest_throws400_whenErsattningIsNull()
   {
      var request = patchTaskRequest(null);

      assertThrows(BadRequestException.class, () -> mapper.toPatchErsattningRequest(request));
   }

   @ParameterizedTest
   @CsvSource(
   {
         "NEKAT_BESTRIDANDE, NEKAT_BESTRIDANDE",
         "ACCEPTERAT_BESTRIDANDE, ACCEPTERAT_BESTRIDANDE",
         "KUND_ACCEPTERAT, KUND_ACCEPTERAT"
   })
   @DisplayName("toPatchKommuniceringsutfallRequest mappar varje kommuniceringsutfall")
   void toPatchKommuniceringsutfallRequest_mapsUtfall(
         Kommuniceringsutfall utfall,
         se.fk.rimfrost.framework.regel.kommuniceringsutfall.jaxrsspec.controllers.generatedsource.model.Kommuniceringsutfall expected)
   {
      var bffRequest = new PatchKommuniceringsutfallRequest();
      bffRequest.setUtfall(utfall);

      var request = mapper.toPatchKommuniceringsutfallRequest(bffRequest);

      assertEquals(expected, request.getUtfall());
   }

   @Test
   @DisplayName("toPatchUppgiftskommentarRequest mappar kommentaren")
   void toPatchUppgiftskommentarRequest_mapsKommentar()
   {
      var bffRequest = new PatchUppgiftskommentarRequest();
      bffRequest.setKommentar("Kunden har ringt");

      var request = mapper.toPatchUppgiftskommentarRequest(bffRequest);

      assertEquals("Kunden har ringt", request.getKommentar());
   }

   @Test
   @DisplayName("toGetUppgiftsbeskrivningResponse mappar beskrivningen")
   void toGetUppgiftsbeskrivningResponse_mapsBeskrivning()
   {
      var backendResponse = new GetUtokadUppgiftsbeskrivningResponse();
      backendResponse.setBeskrivning("Hantera kommunicering från kund");

      var response = mapper.toGetUppgiftsbeskrivningResponse(backendResponse);

      assertEquals("Hantera kommunicering från kund", response.getBeskrivning());
   }

   @Test
   @DisplayName("toGetUppgiftsbeskrivningResponse ger 502 när backend inte skickar något svar")
   void toGetUppgiftsbeskrivningResponse_throws502_whenResponseIsNull()
   {
      var thrown = assertThrows(WebApplicationException.class, () -> mapper.toGetUppgiftsbeskrivningResponse(null));
      assertEquals(502, thrown.getResponse().getStatus());
   }

   private static GetDataResponse backendData(
         se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Kund kund,
         se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Ersattning ersattning)
   {
      var ersattningar = new ArrayList<se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Ersattning>();
      ersattningar.add(ersattning);
      var data = new GetDataResponse();
      data.setHandlaggningId(HANDLAGGNING_ID);
      data.setKund(kund);
      data.setErsattningar(ersattningar);
      return data;
   }

   private static se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Kund backendKund()
   {
      var kund = new se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Kund();
      kund.setFornamn("Anna");
      kund.setEfternamn("Andersson");
      kund.setKon(se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Kund.KonEnum.KVINNA);
      return kund;
   }

   private static se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Ersattning backendErsattning()
   {
      var ersattning = new se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Ersattning();
      ersattning.setErsattningId(ERSATTNING_ID);
      ersattning.setErsattningstyp("VAB");
      ersattning.setOmfattningProcent(75);
      ersattning.setBelopp(500);
      ersattning.setBerakningsgrund(2000);
      ersattning
            .setBeslutsutfall(se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Beslutsutfall.NEJ);
      ersattning.setAvslagsanledning("Ej uppfyllt");
      ersattning.setFrom(FROM);
      ersattning.setTom(TOM);
      return ersattning;
   }

   private static UpdateErsattning updateErsattning()
   {
      var ersattning = new UpdateErsattning();
      ersattning.setErsattningId(ERSATTNING_ID);
      ersattning.setOmfattningProcent(50);
      ersattning.setBelopp(250);
      ersattning.setBerakningsgrund(2000);
      ersattning.setBeslutsutfall(Beslutsutfall.NEJ);
      ersattning.setAvslagsanledning("Ej uppfyllt");
      ersattning.setFrom(FROM);
      ersattning.setTom(TOM);
      return ersattning;
   }

   private static PatchTaskRequest patchTaskRequest(UpdateErsattning ersattning)
   {
      var ersattningar = new ArrayList<UpdateErsattning>();
      ersattningar.add(ersattning);
      var request = new PatchTaskRequest();
      request.setMotivering("Kunden har kommunicerats");
      request.setErsattningar(ersattningar);
      return request;
   }
}
