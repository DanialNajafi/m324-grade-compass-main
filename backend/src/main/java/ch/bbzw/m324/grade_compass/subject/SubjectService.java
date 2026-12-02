package ch.bbzw.m324.grade_compass.subject;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Service zur Verwaltung von Schulfächern (Erstellen, Abrufen, Aktualisieren, Löschen).
 */
@Service
public class SubjectService {

    private final SubjectRepository repository;

    /**
     * Erstellt eine neue Instanz von {@code SubjectService}.
     *
     * @param repository Repository für den Datenbankzugriff auf Fächer
     */
    public SubjectService(SubjectRepository repository) {
        this.repository = repository;
    }

    /**
     * Legt ein neues Fach an, nachdem der Name getrimmt und auf Duplikate geprüft wurde.
     *
     * @param request Eingabedaten für das neue Fach
     * @return das gespeicherte Fach als Antwortobjekt
     */
    public SubjectResponse create(CreateSubjectRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Subject already exists: " + name);
        }
        return SubjectResponse.from(repository.save(new Subject(name)));
    }

    /**
     * Gibt alle gespeicherten Fächer zurück.
     *
     * @return Liste aller Fächer als Antwortobjekte
     */
    public List<SubjectResponse> findAll() {
        return repository.findAll().stream().map(SubjectResponse::from).toList();
    }

    /**
     * Aktualisiert den Namen eines bestehenden Fachs.
     *
     * @param id      ID des zu ändernden Fachs
     * @param request neue Daten für das Fach
     * @return das aktualisierte Fach als Antwortobjekt
     */
    @Transactional
    public SubjectResponse update(Long id, CreateSubjectRequest request) {
        Subject subject = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found: " + id));
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Subject already exists: " + name);
        }
        subject.setName(name);
        return SubjectResponse.from(repository.save(subject));
    }

    /**
     * Löscht ein Fach anhand seiner ID.
     *
     * @param id ID des zu löschenden Fachs
     */
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found: " + id);
        }
        repository.deleteById(id);
    }
}
