package rs.raf.vebdomaci6.services;

import rs.raf.vebdomaci6.entities.Category;
import rs.raf.vebdomaci6.repositories.category.CategoryRepository;
import rs.raf.vebdomaci6.repositories.event.EventRepository;

import javax.inject.Inject;
import java.util.List;
import java.util.Optional;

public class CategoryService {

    private final CategoryRepository catRepo;
    private final EventRepository eventRepo;

    @Inject
    public CategoryService(CategoryRepository catRepo, EventRepository eventRepo) {
        this.catRepo = catRepo;
        this.eventRepo = eventRepo;
    }

    private static String norm(String s) {
        return s == null ? null : s.trim();
    }

    private void validate(Category c) {
        c.setName(norm(c.getName()));
        c.setDescription(norm(c.getDescription()));
        if (c.getName() == null || c.getName().isEmpty())
            throw ServiceException.bad("Naziv je obavezan");
        if (c.getDescription() == null || c.getDescription().isEmpty())
            throw ServiceException.bad("Opis je obavezan");
    }

    public List<Category> listAll() {
        return catRepo.findAll();
    }

    public Optional<Category> findOne(Long id) {
        if (id == null) throw ServiceException.bad("ID je obavezan");
        return catRepo.findById(id);
    }

    public Long create(Category c) {
        if (c == null) throw ServiceException.bad("Nedostaje telo zahteva");
        validate(c);

        if (catRepo.findByName(c.getName()).isPresent())
            throw ServiceException.conflict("Naziv kategorije već postoji");

        return catRepo.create(c);
    }

    public boolean update(Category c) {
        if (c == null || c.getId() == null)
            throw ServiceException.bad("ID je obavezan");
        validate(c);

        catRepo.findByName(c.getName()).ifPresent(existing -> {
            if (!existing.getId().equals(c.getId()))
                throw ServiceException.conflict("Naziv kategorije već postoji");
        });

        return catRepo.update(c);
    }

    public boolean delete(Long id) {
        if (id == null) throw ServiceException.bad("ID je obavezan");

        boolean ok = catRepo.deleteIfNoEvents(id);
        if (!ok) {
            throw ServiceException.conflict("Postoje događaji u ovoj kategoriji");
        }
        return true;
    }

    public Category get(Long id) {
        if (id == null) throw ServiceException.bad("ID je obavezan");
        return catRepo.findById(id)
                .orElseThrow(() -> ServiceException.notFound("Kategorija ne postoji"));
    }

    public Category getOrNull(Long id) {
        if (id == null) return null;
        return catRepo.findById(id).orElse(null);
    }

}
