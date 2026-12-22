package ro.remedia;

import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ContactService {
    private final Contacts contacts;
    ContactService(Contacts contacts) { this.contacts = contacts; }

    @Transactional
    void accept(ApiDtos.Contact input) {
        var message = new ContactEntity();
        message.name = input.name().strip();
        message.email = input.email().strip();
        message.message = input.message().strip();
        if (message.name.length() < 2 || message.message.length() < 10) throw ApiFailure.invalid("Verifică numele și mesajul.");
        message.receivedAt = Instant.now();
        contacts.save(message);
    }

    @Transactional(readOnly=true)
    List<ApiDtos.Message> list(int page) {
        return contacts.findAllByOrderByReceivedAtDescIdDesc(PageRequest.of(page,30)).stream().map(item ->
            new ApiDtos.Message(item.id,item.name,item.email,item.message,item.receivedAt)).toList();
    }

    @Transactional
    void delete(long id) {
        if (!contacts.existsById(id)) throw ApiFailure.missing("Mesajul nu a fost găsit.");
        contacts.deleteById(id);
    }
}
