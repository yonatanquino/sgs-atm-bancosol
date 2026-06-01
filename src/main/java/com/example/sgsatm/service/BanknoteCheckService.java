package com.example.sgsatm.service;

import com.example.sgsatm.dto.BanknoteCheckForm;
import com.example.sgsatm.dto.BanknoteCheckResult;
import com.example.sgsatm.entity.BanknoteRecord;
import com.example.sgsatm.entity.BanknoteStatus;
import com.example.sgsatm.repository.BanknoteRecordRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class BanknoteCheckService {
    private static final Set<Integer> SUPPORTED_SERIE_B_DENOMINATIONS = Set.of(10, 20, 50);

    private final BanknoteRecordRepository banknoteRecordRepository;
    private final SecurityLogService securityLogService;

    public BanknoteCheckService(BanknoteRecordRepository banknoteRecordRepository,
                                SecurityLogService securityLogService) {
        this.banknoteRecordRepository = banknoteRecordRepository;
        this.securityLogService = securityLogService;
    }

    public BanknoteCheckResult check(BanknoteCheckForm form, HttpServletRequest request) {
        String normalizedSeries = form.getSeries() == null ? "" : form.getSeries().trim().toUpperCase();
        String normalizedSerial = form.getSerialNumber() == null ? "" : form.getSerialNumber().trim().toUpperCase();
        Integer denomination = form.getDenomination();

        BanknoteCheckResult result = banknoteRecordRepository
                .findByDenominationAndSeriesIgnoreCaseAndSerialNumber(denomination, normalizedSeries, normalizedSerial)
                .map(this::fromRecord)
                .orElseGet(() -> defaultResult(denomination, normalizedSeries));

        securityLogService.log(
                "BANKNOTE_CHECK",
                "Consulta de billete: Bs " + denomination + ", serie " + normalizedSeries + ", código " + normalizedSerial + " => " + result.getStatus(),
                "SUCCESS",
                null,
                request
        );
        return result;
    }

    private BanknoteCheckResult fromRecord(BanknoteRecord record) {
        boolean english = isEnglish();
        if (record.getStatus() == BanknoteStatus.OBSERVADO) {
            return new BanknoteCheckResult(
                    "OBSERVADO",
                    english ? "Observed / Not suitable for circulation" : "Observado / No apto para circulación",
                    english ? "The serial number matches records loaded as observed or affected banknotes in the simulated system."
                            : "El número coincide con registros cargados como billetes observados o siniestrados en el sistema simulado.",
                    english ? "Do not use it in transactions. Go to an authorized financial institution for verification or exchange."
                            : "No se recomienda usarlo en transacciones. Acuda a una entidad financiera autorizada para su verificación o canje."
            );
        }
        if (record.getStatus() == BanknoteStatus.CANJE_RECOMENDADO) {
            return new BanknoteCheckResult(
                    "CANJE_RECOMENDADO",
                    english ? "Series B in legal circulation, exchange recommended" : "Serie B en circulación legal, con canje recomendado",
                    english ? "The banknote is not listed as observed, but exchange is recommended to avoid commercial rejection."
                            : "El billete no figura como observado, pero se recomienda canje para evitar rechazo comercial por confusión.",
                    english ? "You may go to a financial institution to exchange it and avoid inconvenience."
                            : "Puede acudir a una entidad financiera para realizar el canje y evitar inconvenientes."
            );
        }
        return new BanknoteCheckResult(
                "NO_OBSERVADO",
                english ? "Not observed" : "No observado",
                english ? "The serial number does not match observed records loaded in the simulated system."
                        : "El número no coincide con registros observados cargados en el sistema simulado.",
                english ? "It may circulate; if it is rejected in commerce, request guidance from a financial institution."
                        : "Puede circular; si existe rechazo en comercios, se recomienda acudir a una entidad financiera para orientación."
        );
    }

    private BanknoteCheckResult defaultResult(Integer denomination, String series) {
        boolean english = isEnglish();
        if (SUPPORTED_SERIE_B_DENOMINATIONS.contains(denomination) && "B".equalsIgnoreCase(series)) {
            return new BanknoteCheckResult(
                    "NO_OBSERVADO",
                    english ? "Not observed" : "No observado",
                    english ? "The serial number does not match simulated records of affected or observed banknotes loaded in the system."
                            : "El número no coincide con los registros simulados de billetes siniestrados u observados cargados en el sistema.",
                    english ? "The banknote may circulate; to avoid confusion with Series B, the user may request guidance or exchange at a financial institution."
                            : "El billete puede circular; si el usuario desea evitar rechazo por confusión con la Serie B, puede solicitar orientación o canje en una entidad financiera."
            );
        }
        return new BanknoteCheckResult(
                "NO_REGISTRADO",
                english ? "Code not registered in the prototype" : "Código no registrado en el prototipo",
                english ? "The entered query does not match denominations and series loaded for this academic module."
                        : "La consulta ingresada no corresponde a los cortes y series cargados para este módulo académico.",
                english ? "Check the denomination, series and serial number. For official validation, go to an authorized financial institution."
                        : "Revise el corte, la serie y el número ingresado. Para validación oficial debe acudir a una entidad financiera autorizada."
        );
    }

    private boolean isEnglish() {
        return LocaleContextHolder.getLocale().getLanguage().equalsIgnoreCase("en");
    }
}
