package info.kgeorgiy.ja.barsukova.bank;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

public class RemoteBank implements Bank {
    private final int port;
    private final ConcurrentMap<String, Person> persons = new ConcurrentHashMap<>();


    public RemoteBank(final int port) {
        this.port = port;
    }

    @Override
    public synchronized Account createAccount(final String id, boolean local) throws RemoteException {
        final String[] data = id.split(":", 2);
        if (data.length != 2) {
            throw new IllegalArgumentException("Incorrect account id");
        }

        Person person = getPerson(data[0], local);
        if (person == null) {
            throw new IllegalStateException("Person not found: " + data[0]);
        }

        System.out.println("Creating account " + data[1] + "for Person " + data[0]);
        return person.createAccount(data[1]);
    }

    @Override
    public synchronized Account getAccount(final String id, boolean local) throws RemoteException {
        final String[] data = id.split(":", 2);
        if (data.length != 2) {
            throw new IllegalArgumentException("Incorrect account id");
        }

        Person person = getPerson(data[0], local);
        if (person == null) {
            throw new IllegalStateException("Person not found: " + data[0]);
        }

        return person.getAccount(data[1]);
    }



    @Override
    public synchronized Person getPerson(String id, boolean LOCAL) throws RemoteException {
        Person person = persons.get(id);
        if (person == null) {
            throw new IllegalStateException("Person not found: " + id);
        }

        String mod = LOCAL ? "LOCAL" : "REMOTE";
        System.out.println("Getting person " + id + " : " + mod);

        if (LOCAL) {
            return new LocalPerson(person.getName(), person.getSurName(), person.getPassportID(), getLocalAccounts(person));
        } else {
            return new RemotePerson(person.getName(), person.getSurName(), person.getPassportID(), person.getAccounts(), port);
        }
    }

    private Map<String, Account> getLocalAccounts(Person person) throws RemoteException {
        return person.getAccounts().entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> {
            Account account = e.getValue();
            try {
                return new LocalAccount(account.getId(), account.getAmount());

            } catch (RemoteException ex) {
                throw new RuntimeException(ex);
            }
        }));
    }

    @Override
    public synchronized Person createPerson(final String name, final String surname, final String passportID) throws RemoteException {
        System.out.println("Creating person " + name);
        Person person = persons.get(passportID);
        if (person != null) {
            if (!person.getName().equals(name) || !person.getSurName().equals(surname)) {
                throw new IllegalArgumentException("Person with same passportID already exists with another data");
            }
        }

        final RemotePerson newPerson = new RemotePerson(name, surname, passportID, new ConcurrentHashMap<>(), port);
        if (persons.putIfAbsent(passportID, newPerson) == null) {
            UnicastRemoteObject.exportObject(newPerson, port);
            return newPerson;
        } else {
            return getPerson(passportID, false);
        }
    }
}
