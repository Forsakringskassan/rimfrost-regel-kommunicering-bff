package se.fk.github.kommuniceringbff;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import se.fk.rimfrost.framework.regel.oul.jaxrsspec.controllers.generatedsource.model.GetUtokadUppgiftsbeskrivningResponse;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.Beslutsutfall;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.Ersattning;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.GetTaskResponse;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.GetUppgiftsbeskrivningResponse;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.Kommuniceringsutfall;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.Kon;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.Kund;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.PatchKommuniceringsutfallRequest;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.PatchTaskRequest;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.PatchUppgiftskommentarRequest;
import se.fk.rimfrost.regel.kommunicering.bff.jaxrsspec.controllers.generatedsource.model.UpdateErsattning;
import se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.GetDataResponse;
import se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.PatchErsattningRequest;

@ApplicationScoped
public class KommuniceringBffMapper
{
   public GetTaskResponse toGetTaskResponse(GetDataResponse data)
   {
      if (data == null || data.getErsattningar() == null)
      {
         throw new WebApplicationException("Backend returned invalid response", 502);
      }

      var response = new GetTaskResponse();
      response.setHandlaggningId(data.getHandlaggningId());
      response.setKund(toKund(data.getKund()));
      response.setErsattningar(data.getErsattningar().stream().map(this::toErsattning).toList());

      return response;
   }

   public PatchErsattningRequest toPatchErsattningRequest(PatchTaskRequest patchTaskRequest)
   {
      if (patchTaskRequest == null)
      {
         throw new BadRequestException("Null request is not supported");
      }

      var request = new PatchErsattningRequest();
      request.setMotivering(patchTaskRequest.getMotivering());
      request.setErsattningar(patchTaskRequest.getErsattningar().stream().map(this::toUpdateErsattning).toList());

      return request;
   }

   public se.fk.rimfrost.framework.regel.kommuniceringsutfall.jaxrsspec.controllers.generatedsource.model.PatchKommuniceringsutfallRequest toPatchKommuniceringsutfallRequest(
         PatchKommuniceringsutfallRequest bffRequest)
   {
      if (bffRequest == null)
      {
         throw new BadRequestException("Null request is not supported");
      }

      var request = new se.fk.rimfrost.framework.regel.kommuniceringsutfall.jaxrsspec.controllers.generatedsource.model.PatchKommuniceringsutfallRequest();
      request.setUtfall(toKommuniceringsutfall(bffRequest.getUtfall()));

      return request;
   }

   public se.fk.rimfrost.framework.regel.uppgiftskommentar.jaxrsspec.controllers.generatedsource.model.PatchUppgiftskommentarRequest toPatchUppgiftskommentarRequest(
         PatchUppgiftskommentarRequest bffRequest)
   {
      if (bffRequest == null)
      {
         throw new BadRequestException("Null request is not supported");
      }

      var request = new se.fk.rimfrost.framework.regel.uppgiftskommentar.jaxrsspec.controllers.generatedsource.model.PatchUppgiftskommentarRequest();
      request.setKommentar(bffRequest.getKommentar());

      return request;
   }

   public GetUppgiftsbeskrivningResponse toGetUppgiftsbeskrivningResponse(
         GetUtokadUppgiftsbeskrivningResponse utokadUppgiftsbeskrivningResponse)
   {
      if (utokadUppgiftsbeskrivningResponse == null)
      {
         throw new WebApplicationException("Backend returned invalid response", 502);
      }

      var response = new GetUppgiftsbeskrivningResponse();
      response.setBeskrivning(utokadUppgiftsbeskrivningResponse.getBeskrivning());

      return response;
   }

   private se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.UpdateErsattning toUpdateErsattning(
         UpdateErsattning bffErsattning)
   {
      if (bffErsattning == null)
      {
         throw new BadRequestException("Null ersattning value is not supported");
      }

      var ersattning = new se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.UpdateErsattning();
      ersattning.setErsattningId(bffErsattning.getErsattningId());
      ersattning.setAvslagsanledning(bffErsattning.getAvslagsanledning());
      ersattning.setBelopp(bffErsattning.getBelopp());
      ersattning.setBerakningsgrund(bffErsattning.getBerakningsgrund());
      ersattning.setBeslutsutfall(toBeslutsutfall(bffErsattning.getBeslutsutfall()));
      ersattning.setFrom(bffErsattning.getFrom());
      ersattning.setTom(bffErsattning.getTom());
      ersattning.setOmfattningProcent(bffErsattning.getOmfattningProcent());

      return ersattning;
   }

   private Kund toKund(se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Kund backendKund)
   {
      if (backendKund == null)
      {
         throw new WebApplicationException("Backend returned invalid response", 502);
      }

      var kund = new Kund();
      kund.setFornamn(backendKund.getFornamn());
      kund.setEfternamn(backendKund.getEfternamn());
      kund.setKon(toKon(backendKund.getKon()));

      return kund;
   }

   private Kon toKon(se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Kund.KonEnum konEnum)
    {
        if (konEnum == null)
        {
            return null;
        }

        return switch(konEnum) {
            case MAN -> Kon.MAN;
            case KVINNA -> Kon.KVINNA;
        };
    }

   private Ersattning toErsattning(
         se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Ersattning backendErsattning)
   {
      if (backendErsattning == null)
      {
         throw new WebApplicationException("Backend returned invalid response", 502);
      }

      var ersattning = new Ersattning();
      ersattning.setErsattningId(backendErsattning.getErsattningId());
      ersattning.setAvslagsanledning(backendErsattning.getAvslagsanledning());
      ersattning.setBelopp(backendErsattning.getBelopp());
      ersattning.setBerakningsgrund(backendErsattning.getBerakningsgrund());
      ersattning.setBeslutsutfall(toBeslutsutfall(backendErsattning.getBeslutsutfall()));
      ersattning.setErsattningstyp(backendErsattning.getErsattningstyp());
      ersattning.setFrom(backendErsattning.getFrom());
      ersattning.setTom(backendErsattning.getTom());
      ersattning.setOmfattningProcent(backendErsattning.getOmfattningProcent());

      return ersattning;
   }

   private se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Beslutsutfall toBeslutsutfall(Beslutsutfall bffBeslutsutfall)
    {
        if (bffBeslutsutfall == null)
        {
            return null;
        }

        return switch(bffBeslutsutfall) {
            case JA -> se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Beslutsutfall.JA;
            case NEJ -> se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Beslutsutfall.NEJ;
            case FU -> se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Beslutsutfall.FU;
        };
    }

   private Beslutsutfall toBeslutsutfall(se.fk.rimfrost.regel.kommunicering.jaxrsspec.controllers.generatedsource.model.Beslutsutfall backendBeslutsutfall)
    {
        if (backendBeslutsutfall == null)
        {
            return null;
        }

        return switch(backendBeslutsutfall) {
            case JA -> Beslutsutfall.JA;
            case NEJ -> Beslutsutfall.NEJ;
            case FU -> Beslutsutfall.FU;
        };
    }

   private se.fk.rimfrost.framework.regel.kommuniceringsutfall.jaxrsspec.controllers.generatedsource.model.Kommuniceringsutfall toKommuniceringsutfall(Kommuniceringsutfall bffKommuniceringsutfall)
    {
        if (bffKommuniceringsutfall == null)
        {
            return null;
        }

        return switch(bffKommuniceringsutfall) {
            case ACCEPTERAT_BESTRIDANDE -> se.fk.rimfrost.framework.regel.kommuniceringsutfall.jaxrsspec.controllers.generatedsource.model.Kommuniceringsutfall.ACCEPTERAT_BESTRIDANDE;
            case KUND_ACCEPTERAT -> se.fk.rimfrost.framework.regel.kommuniceringsutfall.jaxrsspec.controllers.generatedsource.model.Kommuniceringsutfall.KUND_ACCEPTERAT;
            case NEKAT_BESTRIDANDE -> se.fk.rimfrost.framework.regel.kommuniceringsutfall.jaxrsspec.controllers.generatedsource.model.Kommuniceringsutfall.NEKAT_BESTRIDANDE;
        };
    }
}
