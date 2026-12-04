package ua.edu.fitness;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final FitnessStore store;

    public ClientController(FitnessStore store) {
        this.store = store;
    }

    @GetMapping
    public List<Client> getAll() {
        return store.clients();
    }

    @GetMapping("/{id}")
    public Client getById(@PathVariable long id) {
        Client client = store.client(id);
        if (client == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Клієнта не знайдено");
        }
        return client;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Client create(@RequestBody CreateClientRequest request) {
        validate(request);
        return store.addClient(request);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable long id, @RequestBody CreateClientRequest request) {
        validate(request);
        if (!store.updateClient(id, request)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Клієнта не знайдено");
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        if (!store.deleteClient(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Клієнта не знайдено");
        }
    }

    private static void validate(CreateClientRequest r) {
        if (r.fullName() == null || r.fullName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Повне ім’я обов’язкове");
        }
        if (r.email() == null || !r.email().contains("@")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Некоректний email");
        }
        if (r.registrationDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Дата реєстрації обов’язкова");
        }
    }
}
