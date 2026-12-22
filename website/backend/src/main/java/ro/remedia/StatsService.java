package ro.remedia;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class StatsService {
    static final ZoneId BUCHAREST = ZoneId.of("Europe/Bucharest");
    private static final List<String> PHARMACIES = List.of("loc1","loc2","loc3","loc4","loc5");
    private final Analytics events;

    StatsService(Analytics events) { this.events = events; }

    @Transactional
    void record(ApiDtos.Event input) {
        if (input.type().equals("call") != (input.pharmacy() != null)) {
            throw ApiFailure.invalid("Pentru o apăsare pe Sună este necesară farmacia.");
        }
        var event = new AnalyticsEntity();
        event.occurredAt = Instant.now();
        event.eventDay = event.occurredAt.atZone(BUCHAREST).toLocalDate();
        event.eventType = input.type();
        event.visitor = input.visitor();
        event.pharmacy = input.pharmacy();
        events.save(event);
    }

    @Transactional(readOnly=true)
    ApiDtos.Report report(LocalDate from,LocalDate to) {
        long days = ChronoUnit.DAYS.between(from,to);
        if (days < 0 || days > 365) throw ApiFailure.invalid("Alege un interval de cel mult 366 de zile.");
        var total = counts(events.total(from,to));
        var daily = events.daily(from,to).stream().collect(Collectors.toMap(Analytics.DailyRow::getDay, this::counts));
        var counters = events.pharmacies(from,to).stream().collect(Collectors.toMap(Analytics.PharmacyRow::getPharmacy,this::counts));
        return new ApiDtos.Report(total,from.datesUntil(to.plusDays(1)).map(day -> {
            var count = daily.getOrDefault(day,counts(null));
            return new ApiDtos.Daily(day,count.accesses(),count.visitors(),count.clicks(),count.callers());
        }).toList(),PHARMACIES.stream().map(id -> {
            var count = counters.getOrDefault(id,counts(null));
            return new ApiDtos.PharmacyCounts(id,count.accesses(),count.visitors(),count.clicks(),count.callers());
        }).toList());
    }

    private ApiDtos.Counts counts(Analytics.CountRow source) {
        return source == null ? new ApiDtos.Counts(0,0,0,0) :
            new ApiDtos.Counts(source.getAccesses(),source.getVisitors(),source.getClicks(),source.getCallers());
    }
}
